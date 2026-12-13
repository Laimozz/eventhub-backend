package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Lớp nền cho bộ test UC18 - Xem và chỉnh sửa sự kiện (Organizer).
 * Tự động khôi phục sự kiện seed nếu test thực hiện chỉnh sửa thực tế trong CSDL.
 */
public abstract class EditEventTestSupport extends BaseTest {

    protected record EventBackup(
            int eventId,
            String name,
            String description,
            String status,
            Integer reviewedBy,
            Timestamp reviewedAt,
            String rejectReason) {
    }

    private EventBackup eventBackup;

    @AfterMethod(alwaysRun = true)
    public void restoreBackedUpEvent() {
        if (eventBackup == null || !ConfigurationManager.isDbRollbackEnabled()) {
            eventBackup = null;
            return;
        }
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("""
                        UPDATE events
                        SET name = ?, description = ?, status = ?, reviewed_by = ?, reviewed_at = ?, reject_reason = ?
                        WHERE id = ?
                        """)) {
                    ps.setString(1, eventBackup.name());
                    ps.setString(2, eventBackup.description());
                    ps.setString(3, eventBackup.status());
                    ps.setObject(4, eventBackup.reviewedBy());
                    ps.setTimestamp(5, eventBackup.reviewedAt());
                    ps.setString(6, eventBackup.rejectReason());
                    ps.setInt(7, eventBackup.eventId());
                    ps.executeUpdate();
                }
                if ("APPROVED".equals(eventBackup.status())) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE ticket_types SET status = 'ACTIVE' WHERE events_id = ?")) {
                        ps.setInt(1, eventBackup.eventId());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể khôi phục sự kiện #" + eventBackup.eventId(), e);
        } finally {
            eventBackup = null;
        }
    }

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

    protected int countOrganizerEvents(String organizerEmail) {
        String sql = """
                SELECT COUNT(*)
                FROM events e
                JOIN users u ON u.id = e.organizer_id
                WHERE LOWER(u.email) = LOWER(?)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm sự kiện của Organizer: " + e.getMessage(), e);
        }
    }

    protected int findEditableFutureEventId(String organizerEmail) {
        String sql = """
                SELECT e.id
                FROM events e
                JOIN users u ON u.id = e.organizer_id
                WHERE LOWER(u.email) = LOWER(?)
                  AND e.status IN ('APPROVED', 'PENDING_APPROVAL', 'REJECTED')
                  AND e.start_time > (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') + INTERVAL '2 days'
                ORDER BY e.start_time DESC, e.id DESC
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new IllegalStateException("Không tìm thấy sự kiện có thể chỉnh sửa cho " + organizerEmail);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn sự kiện chỉnh sửa: " + e.getMessage(), e);
        }
    }

    protected int findEventIdByStatus(String organizerEmail, String status) {
        String sql = """
                SELECT e.id
                FROM events e
                JOIN users u ON u.id = e.organizer_id
                WHERE LOWER(u.email) = LOWER(?) AND e.status = ?
                ORDER BY e.id DESC
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new IllegalStateException("Không tìm thấy sự kiện trạng thái " + status + " cho " + organizerEmail);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn sự kiện theo trạng thái: " + e.getMessage(), e);
        }
    }

    protected void backupEvent(int eventId) {
        String sql = "SELECT name, description, status, reviewed_by, reviewed_at, reject_reason FROM events WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    eventBackup = new EventBackup(
                            eventId,
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("status"),
                            (Integer) rs.getObject("reviewed_by"),
                            rs.getTimestamp("reviewed_at"),
                            rs.getString("reject_reason"));
                    return;
                }
            }
            throw new IllegalStateException("Không tìm thấy sự kiện #" + eventId + " để backup");
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi backup sự kiện #" + eventId, e);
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
            throw new IllegalStateException("Lỗi truy vấn trạng thái sự kiện #" + eventId, e);
        }
    }

    protected String queryEventName(int eventId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT name FROM events WHERE id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn tên sự kiện #" + eventId, e);
        }
    }
}

