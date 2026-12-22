package com.eventhub.backend.service;

import com.eventhub.backend.repository.StaffTicketRepository;
import com.eventhub.backend.repository.projection.StaffProjections;
import java.sql.DriverManager;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;

import static org.assertj.core.api.Assertions.assertThat;

class StaffTimestampProjectionTest {
    @Test
    void timestampsPreserveUtcAndPrecisionInDifferentServerTimezones() {
        var original = TimeZone.getDefault();
        try {
            for (String zone : new String[]{"UTC", "Asia/Bangkok", "America/New_York"}) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone));
                var factory = new SpelAwareProxyProjectionFactory();
                var event = factory.createProjection(StaffProjections.EventDetail.class, Map.of(
                        "startTimeUtc", "2026-12-22 18:20:00",
                        "endTimeUtc", "2026-12-23 06:20:00",
                        "assignedAtUtc", "2026-12-22 17:20:00.123456"));
                assertThat(event.getStartTime()).isEqualTo(LocalDateTime.of(2026, 12, 22, 18, 20));
                assertThat(event.getEndTime()).isEqualTo(LocalDateTime.of(2026, 12, 23, 6, 20));
                assertThat(event.getAssignedAt()).isEqualTo(LocalDateTime.of(2026, 12, 22, 17, 20, 0, 123456000));
                var used = factory.createProjection(StaffProjections.TicketItem.class,
                        Map.of("checkedInAtUtc", "2026-12-22 18:20:00.123456"));
                assertThat(used.getCheckedInAt()).isEqualTo(LocalDateTime.of(2026, 12, 22, 18, 20, 0, 123456000));
                var unused = factory.createProjection(StaffProjections.TicketItem.class, Map.of());
                assertThat(unused.getCheckedInAt()).isNull();
            }
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "STAFF_TIME_TEST_DB_URL", matches = ".+")
    void actualPostgresStaffQueryPreservesStoredUtcAcrossTimezones() throws Exception {
        var query = StaffTicketRepository.class.getMethod("findEventDetailByStaffAndEventIdNative",
                Integer.class, Integer.class).getAnnotation(Query.class).value()
                .replace(":eventId", "?").replace(":staffId", "?");
        var original = TimeZone.getDefault();
        try {
            for (String zone : new String[]{"UTC", "Asia/Bangkok", "America/New_York"}) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone));
                try (var connection = DriverManager.getConnection(System.getenv("STAFF_TIME_TEST_DB_URL"),
                        System.getenv("STAFF_TIME_TEST_DB_USER"), System.getenv("PGPASSWORD"))) {
                    connection.setReadOnly(true);
                    try (var sample = connection.createStatement();
                         var selected = sample.executeQuery("SELECT e.id, es.staff_id, e.start_time, e.end_time, es.created_at "
                                 + "FROM events e JOIN event_staffs es ON es.events_id=e.id ORDER BY e.id DESC LIMIT 1")) {
                        assertThat(selected.next()).isTrue();
                        try (var statement = connection.prepareStatement(query)) {
                            statement.setInt(1, selected.getInt(1));
                            statement.setInt(2, selected.getInt(2));
                            try (var result = statement.executeQuery()) {
                                assertThat(result.next()).isTrue();
                                var values = new HashMap<String, Object>();
                                for (String name : new String[]{"startTimeUtc", "endTimeUtc", "assignedAtUtc"}) {
                                    values.put(name, result.getString(name));
                                }
                                var event = new SpelAwareProxyProjectionFactory()
                                        .createProjection(StaffProjections.EventDetail.class, values);
                                assertThat(event.getStartTime()).isEqualTo(selected.getObject(3, LocalDateTime.class));
                                assertThat(event.getEndTime()).isEqualTo(selected.getObject(4, LocalDateTime.class));
                                assertThat(event.getAssignedAt()).isEqualTo(selected.getObject(5, LocalDateTime.class));
                            }
                        }
                    }
                }
            }
        } finally {
            TimeZone.setDefault(original);
        }
    }
}
