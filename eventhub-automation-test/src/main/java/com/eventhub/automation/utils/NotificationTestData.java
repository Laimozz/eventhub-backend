package com.eventhub.automation.utils;

import com.eventhub.automation.config.ConfigurationManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Truy vấn và khởi tạo dữ liệu bảng notifications cho kịch bản UC06 - Xem và quản lý thông báo.
 * Mọi bản ghi chèn thêm đều được {@link DatabaseCleaner#rollbackToSnapshot} xóa sạch sau mỗi test.
 */
public final class NotificationTestData {

    private NotificationTestData() {
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    /** Chèn 1 thông báo mới cho tài khoản theo email và trả về id vừa tạo. */
    public static int insertNotification(String email, String title, String content, String type, boolean isRead) {
        AuthTestData.UserRecord user = AuthTestData.requireUserExists(email);
        String sql = """
                INSERT INTO notifications (users_id, title, content, type, is_read, created_at)
                VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, user.id());
            stmt.setString(2, title);
            stmt.setString(3, content);
            stmt.setString(4, type);
            stmt.setBoolean(5, isRead);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new IllegalStateException("Không lấy được id thông báo vừa chèn");
        } catch (SQLException e) {
            throw new IllegalStateException("Không chèn được thông báo kiểm thử: " + e.getMessage(), e);
        }
    }

    /** Đếm số thông báo chưa đọc của tài khoản trong bảng notifications. */
    public static int countUnread(String email) {
        String sql = """
                SELECT COUNT(*)
                FROM notifications n
                JOIN users u ON u.id = n.users_id
                WHERE LOWER(u.email) = LOWER(?)
                  AND n.is_read = false
                """;
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không đếm được thông báo chưa đọc: " + e.getMessage(), e);
        }
    }

    /** Kiểm tra trạng thái is_read của một thông báo theo id. */
    public static boolean isNotificationRead(int notificationId) {
        String sql = "SELECT is_read FROM notifications WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, notificationId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getBoolean("is_read");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không kiểm tra được trạng thái thông báo id=" + notificationId, e);
        }
    }
}

