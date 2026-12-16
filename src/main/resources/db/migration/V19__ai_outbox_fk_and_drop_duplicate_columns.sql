-- V19: chuẩn hóa CSDL trước buổi báo cáo
--   1. Hộp thư AI (event_ai_sync_logs): bỏ 3 trigger của V7, từ nay backend ghi thư bằng
--      AiOutboxService.logEventOutbox() khi tạo / sửa / duyệt / từ chối / hủy sự kiện.
--      Trigger trên ticket_types chạy cả khi đặt vé (đổi số vé còn lại) nên AI tạo lại vector thừa.
--      Thời gian trong hộp thư đổi sang giờ UTC như các bảng khác.
--   2. Hai bảng điểm của AI (user_event_scores, user_score_states): đổi user_id / event_id
--      từ BIGINT sang INTEGER cho khớp users.id / events.id, thêm khóa ngoại ON DELETE CASCADE.
--      AI service cũng tạo 2 bảng này (CREATE TABLE IF NOT EXISTS) với cùng định nghĩa.
--   3. Bỏ cột thừa users.preferred_categories (không còn nơi nào dùng).
--   4. Bỏ cột trùng withdrawal_requests.transaction_code: mã chuyển khoản chỉ lưu ở
--      payout_transactions.transaction_code (đã có UNIQUE). API đọc mã từ giao dịch chi trả.

-- ---------- 1. Hộp thư AI ----------
DROP TRIGGER IF EXISTS trg_events_ai_sync ON events;
DROP TRIGGER IF EXISTS trg_event_guests_ai_sync ON event_guests;
DROP TRIGGER IF EXISTS trg_ticket_types_ai_sync ON ticket_types;
DROP FUNCTION IF EXISTS fn_notify_event_for_ai();
DROP FUNCTION IF EXISTS fn_notify_guest_for_ai();
DROP FUNCTION IF EXISTS fn_notify_ticket_type_for_ai();

-- Thư cũ do trigger ghi theo giờ của phiên DB, đổi về UTC (phiên đang ở UTC thì không đổi gì)
UPDATE event_ai_sync_logs
SET updated_at = (updated_at AT TIME ZONE current_setting('TimeZone')) AT TIME ZONE 'UTC',
    processed_at = (processed_at AT TIME ZONE current_setting('TimeZone')) AT TIME ZONE 'UTC';
ALTER TABLE event_ai_sync_logs ALTER COLUMN updated_at SET DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');

-- ---------- 2. Bảng điểm của AI ----------
CREATE TABLE IF NOT EXISTS user_event_scores (
    user_id           INTEGER          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    event_id          INTEGER          NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    score_value       DOUBLE PRECISION NOT NULL,
    score_time        DOUBLE PRECISION NOT NULL,
    bought            BOOLEAN          NOT NULL DEFAULT FALSE,
    bought_time       DOUBLE PRECISION,
    view_window_start DOUBLE PRECISION,
    view_window_best  DOUBLE PRECISION,
    PRIMARY KEY (user_id, event_id)
);

CREATE TABLE IF NOT EXISTS user_score_states (
    user_id         INTEGER     PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    last_batch_name VARCHAR(64) NOT NULL DEFAULT '',
    sessions        JSONB       NOT NULL DEFAULT '{}'
);

-- Bảng đã có từ trước (AI service tạo, kiểu BIGINT, chưa có khóa ngoại):
-- xóa dòng mồ côi rồi đổi kiểu, thêm khóa ngoại
DELETE FROM user_event_scores s
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.id = s.user_id)
   OR NOT EXISTS (SELECT 1 FROM events e WHERE e.id = s.event_id);
DELETE FROM user_score_states s
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.id = s.user_id);

ALTER TABLE user_event_scores ALTER COLUMN user_id TYPE INTEGER, ALTER COLUMN event_id TYPE INTEGER;
ALTER TABLE user_score_states ALTER COLUMN user_id TYPE INTEGER;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'user_event_scores'::regclass AND contype = 'f'
                   AND confrelid = 'users'::regclass) THEN
        ALTER TABLE user_event_scores ADD CONSTRAINT fk_user_event_scores_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'user_event_scores'::regclass AND contype = 'f'
                   AND confrelid = 'events'::regclass) THEN
        ALTER TABLE user_event_scores ADD CONSTRAINT fk_user_event_scores_event
            FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'user_score_states'::regclass AND contype = 'f'
                   AND confrelid = 'users'::regclass) THEN
        ALTER TABLE user_score_states ADD CONSTRAINT fk_user_score_states_user
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
    END IF;
END $$;

-- PostgreSQL không tự tạo chỉ mục cho phía tham chiếu; khóa chính đã bắt đầu bằng user_id
CREATE INDEX IF NOT EXISTS idx_user_event_scores_event ON user_event_scores (event_id);

-- ---------- 3. Cột thừa của users ----------
ALTER TABLE users DROP COLUMN IF EXISTS preferred_categories;

-- ---------- 4. Mã chuyển khoản trùng ở withdrawal_requests ----------
-- Yêu cầu đã duyệt có mã mà chưa có giao dịch chi trả mang mã đó thì tạo giao dịch trước, không mất mã
INSERT INTO payout_transactions (withdrawal_requests_id, amount, transaction_code, status, initiated_at, completed_at, created_at, updated_at)
SELECT w.id, w.amount, w.transaction_code, 'COMPLETED',
       COALESCE(w.processed_at, w.updated_at, CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
       COALESCE(w.processed_at, w.updated_at, CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
       COALESCE(w.processed_at, w.updated_at, CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
       COALESCE(w.processed_at, w.updated_at, CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
FROM withdrawal_requests w
WHERE w.status = 'APPROVED' AND w.transaction_code IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM payout_transactions p WHERE p.transaction_code = w.transaction_code);

ALTER TABLE withdrawal_requests DROP COLUMN IF EXISTS transaction_code;
