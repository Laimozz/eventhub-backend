package com.eventhub.automation.utils;

import com.eventhub.automation.config.ConfigurationManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Tiện ích CSDL hỗ trợ kiểm thử UC07 - Trò chuyện với Chatbot AI.
 */
public final class AiChatTestData {

    private AiChatTestData() {
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    public static int getMaxConversationId() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(MAX(id), 0) FROM ai_conversations");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Không đọc được max ai_conversations.id: " + e.getMessage(), e);
        }
    }

    public static void deleteConversationsAfter(int maxConversationId) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM ai_messages WHERE ai_conversations_id > ?")) {
                    ps.setInt(1, maxConversationId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM ai_conversations WHERE id > ?")) {
                    ps.setInt(1, maxConversationId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể dọn dữ liệu ai_conversations sau test: " + e.getMessage(), e);
        }
    }

    public static int findUserIdByEmail(String email) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE LOWER(email) = LOWER(?)")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new IllegalStateException("Không tìm thấy user trong CSDL: " + email);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn user: " + e.getMessage(), e);
        }
    }

    public static int countConversations(String email, String role) {
        int userId = findUserIdByEmail(email);
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM ai_conversations WHERE users_id = ? AND owner_role = ?")) {
            ps.setInt(1, userId);
            ps.setString(2, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm hội thoại AI: " + e.getMessage(), e);
        }
    }

    public static boolean conversationExists(int conversationId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM ai_conversations WHERE id = ?")) {
            ps.setInt(1, conversationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi kiểm tra tồn tại hội thoại AI: " + e.getMessage(), e);
        }
    }

    public static int countMessages(int conversationId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM ai_messages WHERE ai_conversations_id = ?")) {
            ps.setInt(1, conversationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm tin nhắn AI: " + e.getMessage(), e);
        }
    }

    /**
     * Tạo sẵn một hội thoại có đúng {@code messageCount} tin nhắn (luân phiên user/assistant)
     * để kiểm thử lịch sử, xóa hội thoại hoặc giới hạn 100 tin nhắn (50 lượt trao đổi).
     */
    public static int seedConversation(String email, String role, String title, int messageCount) {
        int userId = findUserIdByEmail(email);
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                int conversationId;
                try (PreparedStatement ps = conn.prepareStatement("""
                        INSERT INTO ai_conversations (users_id, owner_role, title, created_at, updated_at)
                        VALUES (?, ?, ?, (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'), (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'))
                        RETURNING id
                        """)) {
                    ps.setInt(1, userId);
                    ps.setString(2, role);
                    ps.setString(3, title);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        conversationId = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement("""
                        INSERT INTO ai_messages (ai_conversations_id, role, content, created_at)
                        VALUES (?, ?, ?, (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'))
                        """)) {
                    for (int i = 1; i <= messageCount; i++) {
                        boolean isUser = (i % 2 == 1);
                        ps.setInt(1, conversationId);
                        ps.setString(2, isUser ? "user" : "assistant");
                        ps.setString(3, isUser ? "Câu hỏi kiểm thử #" + i : "Phản hồi kiểm thử #" + i);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
                return conversationId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể seed hội thoại AI: " + e.getMessage(), e);
        }
    }
}

