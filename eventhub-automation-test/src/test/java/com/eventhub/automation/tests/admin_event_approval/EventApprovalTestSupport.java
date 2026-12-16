package com.eventhub.automation.tests.admin_event_approval;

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
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp nền cho bộ test UC25 - Xét duyệt sự kiện (Admin).
 */
public abstract class EventApprovalTestSupport extends BaseTest {

    private final List<EventBackup> modifiedEvents = new ArrayList<>();

    @AfterMethod(alwaysRun = true)
    public void restoreModifiedEvents() {
        if (modifiedEvents.isEmpty()) {
            return;
        }
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE events SET status = ?, reject_reason = ?, reviewed_by = ?, reviewed_at = ?, version = ? WHERE id = ?")) {
            for (EventBackup b : modifiedEvents) {
                ps.setString(1, b.status());
                ps.setString(2, b.rejectReason());
                if (b.reviewedBy() == null) {
                    ps.setNull(3, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(3, b.reviewedBy());
                }
                ps.setTimestamp(4, b.reviewedAt());
                ps.setLong(5, b.version());
                ps.setInt(6, b.eventId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi khôi phục trạng thái sự kiện sau test UC25: " + e.getMessage(), e);
        } finally {
            modifiedEvents.clear();
        }
    }

    private void backupEventIfNeeded(Connection conn, int eventId) throws SQLException {
        if (modifiedEvents.stream().anyMatch(b -> b.eventId() == eventId)) {
            return;
        }
        try (PreparedStatement sel = conn.prepareStatement(
                "SELECT status, reject_reason, reviewed_by, reviewed_at, COALESCE(version, 0) AS version FROM events WHERE id = ?")) {
            sel.setInt(1, eventId);
            try (ResultSet rs = sel.executeQuery()) {
                if (rs.next()) {
                    Integer reviewedBy = rs.getObject("reviewed_by") == null ? null : rs.getInt("reviewed_by");
                    modifiedEvents.add(new EventBackup(
                            eventId,
                            rs.getString("status"),
                            rs.getString("reject_reason"),
                            reviewedBy,
                            rs.getTimestamp("reviewed_at"),
                            rs.getLong("version")));
                }
            }
        }
    }

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    protected void loginAsAdmin() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getAdminEmail(),
                ConfigurationManager.getAdminPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Admin thất bại");
    }

    /**
     * Đảm bảo có ít nhất 1 sự kiện ở trạng thái PENDING_APPROVAL (tái sử dụng sự kiện seed có vé,
     * DatabaseCleaner sẽ tự rollback sau mỗi test).
     */
    protected int preparePendingApprovalEvent() {
        String findPendingSql = """
                SELECT e.id
                FROM events e
                WHERE e.status = 'PENDING_APPROVAL'
                  AND EXISTS (SELECT 1 FROM ticket_types t WHERE t.events_id = e.id)
                ORDER BY e.id ASC
                LIMIT 1
                """;
        try (Connection conn = getConnection();
             PreparedStatement findPs = conn.prepareStatement(findPendingSql);
             ResultSet rs = findPs.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi tìm sự kiện PENDING_APPROVAL: " + e.getMessage(), e);
        }

        // Nếu seed chưa có sự kiện PENDING_APPROVAL, chuyển tạm 1 sự kiện có vé sang PENDING_APPROVAL
        String pickSql = """
                SELECT e.id
                FROM events e
                WHERE EXISTS (SELECT 1 FROM ticket_types t WHERE t.events_id = e.id)
                ORDER BY e.id DESC
                LIMIT 1
                """;
        try (Connection conn = getConnection();
             PreparedStatement pickPs = conn.prepareStatement(pickSql);
             ResultSet rs = pickPs.executeQuery()) {
            Assert.assertTrue(rs.next(), "Không tìm thấy sự kiện nào có loại vé trong CSDL");
            int eventId = rs.getInt(1);
            backupEventIfNeeded(conn, eventId);
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE events SET status = 'PENDING_APPROVAL', reject_reason = NULL, reviewed_by = NULL, reviewed_at = NULL WHERE id = ?")) {
                upd.setInt(1, eventId);
                upd.executeUpdate();
            }
            return eventId;
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi chuẩn bị sự kiện PENDING_APPROVAL: " + e.getMessage(), e);
        }
    }

    /** Đảm bảo không có sự kiện nào ở trạng thái PENDING_APPROVAL cho test danh sách trống (Ngoại lệ 2.1). */
    protected void clearAllPendingApprovalEvents() {
        try (Connection conn = getConnection()) {
            try (PreparedStatement sel = conn.prepareStatement("SELECT id FROM events WHERE status = 'PENDING_APPROVAL'");
                 ResultSet rs = sel.executeQuery()) {
                while (rs.next()) {
                    backupEventIfNeeded(conn, rs.getInt(1));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE events SET status = 'APPROVED' WHERE status = 'PENDING_APPROVAL'")) {
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi dọn sự kiện PENDING_APPROVAL: " + e.getMessage(), e);
        }
    }

    /** Giả lập Ban tổ chức chỉnh sửa hồ sơ trong lúc Admin đang xem (tăng version của sự kiện). */
    protected void bumpEventVersion(int eventId) {
        try (Connection conn = getConnection()) {
            backupEventIfNeeded(conn, eventId);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE events SET version = COALESCE(version, 0) + 1 WHERE id = ?")) {
                ps.setInt(1, eventId);
                int updated = ps.executeUpdate();
                Assert.assertEquals(updated, 1, "Không thể cập nhật version cho sự kiện #" + eventId);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi cập nhật version sự kiện: " + e.getMessage(), e);
        }
    }

    protected String getEventStatus(int eventId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT status FROM events WHERE id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đọc trạng thái sự kiện: " + e.getMessage(), e);
        }
    }

    protected String getEventRejectReason(int eventId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT reject_reason FROM events WHERE id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đọc lý do từ chối sự kiện: " + e.getMessage(), e);
        }
    }

    protected int countNotificationsForEventOrganizer(int eventId, String type) {
        String sql = """
                SELECT COUNT(*)
                FROM notifications n
                JOIN events e ON e.organizer_id = n.users_id
                WHERE e.id = ? AND UPPER(n.type) = UPPER(?)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm thông báo cho Organizer: " + e.getMessage(), e);
        }
    }

    private record EventBackup(int eventId, String status, String rejectReason, Integer reviewedBy,
                               Timestamp reviewedAt, long version) {
    }
}

