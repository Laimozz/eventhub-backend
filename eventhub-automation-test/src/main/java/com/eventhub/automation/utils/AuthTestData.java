package com.eventhub.automation.utils;

import com.eventhub.automation.config.ConfigurationManager;
import org.testng.SkipException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

/**
 * Truy vấn CSDL phục vụ xác minh và kiểm tra tiền điều kiện cho các kịch bản xác thực (UC01, UC02...).
 * Dữ liệu phát sinh trong test sẽ được {@link DatabaseCleaner#rollbackToSnapshot} hoàn tác sau mỗi test case.
 */
public final class AuthTestData {

    public record UserRecord(
            int id,
            String email,
            String fullName,
            String phone,
            String role,
            String status,
            String passwordHash) {
    }

    public record ProfileRecord(
            int id,
            String email,
            String fullName,
            String phone,
            LocalDate dateOfBirth,
            String role,
            String avatarUrl) {
    }

    private AuthTestData() {
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    /** Tìm bản ghi user khớp chính xác cột email (dùng kiểm chứng chuẩn hóa chữ thường). */
    public static UserRecord findUserByExactEmail(String email) {
        String sql = """
                SELECT id, email, full_name, phone, role, status, password
                FROM users
                WHERE email = ?
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new UserRecord(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        rs.getString("role"),
                        rs.getString("status"),
                        rs.getString("password"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không truy vấn được bảng users: " + e.getMessage(), e);
        }
    }

    /** Tìm bản ghi user theo email không phân biệt chữ hoa/thường. */
    public static UserRecord findUserByNormalizedEmail(String email) {
        String sql = """
                SELECT id, email, full_name, phone, role, status, password
                FROM users
                WHERE LOWER(email) = LOWER(?)
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new UserRecord(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        rs.getString("role"),
                        rs.getString("status"),
                        rs.getString("password"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không truy vấn được bảng users: " + e.getMessage(), e);
        }
    }

    /** Yêu cầu email tiền điều kiện phải tồn tại sẵn trong CSDL, nếu không sẽ SKIP test kèm lý do rõ ràng. */
    public static UserRecord requireUserExists(String email) {
        UserRecord user = findUserByNormalizedEmail(email);
        if (user == null) {
            throw new SkipException("Tiền điều kiện chưa thỏa: không tìm thấy tài khoản seed '" + email
                    + "' trong bảng users. Hãy nạp seeddata.sql trước khi chạy test.");
        }
        return user;
    }

    /** Yêu cầu tài khoản tiền điều kiện tồn tại với đúng vai trò và trạng thái mong đợi. */
    public static UserRecord requireUserWithRoleAndStatus(String email, String expectedRole, String expectedStatus) {
        UserRecord user = requireUserExists(email);
        if (expectedRole != null && !expectedRole.equalsIgnoreCase(user.role())) {
            throw new SkipException("Tiền điều kiện chưa thỏa: tài khoản '" + email
                    + "' có role=" + user.role() + ", cần role=" + expectedRole + ".");
        }
        if (expectedStatus != null && !expectedStatus.equalsIgnoreCase(user.status())) {
            throw new SkipException("Tiền điều kiện chưa thỏa: tài khoản '" + email
                    + "' có status=" + user.status() + ", cần status=" + expectedStatus + ".");
        }
        return user;
    }

    /** Đếm số refresh token đang hoạt động (chưa thu hồi, chưa hết hạn) của một tài khoản. */
    public static int countActiveRefreshTokens(String email) {
        String sql = """
                SELECT COUNT(*)
                FROM refresh_tokens rt
                JOIN users u ON u.id = rt.users_id
                WHERE LOWER(u.email) = LOWER(?)
                  AND rt.revoked = false
                  AND rt.expires_at > (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
                """;
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không đếm được refresh_tokens cho " + email + ": " + e.getMessage(), e);
        }
    }

    /** Thu hồi toàn bộ refresh token của một tài khoản (mô phỏng phiên đã hết hạn/bị hủy trên máy chủ). */
    public static void revokeAllRefreshTokens(String email) {
        String sql = """
                UPDATE refresh_tokens
                SET revoked = true
                WHERE users_id IN (SELECT id FROM users WHERE LOWER(email) = LOWER(?))
                  AND revoked = false
                """;
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Không thu hồi được refresh_tokens cho " + email + ": " + e.getMessage(), e);
        }
    }

    /** Đọc thông tin hồ sơ chi tiết của tài khoản từ bảng users. */
    public static ProfileRecord findProfileByEmail(String email) {
        String sql = """
                SELECT id, email, full_name, phone, date_of_birth, role, avatar_url
                FROM users
                WHERE LOWER(email) = LOWER(?)
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Date dob = rs.getDate("date_of_birth");
                return new ProfileRecord(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        dob == null ? null : dob.toLocalDate(),
                        rs.getString("role"),
                        rs.getString("avatar_url"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không truy vấn được hồ sơ user: " + e.getMessage(), e);
        }
    }

    /** Khôi phục lại hồ sơ gốc của tài khoản sau khi test cập nhật thông tin cá nhân. */
    public static void restoreProfile(ProfileRecord original) {
        if (original == null) {
            return;
        }
        String sql = """
                UPDATE users
                SET full_name = ?, email = ?, phone = ?, date_of_birth = ?, avatar_url = ?
                WHERE id = ?
                """;
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, original.fullName());
            stmt.setString(2, original.email());
            stmt.setString(3, original.phone());
            if (original.dateOfBirth() != null) {
                stmt.setDate(4, Date.valueOf(original.dateOfBirth()));
            } else {
                stmt.setNull(4, Types.DATE);
            }
            stmt.setString(5, original.avatarUrl());
            stmt.setInt(6, original.id());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Không khôi phục được hồ sơ user id=" + original.id() + ": " + e.getMessage(), e);
        }
    }

    /** Đếm tổng số tài khoản hiện có trong bảng users. */
    public static int countUsers() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Không đếm được số lượng user trong CSDL: " + e.getMessage(), e);
        }
    }

    /** Kiểm tra chuỗi mật khẩu lưu trong CSDL có đúng định dạng băm BCrypt hay không. */
    public static boolean isBcryptHash(String hash) {
        return hash != null
                && hash.length() == 60
                && (hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));
    }
}

