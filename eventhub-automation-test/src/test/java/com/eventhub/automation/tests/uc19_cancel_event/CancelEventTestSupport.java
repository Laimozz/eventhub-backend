package com.eventhub.automation.tests.uc19_cancel_event;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Lớp nền cho bộ test UC19 - Hủy sự kiện (Organizer).
 * Hỗ trợ tạo sự kiện tạm trong PostgreSQL để kiểm thử hủy thật mà không ảnh hưởng dữ liệu seed;
 * toàn bộ dữ liệu phát sinh được DatabaseCleaner tự động rollback sau mỗi test.
 */
public abstract class CancelEventTestSupport extends BaseTest {

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    protected void loginAsOrganizer() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Organizer thất bại");
    }

    /**
     * Tạo nhanh 1 sự kiện tạm thuộc Organizer (kèm 1 loại vé ACTIVE) với trạng thái chỉ định
     * (ví dụ APPROVED hoặc CANCELED) để kiểm thử hủy sự kiện độc lập.
     */
    protected int seedOrganizerEvent(String organizerEmail, String eventName, String status) {
        String findUserSql = "SELECT id FROM users WHERE LOWER(email) = LOWER(?)";
        String insertEventSql = """
                INSERT INTO events (
                    name, description, status,
                    categories_id, venues_id, organizer_id, reviewed_by,
                    start_time, end_time, reviewed_at, created_at, updated_at, version,
                    banner_image_url, thumbnail_image_url, cancel_reason, canceled_at
                ) VALUES (
                    ?, 'Sự kiện kiểm thử tự động UC19.', ?,
                    7, 7, ?, 22,
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') + INTERVAL '15 days',
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') + INTERVAL '15 days 3 hours',
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
                    0,
                    'https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=1600&q=80',
                    'https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=800&q=75',
                    ?,
                    CASE WHEN ? = 'CANCELED' THEN (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') ELSE NULL END
                )
                RETURNING id
                """;
        String insertTicketSql = """
                INSERT INTO ticket_types (
                    events_id, name, description, price,
                    quantity, remaining_quantity, reserved_quantity,
                    sale_start_time, sale_end_time, status, image_url
                ) VALUES (
                    ?, 'Vé Tiêu chuẩn UC19', 'Loại vé kiểm thử hủy sự kiện', 200000.00,
                    50, 50, 0,
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') - INTERVAL '1 day',
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') + INTERVAL '14 days',
                    ?,
                    'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=800&q=75'
                )
                """;
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                int organizerId;
                try (PreparedStatement ps = conn.prepareStatement(findUserSql)) {
                    ps.setString(1, organizerEmail);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Không tìm thấy organizer: " + organizerEmail);
                        }
                        organizerId = rs.getInt(1);
                    }
                }
                int eventId;
                try (PreparedStatement ps = conn.prepareStatement(insertEventSql)) {
                    ps.setString(1, eventName);
                    ps.setString(2, status);
                    ps.setInt(3, organizerId);
                    ps.setString(4, "CANCELED".equals(status) ? "Lý do đã hủy trước đó." : null);
                    ps.setString(5, status);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        eventId = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(insertTicketSql)) {
                    ps.setInt(1, eventId);
                    ps.setString(2, "APPROVED".equals(status) ? "ACTIVE" : "INACTIVE");
                    ps.executeUpdate();
                }
                conn.commit();
                return eventId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể seed sự kiện cho UC19: " + e.getMessage(), e);
        }
    }

    protected int findCompletedEventId(String organizerEmail) {
        String sql = """
                SELECT e.id
                FROM events e
                JOIN users u ON u.id = e.organizer_id
                WHERE LOWER(u.email) = LOWER(?) AND e.status = 'COMPLETED'
                ORDER BY e.id DESC
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new IllegalStateException("Không tìm thấy sự kiện COMPLETED cho " + organizerEmail);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn sự kiện COMPLETED: " + e.getMessage(), e);
        }
    }

    protected String queryEventStatus(int eventId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT status FROM events WHERE id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn status sự kiện #" + eventId, e);
        }
    }

    protected String queryCancelReason(int eventId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT cancel_reason FROM events WHERE id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn cancel_reason sự kiện #" + eventId, e);
        }
    }

    protected int countActiveTicketTypes(int eventId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM ticket_types WHERE events_id = ? AND status = 'ACTIVE'")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm loại vé ACTIVE của sự kiện #" + eventId, e);
        }
    }
}

