package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Lớp nền cho bộ test UC21 - Quản lý đơn đặt vé (Organizer).
 */
public abstract class OrganizerBookingsTestSupport extends BaseTest {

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

    protected int countBookingsForOrganizer(String organizerEmail) {
        String sql = """
                SELECT COUNT(*)
                FROM bookings b
                JOIN events e ON e.id = b.events_id
                JOIN users u ON u.id = e.organizer_id
                WHERE LOWER(u.email) = LOWER(?)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, organizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm booking của Organizer: " + e.getMessage(), e);
        }
    }

    /** Tìm 1 booking thuộc sự kiện của Organizer KHÁC để kiểm thử từ chối truy cập (Ngoại lệ 3.1). */
    protected int findBookingIdOfAnotherOrganizer(String currentOrganizerEmail) {
        String sql = """
                SELECT b.id
                FROM bookings b
                JOIN events e ON e.id = b.events_id
                JOIN users u ON u.id = e.organizer_id
                WHERE LOWER(u.email) <> LOWER(?)
                ORDER BY b.id DESC
                LIMIT 1
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentOrganizerEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new IllegalStateException("Không tìm thấy booking nào thuộc Organizer khác");
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn booking của Organizer khác: " + e.getMessage(), e);
        }
    }

    /** Gọi API GET /api/organizer/bookings/{bookingId} bằng cookie phiên hiện tại của trình duyệt và trả HTTP status. */
    protected int fetchOrganizerBookingDetailStatus(int bookingId) {
        Object status = ((JavascriptExecutor) getDriver()).executeAsyncScript(
                "var done = arguments[arguments.length - 1];" +
                "fetch('/api/organizer/bookings/' + arguments[0], { credentials: 'include' })" +
                ".then(function(res) { done(res.status); })" +
                ".catch(function() { done(-1); });",
                bookingId);
        return ((Number) status).intValue();
    }
}

