package com.eventhub.backend.service;

import com.eventhub.backend.repository.LastChangePasswordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Không cho đặt lại mật khẩu đã dùng trong {@value #REUSE_BLOCK_DAYS} ngày gần nhất. */
@Service
@RequiredArgsConstructor
public class PasswordHistoryService {
    public static final int REUSE_BLOCK_DAYS = 45;

    private final LastChangePasswordRepository history;
    private final PasswordEncoder passwordEncoder;

    /** Báo lỗi 400 nếu mật khẩu mới khớp với 1 mật khẩu đã bị thay trong 45 ngày gần nhất. */
    public void ensureNotReused(Integer userId, String newPassword) {
        boolean reused = history.findHashesWithinDays(userId, REUSE_BLOCK_DAYS).stream()
                .anyMatch(hash -> passwordEncoder.matches(newPassword, hash));
        if (reused) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Mật khẩu mới không được trùng với mật khẩu đã dùng trong " + REUSE_BLOCK_DAYS + " ngày gần nhất");
        }
    }

    /** Ghi lại mật khẩu vừa bị thay (đã dùng tới thời điểm đổi). */
    public void record(Integer userId, String replacedPasswordHash) {
        history.insert(userId, replacedPasswordHash);
    }
}
