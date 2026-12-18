package com.eventhub.backend.service;

import com.eventhub.backend.exception.AdminException;
import org.springframework.http.HttpStatus;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Set;

/** Calendar dates supplied by clients are Vietnam dates; database timestamps are UTC. */
public record AdminReportFilter(String type, LocalDate from, LocalDate to, String status, Integer eventId) {
    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    public static AdminReportFilter of(String type, LocalDate from, LocalDate to, String status, Integer eventId) {
        if (!Set.of("overview", "withdrawals", "refunds").contains(type)) bad("Loại báo cáo không hợp lệ");
        LocalDate today = LocalDate.now(ZONE);
        from = from == null ? today.withDayOfMonth(1) : from;
        to = to == null ? today : to;
        if (from.isAfter(to) || ChronoUnit.DAYS.between(from, to) > 365 || to.isAfter(today))
            bad("Chọn khoảng ngày hợp lệ, tối đa 366 ngày và không vượt quá hôm nay");
        status = status == null || status.isBlank() ? null : status.trim();
        Set<String> allowed = switch (type) {
            case "withdrawals" -> Set.of("PENDING", "APPROVED", "REJECTED", "CANCELLED");
            case "refunds" -> Set.of("NOT_CREATED", "WAITING", "QUEUED", "PROCESSING", "COMPLETED", "FAILED", "RECONCILIATION");
            default -> Set.of();
        };
        if (status != null && !allowed.contains(status)) bad("Trạng thái báo cáo không hợp lệ");
        if (eventId != null && (eventId <= 0 || !type.equals("refunds"))) bad("Mã sự kiện không hợp lệ");
        return new AdminReportFilter(type, from, to, status, eventId);
    }
    public LocalDateTime startUtc() { return from.atStartOfDay(ZONE).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime(); }
    public LocalDateTime endUtc() { return to.plusDays(1).atStartOfDay(ZONE).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime(); }
    private static void bad(String message) { throw new AdminException(HttpStatus.BAD_REQUEST, "INVALID_REPORT_FILTER", message); }
}
