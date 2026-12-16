package com.eventhub.automation.tests.admin_refunds;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp nền cho bộ test UC26 - Hoàn tiền sự kiện đã hủy (Admin).
 */
public abstract class RefundTestSupport extends BaseTest {

    private final List<EventBackup> modifiedEvents = new ArrayList<>();

    @AfterMethod(alwaysRun = true)
    public void restoreModifiedEvents() {
        if (modifiedEvents.isEmpty()) {
            return;
        }
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE events SET status = ?, cancel_reason = ? WHERE id = ?")) {
            for (EventBackup backup : modifiedEvents) {
                ps.setString(1, backup.status());
                ps.setString(2, backup.cancelReason());
                ps.setInt(3, backup.eventId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi khôi phục trạng thái sự kiện sau test UC26: " + e.getMessage(), e);
        } finally {
            modifiedEvents.clear();
        }
    }

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    protected void loginAsAdmin() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getAdminEmail(),
                ConfigurationManager.getAdminPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Admin thất bại");
    }

    /**
     * Chuẩn bị 1 sự kiện đã hủy (CANCELED) có ít nhất 1 giao dịch thanh toán SUCCESS ở trạng thái chờ hoàn tiền (WAITING)
     * (DatabaseCleaner tự động rollback sau mỗi test).
     */
    protected RefundableTarget prepareCanceledEventWithRefundablePayment() {
        String existingSql = """
                SELECT e.id AS event_id, p.id AS payment_id, b.users_id AS customer_id
                FROM events e
                JOIN bookings b ON b.events_id = e.id
                JOIN payments p ON p.bookings_id = b.id
                JOIN refunds r ON r.payments_id = p.id
                WHERE UPPER(p.status) = 'SUCCESS'
                  AND UPPER(r.status) = 'WAITING'
                ORDER BY e.id ASC, p.id ASC
                LIMIT 1
                """;
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(existingSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int eventId = rs.getInt("event_id");
                    int paymentId = rs.getInt("payment_id");
                    int customerId = rs.getInt("customer_id");
                    markEventCanceled(conn, eventId);
                    return new RefundableTarget(eventId, paymentId, customerId);
                }
            }

