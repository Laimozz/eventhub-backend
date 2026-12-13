package com.eventhub.automation.utils;

import com.eventhub.automation.config.ConfigurationManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Tiện ích CSDL hỗ trợ kiểm thử UC14 - Xem sự kiện được phân công (Staff).
 */
public final class StaffTestData {

    private StaffTestData() {
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    /** Đếm số sự kiện đang được phân công (ACTIVE) của một tài khoản Staff. */
    public static int countAssignedActiveEvents(String staffEmail) {
        String sql = """
                SELECT COUNT(*)
                FROM event_staffs es
                JOIN users u ON u.id = es.staff_id
                WHERE LOWER(u.email) = LOWER(?) AND es.status = 'ACTIVE'
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm sự kiện phân công của staff: " + e.getMessage(), e);
        }
    }

    /** Tìm ID của 1 sự kiện đã duyệt mà tài khoản Staff KHÔNG được phân công (để kiểm thử từ chối truy cập). */
    public static int findUnassignedEventId(String staffEmail) {
        String sql = """
                SELECT e.id
                FROM events e
                WHERE e.status IN ('APPROVED', 'ONGOING', 'COMPLETED')
                  AND NOT EXISTS (
                      SELECT 1
                      FROM event_staffs es
                      JOIN users u ON u.id = es.staff_id
                      WHERE es.events_id = e.id
                        AND LOWER(u.email) = LOWER(?)
                        AND es.status = 'ACTIVE'
                  )
                ORDER BY e.id DESC
                LIMIT 1
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new IllegalStateException("Không tìm thấy sự kiện nào chưa phân công cho " + staffEmail);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn sự kiện chưa phân công: " + e.getMessage(), e);
        }
    }

    /**
     * Tạo nhanh 1 tài khoản Staff chưa được phân công sự kiện nào (mật khẩu mặc định EventHub@123).
     * Email bắt đầu bằng {@code auto_} để {@link DatabaseCleaner} tự động dọn sạch sau test.
     */
    public static String createUnassignedStaffAccount() {
        String email = "auto_staff_empty_" + System.currentTimeMillis() + "@eventhub.test";
        String sql = """
                INSERT INTO users (email, password, full_name, phone, role, status, created_at, updated_at)
                VALUES (?, ?, 'Nhân Viên Chưa Phân Công UC14', '0909888777', 'STAFF', 'ACTIVE',
                        (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'), (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'))
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, DatabaseCleaner.DEFAULT_PASSWORD_BCRYPT);
            ps.executeUpdate();
            return email;
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể tạo tài khoản Staff kiểm thử: " + e.getMessage(), e);
        }
    }
}

