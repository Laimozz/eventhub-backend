package com.eventhub.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Hộp thư Outbox cho AI: ghi nhận thêm/sửa sự kiện vào event_ai_sync_logs để AI service cập nhật vector.
 * (Hành vi user đi qua file log của AI service, không ghi vào DB của backend.)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiOutboxService {

    private final JdbcTemplate jdbc;

    // Tạm thời bật chế độ bảo trì hệ thống AI
    private static final boolean AI_MAINTENANCE_MODE = true;

    /**
     * Ghi nhận sự kiện vào hộp thư Outbox `event_ai_sync_logs`.
     * Gọi bên trong các method có @Transactional khi tạo, sửa, hoặc duyệt sự kiện.
     */
    @Transactional
    public void logEventOutbox(Integer eventId, String actionType) {
        if (AI_MAINTENANCE_MODE || eventId == null) return;
        try {
            String sql = """
                INSERT INTO event_ai_sync_logs (event_id, action_type, status, edit_count, updated_at)
                VALUES (?, ?, 'PENDING', 1, CURRENT_TIMESTAMP)
                ON CONFLICT (event_id)
                DO UPDATE SET
                    action_type = EXCLUDED.action_type,
                    status = 'PENDING',
                    edit_count = event_ai_sync_logs.edit_count + 1,
                    updated_at = CURRENT_TIMESTAMP
            """;
            jdbc.update(sql, eventId, actionType != null ? actionType.toUpperCase() : "UPDATE");
        } catch (Exception e) {
            log.warn("Lỗi khi ghi sự kiện #{} vào outbox event_ai_sync_logs: {}", eventId, e.getMessage());
        }
    }
}
