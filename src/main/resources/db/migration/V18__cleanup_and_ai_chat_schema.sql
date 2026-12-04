-- =================================================================================
-- FILE: V18__cleanup_and_ai_chat_schema.sql
-- MỤC ĐÍCH:
--   PHẦN 1. Xóa các bảng / view AI cũ không còn dùng (AI service đã chuyển sang log file + bảng điểm riêng).
--   PHẦN 2. Gom toàn bộ bảng của AI service vào Flyway (trước đây AI tự tạo ngoài Flyway)
--           và chuẩn bị cho chatbot của khách hàng (CUSTOMER) bên cạnh chatbot của nhà tổ chức.
--
-- Chạy được cả trên DB mới tinh (Flyway chạy V1 -> V18) lẫn DB đã có sẵn bảng do AI service tạo
-- (dùng IF EXISTS / IF NOT EXISTS và kiểm tra cột trước khi đổi tên).
--
-- KẾT QUẢ SAU KHI CHẠY (28 bảng):
--   Tài khoản   : users, refresh_tokens, last_change_passwords
--   Sự kiện     : categories, venues, events, event_guests, event_staffs
--   Vé          : ticket_types, bookings, booking_items, tickets
--   Tài chính   : payments, payment_finances, refunds, organizer_wallets, withdrawal_requests, payout_transactions
--   Thông báo   : notifications
--   Chatbot     : ai_conversations, ai_messages, ai_plans, organizer_ai_subscriptions, ai_usage, ai_query_logs
--   Gợi ý (AI)  : event_ai_sync_logs, user_event_scores, user_score_states
--   (+ flyway_schema_history của Flyway)
-- =================================================================================


-- ---------------------------------------------------------------------------------
-- PHẦN 1: XÓA PHẦN THỪA
-- ---------------------------------------------------------------------------------

-- View thống kê phiên gợi ý cũ (tạo bởi file V11__add_recommendation_session_tracking.sql chưa commit),
-- phải xóa trước vì phụ thuộc vào 2 bảng bên dưới.
DROP VIEW IF EXISTS v_recommendation_session_metrics;
DROP VIEW IF EXISTS ai_recommendation_sessions;

-- Lịch sử tương tác user-sự kiện: luồng ghi đã tắt (AiOutboxService.AI_MAINTENANCE_MODE),
-- AI service đọc hành vi từ file log và lưu điểm vào user_event_scores -> bảng này chỉ còn dữ liệu cũ.
-- Policy RLS và quyền GRANT trên bảng sẽ tự mất theo bảng.
DROP TABLE IF EXISTS user_event_interactions;

-- Log 6 card gợi ý: AI service không đọc/ghi; phiên gợi ý nằm trong user_score_states.sessions.
DROP TABLE IF EXISTS ai_recommendation_logs;

-- Hộp thư đồng bộ user cho AI: AI service không đọc bảng này (đọc thẳng bảng users).
DROP TABLE IF EXISTS user_ai_sync_logs;


-- ---------------------------------------------------------------------------------
-- PHẦN 2: CHATBOT (nhà tổ chức + khách hàng)
-- ---------------------------------------------------------------------------------

-- 2.1 Cuộc trò chuyện: phân biệt chatbot của backend (OpenRouter) và chatbot của AI service
--     để lịch sử 2 nơi không bị lẫn vào nhau. owner_role (V16) đã phân biệt CUSTOMER / ORGANIZER.
ALTER TABLE ai_conversations ADD COLUMN IF NOT EXISTS source VARCHAR(20) NOT NULL DEFAULT 'BACKEND';

-- Cuộc trò chuyện đã có dữ liệu token/log của AI service thì là của AI service
DO $$
BEGIN
    IF to_regclass('ai_usage') IS NOT NULL THEN
        UPDATE ai_conversations SET source = 'AI_SERVICE'
        WHERE id IN (SELECT ai_conversations_id FROM ai_usage WHERE ai_conversations_id IS NOT NULL);
    END IF;
    IF to_regclass('ai_query_logs') IS NOT NULL THEN
        UPDATE ai_conversations SET source = 'AI_SERVICE'
        WHERE id IN (SELECT ai_conversations_id FROM ai_query_logs WHERE ai_conversations_id IS NOT NULL);
    END IF;
END $$;

ALTER TABLE ai_conversations DROP CONSTRAINT IF EXISTS ck_ai_conversation_source;
ALTER TABLE ai_conversations ADD CONSTRAINT ck_ai_conversation_source
    CHECK (source IN ('BACKEND', 'AI_SERVICE'));

CREATE INDEX IF NOT EXISTS idx_ai_conversations_source_owner_updated
    ON ai_conversations (source, users_id, owner_role, updated_at DESC, id DESC);


-- 2.2 Gói AI bán cho nhà tổ chức (khách hàng dùng miễn phí, giới hạn theo ngày đặt trong code)
CREATE TABLE IF NOT EXISTS ai_plans (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    monthly_token_limit INTEGER NOT NULL,          -- số token được dùng mỗi tháng
    price NUMERIC(12, 2) NOT NULL,                 -- giá gói (VND / tháng)
    created_at TIMESTAMP NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
);

