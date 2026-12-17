package com.eventhub.backend.service;

import com.eventhub.backend.exception.AdminException;
import com.eventhub.backend.repository.AdminReportRepository;
import com.eventhub.backend.repository.AdminReportRepository.Table;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import java.sql.*;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AdminReportRepositoryTest {
    final NamedParameterJdbcTemplate jdbc=mock(NamedParameterJdbcTemplate.class);
    final AdminReportRepository repository=new AdminReportRepository(jdbc);
    final LocalDate day=LocalDate.of(2026,1,15);

    @Test void rejectsOversizedReportsInsteadOfSilentlyTruncating() throws Exception {
        ResultSet rs=mock(ResultSet.class);
        ResultSetMetaData metadata=mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(metadata);
        when(metadata.getColumnCount()).thenReturn(1);
        when(metadata.getColumnLabel(1)).thenReturn("Mã yêu cầu");
        AtomicInteger count=new AtomicInteger();
        when(rs.next()).thenAnswer(inv->count.incrementAndGet()<=AdminReportRepository.MAX_ROWS+1);
        doAnswer(inv->{
            ResultSetExtractor<Table> extractor=inv.getArgument(2);
            return extractor.extractData(rs);
        }).when(jdbc).query(anyString(),anyMap(),org.mockito.ArgumentMatchers.<ResultSetExtractor<Table>>any());
        assertThatThrownBy(()->repository.load(AdminReportFilter.of("withdrawals",day,day,null,null)))
            .isInstanceOfSatisfying(AdminException.class,e->assertThat(e.getCode()).isEqualTo("REPORT_TOO_LARGE"));
        assertThat(count.get()).isEqualTo(AdminReportRepository.MAX_ROWS+1);
    }

    @Test void withdrawalFiltersAreBoundAndAccountNumbersAreMaskedInTheReadQuery() throws Exception {
        ResultSet rs=mock(ResultSet.class);
        ResultSetMetaData metadata=mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(metadata);
        when(metadata.getColumnCount()).thenReturn(1);
        when(metadata.getColumnLabel(1)).thenReturn("Mã yêu cầu");
        doAnswer(inv->{
            String sql=inv.getArgument(0);
            Map<String,Object> args=inv.getArgument(1);
            assertThat(sql).contains("w.status=:status", "w.requested_at>=:start", "w.requested_at<:end", "'****'", "limit 50001");
            assertThat(sql).doesNotContain("'PENDING'", "password", "qr_token");
            assertThat(args.get("status")).isEqualTo("PENDING");
            assertThat(args.get("start")).isEqualTo(day.minusDays(1).atTime(17,0));
            ResultSetExtractor<Table> extractor=inv.getArgument(2);
            return extractor.extractData(rs);
        }).when(jdbc).query(anyString(),anyMap(),org.mockito.ArgumentMatchers.<ResultSetExtractor<Table>>any());
        assertThat(repository.load(AdminReportFilter.of("withdrawals",day,day,"PENDING",null)).getFirst().rows()).isEmpty();
        verify(jdbc).query(anyString(),anyMap(),org.mockito.ArgumentMatchers.<ResultSetExtractor<Table>>any());
        verifyNoMoreInteractions(jdbc);
    }

    @Test void missingOrNonCanceledEventIsRejectedBeforeExportQuery() {
        when(jdbc.queryForObject(anyString(),anyMap(),eq(Boolean.class))).thenReturn(false);
        assertThatThrownBy(()->repository.load(AdminReportFilter.of("refunds",day,day,null,9)))
            .isInstanceOfSatisfying(AdminException.class,e->assertThat(e.getCode()).isEqualTo("CANCELED_EVENT_NOT_FOUND"));
        verify(jdbc).queryForObject(anyString(),anyMap(),eq(Boolean.class));
        verifyNoMoreInteractions(jdbc);
    }
}
