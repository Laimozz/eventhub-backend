package com.eventhub.backend.repository;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Bảng last_change_passwords: hash các mật khẩu cũ của user và lúc bị thay (SQL thuần). */
@Repository
@RequiredArgsConstructor
public class LastChangePasswordRepository {
    private final JdbcTemplate jdbc;

    /** Hash các mật khẩu user đã thay trong {@code days} ngày gần nhất, mới nhất trước. */
    public List<String> findHashesWithinDays(Integer userId, int days) {
        return jdbc.queryForList("""
                SELECT password_hash FROM last_change_passwords
                WHERE users_id = ?
                  AND changed_at >= (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') - make_interval(days => ?)
                ORDER BY changed_at DESC
                """, String.class, userId, days);
    }

    /** Ghi 1 lần đổi mật khẩu: hash của mật khẩu vừa bị thay, thời điểm là bây giờ (UTC). */
    public void insert(Integer userId, String passwordHash) {
        jdbc.update("""
                INSERT INTO last_change_passwords (users_id, password_hash, changed_at)
                VALUES (?, ?, CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
                """, userId, passwordHash);
    }
}