            // Nếu seed chưa có bản ghi payments/refunds, dựng dữ liệu tiền điều kiện từ 1 đơn PAID có sẵn
            String pickBookingSql = """
                    SELECT b.id AS booking_id, b.events_id AS event_id, b.users_id AS customer_id, b.total_amount
                    FROM bookings b
                    WHERE UPPER(b.status) = 'PAID'
                      AND b.total_amount > 0
                    ORDER BY b.id ASC
                    LIMIT 1
                    """;
            try (PreparedStatement ps = conn.prepareStatement(pickBookingSql);
                 ResultSet rs = ps.executeQuery()) {
                Assert.assertTrue(rs.next(), "Không tìm thấy đơn PAID nào trong CSDL để tạo tiền điều kiện hoàn tiền");
                int bookingId = rs.getInt("booking_id");
                int eventId = rs.getInt("event_id");
                int customerId = rs.getInt("customer_id");
                java.math.BigDecimal amount = rs.getBigDecimal("total_amount");
                java.math.BigDecimal platformFee = amount.multiply(new java.math.BigDecimal("0.05"))
                        .setScale(2, java.math.RoundingMode.HALF_UP);
                java.math.BigDecimal organizerAmount = amount.subtract(platformFee);
                String txSuffix = String.valueOf(System.nanoTime());

                markEventCanceled(conn, eventId);

                int paymentId;
                String insertPaymentSql = """
                        INSERT INTO payments (bookings_id, amount, payment_method, status, transaction_id, response_code, created_at, paid_at)
                        VALUES (?, ?, 'VNPAY', 'SUCCESS', ?, '00', (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'), (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'))
                        RETURNING id
                        """;
                try (PreparedStatement insPay = conn.prepareStatement(insertPaymentSql)) {
                    insPay.setInt(1, bookingId);
                    insPay.setBigDecimal(2, amount);
                    insPay.setString(3, "UC26_PAY_" + txSuffix);
                    try (ResultSet prs = insPay.executeQuery()) {
                        Assert.assertTrue(prs.next(), "Không thể tạo bản ghi payments cho tiền điều kiện UC26");
                        paymentId = prs.getInt(1);
                    }
                }

                String insertFinanceSql = """
                        INSERT INTO payment_finances (payments_id, gross_amount, platform_fee, organizer_amount, credited, settled, reversed)
                        VALUES (?, ?, ?, ?, false, false, false)
                        """;
                try (PreparedStatement insFin = conn.prepareStatement(insertFinanceSql)) {
                    insFin.setInt(1, paymentId);
                    insFin.setBigDecimal(2, amount);
                    insFin.setBigDecimal(3, platformFee);
                    insFin.setBigDecimal(4, organizerAmount);
                    insFin.executeUpdate();
                }

                String insertRefundSql = """
                        INSERT INTO refunds (payments_id, amount, status, refund_transaction_id)
                        VALUES (?, ?, 'WAITING', ?)
                        """;
                try (PreparedStatement insRef = conn.prepareStatement(insertRefundSql)) {
                    insRef.setInt(1, paymentId);
                    insRef.setBigDecimal(2, amount);
                    insRef.setString(3, "UC26_RF_" + txSuffix);
                    insRef.executeUpdate();
                }

                return new RefundableTarget(eventId, paymentId, customerId);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi chuẩn bị sự kiện đã hủy cần hoàn tiền: " + e.getMessage(), e);
        }
    }

    private void markEventCanceled(Connection conn, int eventId) throws SQLException {
        try (PreparedStatement sel = conn.prepareStatement("SELECT status, cancel_reason FROM events WHERE id = ?")) {
            sel.setInt(1, eventId);
            try (ResultSet rs = sel.executeQuery()) {
                if (rs.next()) {
                    modifiedEvents.add(new EventBackup(eventId, rs.getString("status"), rs.getString("cancel_reason")));
                }
            }
        }
        try (PreparedStatement upd = conn.prepareStatement(
                "UPDATE events SET status = 'CANCELED', cancel_reason = 'Hủy sự kiện kiểm thử hoàn tiền UC26' WHERE id = ?")) {
            upd.setInt(1, eventId);
            upd.executeUpdate();
        }
    }

    /** Tìm 1 sự kiện đã hủy (CANCELED) không có giao dịch nào cần hoàn tiền (Ngoại lệ 4.1). */
    protected int findCanceledEventWithoutRefundablePayments() {
        String sql = """
                SELECT e.id
                FROM events e
                WHERE e.status = 'CANCELED'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM bookings b
                      JOIN payments p ON p.bookings_id = b.id
                      WHERE b.events_id = e.id AND UPPER(p.status) = 'SUCCESS'
                  )
                ORDER BY e.id ASC
                LIMIT 1
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Assert.assertTrue(rs.next(), "Không tìm thấy sự kiện CANCELED nào không có giao dịch cần hoàn tiền");
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi tìm sự kiện CANCELED rỗng giao dịch: " + e.getMessage(), e);
        }
    }

    protected String getRefundStatusByPaymentId(int paymentId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT status FROM refunds WHERE payments_id = ? ORDER BY id DESC LIMIT 1")) {
            ps.setInt(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đọc trạng thái hoàn tiền: " + e.getMessage(), e);
        }
    }

    protected int countNotificationsForUser(int userId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM notifications WHERE users_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm thông báo cho khách hàng: " + e.getMessage(), e);
        }
    }

    /** Gọi trực tiếp API POST /api/admin/refunds/{paymentId}/complete kèm CSRF token từ phiên Admin và trả HTTP status. */
    protected int postCompleteRefundStatus(int paymentId) {
        Object status = ((JavascriptExecutor) getDriver()).executeAsyncScript(
                "var done = arguments[arguments.length - 1];" +
                "var match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);" +
                "var headers = { 'X-Requested-With': 'XMLHttpRequest' };" +
                "if (match) { headers['X-XSRF-TOKEN'] = decodeURIComponent(match[1]); }" +
                "fetch('/api/admin/refunds/' + arguments[0] + '/complete', { method: 'POST', credentials: 'include', headers: headers })" +
                ".then(function(res) { done(res.status); })" +
                ".catch(function() { done(-1); });",
                paymentId);
        return ((Number) status).intValue();
    }

    protected record RefundableTarget(int eventId, int paymentId, int customerId) {
    }

    private record EventBackup(int eventId, String status, String cancelReason) {
    }
}

