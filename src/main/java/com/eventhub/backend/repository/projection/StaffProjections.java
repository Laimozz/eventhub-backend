package com.eventhub.backend.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class StaffProjections {
    private StaffProjections() {}

    // Keep UTC wall time intact: native JDBC timestamp conversion can otherwise
    // apply the JVM timezone before Spring builds the LocalDateTime projection.
    private static LocalDateTime utcTimestamp(String value) {
        return value == null ? null : LocalDateTime.parse(value.replace(' ', 'T'));
    }

    public interface CustomerSelect {
        Integer getId();
        String getFullName();
        String getEmail();
        String getPhone();
        Long getTicketCount();
    }

    public interface TicketTypeSelect {
        Integer getId();
        String getName();
        BigDecimal getPrice();
        Integer getQuantity();
    }

    public interface TicketStats {
        Long getTotalTickets();
        Long getCheckedInTickets();
        Long getRemainingTickets();
    }

    public interface TicketItem {
        Integer getTicketId();
        String getTicketCode();
        String getStatus();
        String getCheckedInAtUtc();
        default LocalDateTime getCheckedInAt() {
            return utcTimestamp(getCheckedInAtUtc());
        }
        Integer getCustomerId();
        String getCustomerName();
        String getCustomerEmail();
        String getCustomerPhone();
        Integer getTicketTypeId();
        String getTicketTypeName();
        BigDecimal getTicketPrice();
        String getCheckedInByName();
    }

    public interface EventDetail {
        Integer getEventId();
        String getEventName();
        String getDescription();
        String getThumbnailImageUrl();
        String getBannerImageUrl();
        String getImageZoneUrl();
        String getStartTimeUtc();
        String getEndTimeUtc();
        default LocalDateTime getStartTime() {
            return utcTimestamp(getStartTimeUtc());
        }
        default LocalDateTime getEndTime() {
            return utcTimestamp(getEndTimeUtc());
        }
        String getEventStatus();
        String getVenueCity();
        String getVenueAddress();
        Integer getVenueCapacity();
        String getOrganizerName();
        String getStaffStatus();
        String getAssignedAtUtc();
        default LocalDateTime getAssignedAt() {
            return utcTimestamp(getAssignedAtUtc());
        }
    }
}
