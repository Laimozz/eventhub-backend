package com.eventhub.automation.tests.organizer_wallet;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lớp nền cho bộ test UC23 - Quản lý ví và yêu cầu rút tiền (Organizer).
 */
public abstract class WithdrawalTestSupport extends BaseTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    protected void loginAsOrganizer() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Organizer thất bại");
    }

    protected WalletSnapshot getWalletSnapshot(String organizerEmail) {
        String sql = """
                SELECT COALESCE(w.available_balance, 0),
                       COALESCE(w.pending_balance, 0),
                       COALESCE(w.withdrawal_pending_balance, 0),
                       COALESCE(w.total_withdrawn, 0)
                FROM users u
                LEFT JOIN organizer_wallets w ON w.organizer_id = u.id
                WHERE LOWER(u.email) = LOWER(?)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new WalletSnapshot(
                            rs.getBigDecimal(1),
                            rs.getBigDecimal(2),
                            rs.getBigDecimal(3),
                            rs.getBigDecimal(4));
                }
            }
            throw new IllegalStateException("Không tìm thấy ví cho Organizer: " + organizerEmail);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn ví Organizer: " + e.getMessage(), e);
        }
    }

    protected int countWithdrawalRequests(String organizerEmail) {
        String sql = """
                SELECT COUNT(*)
                FROM withdrawal_requests wr
                JOIN organizer_wallets w ON w.id = wr.organizer_wallets_id
                JOIN users u ON u.id = w.organizer_id
                WHERE LOWER(u.email) = LOWER(?)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm yêu cầu rút tiền: " + e.getMessage(), e);
        }
    }

    protected int countWithdrawalRequestsByStatus(String organizerEmail, String status) {
        String sql = """
                SELECT COUNT(*)
                FROM withdrawal_requests wr
                JOIN organizer_wallets w ON w.id = wr.organizer_wallets_id
                JOIN users u ON u.id = w.organizer_id
                WHERE LOWER(u.email) = LOWER(?) AND UPPER(wr.status) = UPPER(?)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm yêu cầu rút tiền theo trạng thái: " + e.getMessage(), e);
        }
    }

    protected String getLatestWithdrawalStatus(String organizerEmail) {
        String sql = """
                SELECT wr.status
                FROM withdrawal_requests wr
                JOIN organizer_wallets w ON w.id = wr.organizer_wallets_id
                JOIN users u ON u.id = w.organizer_id
                WHERE LOWER(u.email) = LOWER(?)
                ORDER BY wr.id DESC
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn trạng thái yêu cầu rút tiền mới nhất: " + e.getMessage(), e);
        }
    }

    /** Tạo tài khoản Organizer mới chưa có doanh thu (số dư = 0, lịch sử rút tiền trống) bằng password hash seed. */
    protected String createEmptyOrganizerAccount() {
        String email = "auto_empty_wallet_" + System.currentTimeMillis() + "_" + SEQ.getAndIncrement() + "@eventhub.test";
        String sql = """
                INSERT INTO users (email, password, full_name, phone, role, status, created_at, updated_at)
                SELECT ?, password, 'Organizer Chưa Có Doanh Thu', '0909888777', 'ORGANIZER', 'ACTIVE',
                       (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'), (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
                FROM users
                WHERE LOWER(email) = LOWER(?)
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, ConfigurationManager.getOrganizerEmail());
            int inserted = ps.executeUpdate();
            Assert.assertEquals(inserted, 1, "Không thể tạo tài khoản Organizer mới cho test danh sách trống");
            return email;
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi tạo tài khoản Organizer chưa có doanh thu: " + e.getMessage(), e);
        }
    }

    protected record WalletSnapshot(
            BigDecimal availableBalance,
            BigDecimal pendingBalance,
            BigDecimal withdrawalPendingBalance,
            BigDecimal totalWithdrawn) {
    }
}

