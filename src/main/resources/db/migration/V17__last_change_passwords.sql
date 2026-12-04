-- Lịch sử đổi mật khẩu: mỗi lần user đổi mật khẩu, lưu hash của mật khẩu CŨ (vừa bị thay) và thời điểm đổi.
-- Dùng để chặn đặt lại mật khẩu đã dùng trong 45 ngày gần nhất (PasswordHistoryService).
CREATE TABLE IF NOT EXISTS last_change_passwords (
    id SERIAL PRIMARY KEY,
    users_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    password_hash VARCHAR(255) NOT NULL,      -- hash BCrypt của mật khẩu cũ, không lưu mật khẩu gốc
    changed_at TIMESTAMP NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
);

CREATE INDEX IF NOT EXISTS idx_last_change_passwords_user_time
    ON last_change_passwords (users_id, changed_at DESC);
