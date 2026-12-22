package com.eventhub.backend.service;

import com.eventhub.backend.dto.request.StaffCheckInRequest;
import com.eventhub.backend.entity.Ticket;
import com.eventhub.backend.repository.EventStaffRepository;
import com.eventhub.backend.repository.StaffTicketRepository;
import com.eventhub.backend.repository.projection.StaffProjections;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaffEventServiceCheckInTest {
    private static final int STAFF_ID = 7;
    private static final int EVENT_ID = 36;

    @Mock private EventStaffRepository eventStaffRepository;
    @Mock private StaffTicketRepository tickets;
    private StaffEventService service;
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 1, 11, 0);
    private static final LocalDateTime END = START.plusHours(4);

    @BeforeEach
    void setUp() {
        setTime(START);
    }

    private void setTime(LocalDateTime now) {
        service = new StaffEventService(eventStaffRepository, tickets,
                Clock.fixed(now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
    }

    private void assigned() {
        var event = mock(StaffProjections.EventDetail.class);
        when(event.getStartTime()).thenReturn(START);
        lenient().when(event.getEndTime()).thenReturn(END);
        when(tickets.findEventDetailByStaffAndEventIdNative(EVENT_ID, STAFF_ID))
                .thenReturn(Optional.of(event));
    }

    @Test
    void shouldRejectQrBeforeOpening() {
        assigned();
        setTime(START.minusHours(2).minusSeconds(1));
        expectFailure(new StaffCheckInRequest(null, null, UUID.randomUUID().toString()), HttpStatus.BAD_REQUEST);
        verify(tickets, never()).findTicketByQrTokenAndEventIdNative(any(), any());
    }

    @Test
    void shouldRejectCodeAtEndAndIdAfterEnd() {
        assigned();
        setTime(END);
        expectFailure(new StaffCheckInRequest(null, "EH-SEED-12-1", null), HttpStatus.BAD_REQUEST);
        setTime(END.plusSeconds(1));
        expectFailure(new StaffCheckInRequest(12, null, null), HttpStatus.BAD_REQUEST);
    }

    private Ticket ticket(String status) {
        Ticket ticket = new Ticket();
        ticket.setId(12);
        ticket.setTicketCode("EH-SEED-12-1");
        ticket.setStatus(status);
        return ticket;
    }

    private void expectFailure(StaffCheckInRequest request, HttpStatus status) {
        assertThatThrownBy(() -> service.checkInTicket(STAFF_ID, EVENT_ID, request))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(status));
        verify(tickets, never()).updateCheckInTicketNative(any(), any(), any());
    }

    @Test
    void shouldCheckInQrTokenAndReturnCanonicalTicketCode() {
        setTime(START.minusHours(2));
        assigned();
        String token = UUID.randomUUID().toString();
        when(tickets.findTicketByQrTokenAndEventIdNative(token, EVENT_ID))
                .thenReturn(Optional.of(ticket("VALID")));
        when(tickets.updateCheckInTicketNative(eq(12), eq(STAFF_ID), any())).thenReturn(1);

        var result = service.checkInTicket(STAFF_ID, EVENT_ID,
                new StaffCheckInRequest(null, null, " " + token + " "));

        assertThat(result.success()).isTrue();
        assertThat(result.ticketId()).isEqualTo(12);
        assertThat(result.ticketCode()).isEqualTo("EH-SEED-12-1");
        assertThat(result.checkedInAt()).isNotNull();
        verify(tickets).updateCheckInTicketNative(eq(12), eq(STAFF_ID), any());
        verify(tickets, never()).findTicketByCodeAndEventIdNative(any(), any());
    }

    @Test
    void shouldPreserveTicketCodeCheckIn() {
        setTime(END.minusSeconds(1));
        assigned();
        when(tickets.findTicketByCodeAndEventIdNative("EH-SEED-12-1", EVENT_ID))
                .thenReturn(Optional.of(ticket("VALID")));
        when(tickets.updateCheckInTicketNative(eq(12), eq(STAFF_ID), any())).thenReturn(1);

        assertThat(service.checkInTicket(STAFF_ID, EVENT_ID,
                new StaffCheckInRequest(null, "EH-SEED-12-1", null)).success()).isTrue();
        verify(tickets, never()).findTicketByQrTokenAndEventIdNative(any(), any());
    }

    @Test
    void shouldPreserveTicketIdPriority() {
        assigned();
        when(tickets.findTicketByIdAndEventIdNative(12, EVENT_ID))
                .thenReturn(Optional.of(ticket("VALID")));
        when(tickets.updateCheckInTicketNative(eq(12), eq(STAFF_ID), any())).thenReturn(1);

        assertThat(service.checkInTicket(STAFF_ID, EVENT_ID,
                new StaffCheckInRequest(12, null, UUID.randomUUID().toString())).success()).isTrue();
        verify(tickets, never()).findTicketByQrTokenAndEventIdNative(any(), any());
    }

    @Test
    void shouldRejectTokenNotFoundInSelectedEvent() {
        assigned();
        String token = UUID.randomUUID().toString();
        when(tickets.findTicketByQrTokenAndEventIdNative(token, EVENT_ID)).thenReturn(Optional.empty());

        expectFailure(new StaffCheckInRequest(null, null, token), HttpStatus.NOT_FOUND);
        verify(tickets).findTicketByQrTokenAndEventIdNative(token, EVENT_ID);
    }

    @Test
    void shouldCheckAssignmentBeforeLookingUpToken() {
        when(tickets.findEventDetailByStaffAndEventIdNative(EVENT_ID, STAFF_ID))
                .thenReturn(Optional.empty());

        expectFailure(new StaffCheckInRequest(null, null, UUID.randomUUID().toString()), HttpStatus.FORBIDDEN);
        verify(tickets, never()).findTicketByQrTokenAndEventIdNative(any(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"USED", "CANCELLED"})
    void shouldRejectUsedOrCancelledQrTicket(String status) {
        assigned();
        String token = UUID.randomUUID().toString();
        Ticket ticket = ticket(status);
        ticket.setCheckedInAt(LocalDateTime.of(2026, 12, 1, 12, 0));
        when(tickets.findTicketByQrTokenAndEventIdNative(token, EVENT_ID)).thenReturn(Optional.of(ticket));

        expectFailure(new StaffCheckInRequest(null, null, token), HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldRejectQrTicketWhenConcurrentCheckInWins() {
        assigned();
        String token = UUID.randomUUID().toString();
        when(tickets.findTicketByQrTokenAndEventIdNative(token, EVENT_ID))
                .thenReturn(Optional.of(ticket("VALID")));
        when(tickets.updateCheckInTicketNative(eq(12), eq(STAFF_ID), any())).thenReturn(0);

        assertThatThrownBy(() -> service.checkInTicket(STAFF_ID, EVENT_ID,
                new StaffCheckInRequest(null, null, token)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldNotLookUpBlankToken(String token) {
        assigned();

        expectFailure(new StaffCheckInRequest(null, null, token), HttpStatus.NOT_FOUND);
        verify(tickets, never()).findTicketByQrTokenAndEventIdNative(any(), any());
    }
}
