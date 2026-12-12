package com.eventhub.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Hộp thư Outbox cho AI: mỗi lần tạo, sửa, duyệt hoặc hủy sự kiện thì ghi 1 thư vào event_ai_sync_logs.
 * AI service đọc thư PENDING, tạo lại vector của sự kiện rồi đánh dấu PROCESSED.
 *
 * Ghi chung transaction với việc lưu sự kiện (Propagation.MANDATORY): sự kiện lưu thành công thì
 * thư chắc chắn có, lỗi thì cả hai cùng hủy. Không cần AI service đang chạy, vì chỉ ghi vào DB.
 * Mỗi sự kiện chỉ có 1 dòng: sửa nhiều lần trước khi AI kịp đọc thì gộp lại, tăng edit_count.
 * Thời gian ghi theo giờ UTC, giống các bảng khác.
 */
@Service
@RequiredArgsConstructor
public class AiOutboxService {

    private static final String UPSERT_SQL = """
            INSERT INTO event_ai_sync_logs (event_id, action_type, status, edit_count, updated_at)
            VALUES (?, ?, 'PENDING', 1, CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
            ON CONFLICT (event_id) DO UPDATE SET
                action_type = EXCLUDED.action_type,
                status = 'PENDING',
                edit_count = event_ai_sync_logs.edit_count + 1,
                updated_at = EXCLUDED.updated_at
            """;

    private final JdbcTemplate jdbc;

    /** actionType: INSERT, UPDATE, APPROVED, REJECTED hoặc CANCELED. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void logEventOutbox(Integer eventId, String actionType) {
        jdbc.update(UPSERT_SQL, eventId, actionType);
    }
}
