package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.DatabaseCleaner;
import org.testng.Assert;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Lớp nền cho bộ test UC20 - Quản lý nhân viên sự kiện (Organizer).
 */
public abstract class EventStaffTestSupport extends BaseTest {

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

    /** Tạo sự kiện tạm thuộc Organizer với trạng thái chỉ định (APPROVED / PENDING_APPROVAL / CANCELED). */
    protected int seedEventForStaffManagement(String organizerEmail, String eventName, String status) {
        String findUserSql = "SELECT id FROM users WHERE LOWER(email) = LOWER(?)";
        String insertEventSql = """
                INSERT INTO events (
                    name, description, status,
                    categories_id, venues_id, organizer_id, reviewed_by,
                    start_time, end_time, reviewed_at, created_at, updated_at, version,
                    banner_image_url, thumbnail_image_url
                ) VALUES (
                    ?, 'Sự kiện kiểm thử quản lý nhân viên UC20.', ?,
                    7, 7, ?, CASE WHEN ? = 'APPROVED' THEN 22 ELSE NULL END,
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') + INTERVAL '12 days',
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') + INTERVAL '12 days 4 hours',
                    CASE WHEN ? = 'APPROVED' THEN (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') ELSE NULL END,
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
                    (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
                    0,
                    'https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=1600&q=80',
                    'https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=800&q=75'
                )
                RETURNING id
                """;
        try (Connection conn = getConnection()) {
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
            try (PreparedStatement ps = conn.prepareStatement(insertEventSql)) {
                ps.setString(1, eventName);
                ps.setString(2, status);
                ps.setInt(3, organizerId);
                ps.setString(4, status);
                ps.setString(5, status);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể tạo sự kiện kiểm thử UC20: " + e.getMessage(), e);
        }
    }

    /** Tạo tài khoản Customer tạm (email auto_*) để kiểm thử phân công nâng vai trò CUSTOMER -> STAFF. */
    protected String createTemporaryCustomerAccount() {
        String email = "auto_cust_to_staff_" + System.currentTimeMillis() + "@eventhub.test";
        String sql = """
                INSERT INTO users (email, password, full_name, phone, role, status, created_at, updated_at)
                VALUES (?, ?, 'Khách Hàng Chuyển Staff UC20', '0909111222', 'CUSTOMER', 'ACTIVE',
                        (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'), (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'))
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, DatabaseCleaner.DEFAULT_PASSWORD_BCRYPT);
            ps.executeUpdate();
            return email;
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể tạo tài khoản Customer tạm cho UC20: " + e.getMessage(), e);
        }
    }

    protected String queryEventStaffStatus(int eventId, String staffEmail) {
        String sql = """
                SELECT es.status
                FROM event_staffs es
                JOIN users u ON u.id = es.staff_id
                WHERE es.events_id = ? AND LOWER(u.email) = LOWER(?)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setString(2, staffEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn trạng thái event_staffs: " + e.getMessage(), e);
        }
    }

    protected String queryUserRole(String email) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT role FROM users WHERE LOWER(email) = LOWER(?)")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn vai trò user: " + e.getMessage(), e);
        }
    }

    protected int countStaffsOfEvent(int eventId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM event_staffs WHERE events_id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm event_staffs: " + e.getMessage(), e);
        }
    }
}

