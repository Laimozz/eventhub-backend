package com.eventhub.backend.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eventhub.backend.repository.LastChangePasswordRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PasswordHistoryServiceTest {

    @Mock
    private LastChangePasswordRepository history;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordHistoryService service;

    @Test
    void ensureNotReused_WhenMatchesHashWithin45Days_ShouldThrow400() {
        when(history.findHashesWithinDays(1, 45)).thenReturn(List.of("hash_a", "hash_b"));
        when(passwordEncoder.matches("Secret123@", "hash_a")).thenReturn(false);
        when(passwordEncoder.matches("Secret123@", "hash_b")).thenReturn(true);

        assertThatThrownBy(() -> service.ensureNotReused(1, "Secret123@"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("45 ngày");
    }

    @Test
    void ensureNotReused_WhenNoMatch_ShouldPass() {
        when(history.findHashesWithinDays(1, 45)).thenReturn(List.of("hash_a"));
        when(passwordEncoder.matches("Secret123@", "hash_a")).thenReturn(false);

        assertThatCode(() -> service.ensureNotReused(1, "Secret123@")).doesNotThrowAnyException();
    }

    @Test
    void record_ShouldInsertReplacedHash() {
        service.record(1, "old_hash");
        verify(history).insert(1, "old_hash");
    }
}
