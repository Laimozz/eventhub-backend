package com.eventhub.automation.tests.uc24_ai_assistant;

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
 * Lớp nền cho bộ test UC24 - Sử dụng Trợ lý AI phân tích dữ liệu (Organizer).
 */
public abstract class AiAssistantTestSupport extends BaseTest {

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

    protected int countOrganizerAiConversations(String organizerEmail) {
        String sql = """
                SELECT COUNT(*)
                FROM ai_conversations c
                JOIN users u ON u.id = c.users_id
                WHERE LOWER(u.email) = LOWER(?)
                  AND UPPER(c.owner_role) = 'ORGANIZER'
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm hội thoại AI của Organizer: " + e.getMessage(), e);
        }
    }

    /** Ghi nhận mức tiêu thụ token vượt hạn mức tháng trong bảng ai_usage (tự rollback sau test). */
    protected void exhaustMonthlyTokenQuota(String organizerEmail) {
        String sql = """
                INSERT INTO ai_usage (users_id, ai_conversations_id, input_tokens, output_tokens, created_at)
                SELECT id, NULL, 100000000, 0, (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
                FROM users
                WHERE LOWER(email) = LOWER(?)
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            int inserted = ps.executeUpdate();
            Assert.assertEquals(inserted, 1, "Không thể chèn bản ghi ai_usage vượt hạn mức token");
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi thiết lập trạng thái hết token: " + e.getMessage(), e);
        }
    }
}