CREATE TABLE IF NOT EXISTS organizer_ai_subscriptions (
    id SERIAL PRIMARY KEY,
    organizer_id INTEGER NOT NULL REFERENCES users(id),
    ai_plans_id INTEGER NOT NULL REFERENCES ai_plans(id),
    status VARCHAR(20) NOT NULL,                   -- ACTIVE / EXPIRED / CANCELED
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
);
CREATE INDEX IF NOT EXISTS idx_organizer_ai_subscriptions_organizer
    ON organizer_ai_subscriptions (organizer_id, status);


-- 2.3 Token đã dùng mỗi lần gọi LLM - dùng chung cho mọi vai trò nên đổi organizer_id -> users_id.
--     Nhà tổ chức: hạn mức tháng theo gói. Khách hàng: hạn mức ngày (đếm từ bảng này).
CREATE TABLE IF NOT EXISTS ai_usage (
    id SERIAL PRIMARY KEY,
    users_id INTEGER NOT NULL REFERENCES users(id),
    ai_conversations_id INTEGER,
    input_tokens INTEGER NOT NULL,
    output_tokens INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- 2.4 Log từng câu hỏi để xem lại AI sai ở đâu (không hiện cho người dùng)
CREATE TABLE IF NOT EXISTS ai_query_logs (
    id SERIAL PRIMARY KEY,
    users_id INTEGER NOT NULL REFERENCES users(id),
    ai_conversations_id INTEGER,
    question VARCHAR(1000) NOT NULL,
    answer_type VARCHAR(20) NOT NULL,              -- sql / clarify / refuse / answer
    sql_text TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,                   -- OK / BLOCKED / SQL_ERROR / CLARIFY / REFUSE
    row_count INTEGER NOT NULL,
    error_text TEXT NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- Bảng cũ do AI service tạo vẫn dùng cột organizer_id -> đổi tên, giữ nguyên dữ liệu
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'ai_usage' AND column_name = 'organizer_id') THEN
        ALTER TABLE ai_usage RENAME COLUMN organizer_id TO users_id;
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'ai_query_logs' AND column_name = 'organizer_id') THEN
        ALTER TABLE ai_query_logs RENAME COLUMN organizer_id TO users_id;
    END IF;
END $$;

DROP INDEX IF EXISTS idx_ai_usage_organizer_time;
DROP INDEX IF EXISTS idx_ai_query_logs_organizer_time;
CREATE INDEX IF NOT EXISTS idx_ai_usage_user_time ON ai_usage (users_id, created_at);
CREATE INDEX IF NOT EXISTS idx_ai_query_logs_user_time ON ai_query_logs (users_id, created_at);

-- Xóa cuộc trò chuyện (backend cho phép) không được bị chặn bởi log/token:
-- giữ lại dòng token để vẫn tính đúng hạn mức, chỉ bỏ liên kết.
ALTER TABLE ai_usage DROP CONSTRAINT IF EXISTS ai_usage_ai_conversations_id_fkey;
ALTER TABLE ai_usage ADD CONSTRAINT ai_usage_ai_conversations_id_fkey
    FOREIGN KEY (ai_conversations_id) REFERENCES ai_conversations(id) ON DELETE SET NULL;

ALTER TABLE ai_query_logs DROP CONSTRAINT IF EXISTS ai_query_logs_ai_conversations_id_fkey;
ALTER TABLE ai_query_logs ADD CONSTRAINT ai_query_logs_ai_conversations_id_fkey
    FOREIGN KEY (ai_conversations_id) REFERENCES ai_conversations(id) ON DELETE SET NULL;


-- ---------------------------------------------------------------------------------
-- PHẦN 3: BẢNG ĐIỂM GỢI Ý CỦA AI SERVICE (giữ đúng cấu trúc worker đang tạo)
-- Thời gian là số giây từ 1970 (giống time.time() của Python). Worker vẫn chạy
-- CREATE TABLE IF NOT EXISTS lúc bật nên 2 nơi không xung đột.
-- ---------------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS user_event_scores (
    user_id           BIGINT           NOT NULL,
    event_id          BIGINT           NOT NULL,
    score_value       DOUBLE PRECISION NOT NULL,
    score_time        DOUBLE PRECISION NOT NULL,
    bought            BOOLEAN          NOT NULL DEFAULT FALSE,
    bought_time       DOUBLE PRECISION,
    view_window_start DOUBLE PRECISION,
    view_window_best  DOUBLE PRECISION,
    PRIMARY KEY (user_id, event_id)
);

CREATE TABLE IF NOT EXISTS user_score_states (
    user_id         BIGINT      PRIMARY KEY,
    last_batch_name VARCHAR(64) NOT NULL DEFAULT '',
    sessions        JSONB       NOT NULL DEFAULT '{}'
);
