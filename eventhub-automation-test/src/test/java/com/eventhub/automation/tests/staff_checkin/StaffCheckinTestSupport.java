package com.eventhub.automation.tests.staff_checkin;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.SkipException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * Các hàm dùng chung cho bộ test Soát vé (Check-in) của Nhân viên.
 */
public abstract class StaffCheckinTestSupport extends BaseTest {

    protected record AssignedTicket(int eventId, int ticketId, String ticketCode) {}

    protected record CheckInApiResult(int httpStatus, String body) {}

    protected Connection openDb() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
    }

    protected void loginAsStaff() {
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(ConfigurationManager.getStaffEmail(), ConfigurationManager.getStaffPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập tài khoản Nhân viên thất bại");
    }

    /** Tìm 1 vé ở trạng thái VALID thuộc sự kiện đang được phân công cho nhân viên. */
    protected AssignedTicket findAssignedValidTicket(String staffEmail) {
        String sql = """
                SELECT e.id AS event_id, t.id AS ticket_id, t.ticket_code
                FROM event_staff es
                JOIN users u ON u.id = es.users_id
                JOIN events e ON e.id = es.events_id
                JOIN bookings b ON b.events_id = e.id AND b.status = 'PAID'
                JOIN booking_items bi ON bi.bookings_id = b.id
                JOIN tickets t ON t.booking_items_id = bi.id
                WHERE u.email = ?
                  AND es.status = 'ACTIVE'
                  AND t.status = 'VALID'
                ORDER BY t.id ASC
                LIMIT 1
                """;
        try (Connection conn = openDb(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AssignedTicket(
                            rs.getInt("event_id"),
                            rs.getInt("ticket_id"),
                            rs.getString("ticket_code"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn vé VALID của nhân viên: " + e.getMessage(), e);
        }
        throw new SkipException("Không tìm thấy vé VALID thuộc sự kiện được phân công cho " + staffEmail);
    }

    /** Tìm 1 sự kiện mà nhân viên hiện tại chưa được phân công. */
    protected int findUnassignedEventId(String staffEmail) {
        String sql = """
                SELECT e.id
                FROM events e
                WHERE NOT EXISTS (
                    SELECT 1 FROM event_staff es
                    JOIN users u ON u.id = es.users_id
                    WHERE es.events_id = e.id AND u.email = ? AND es.status = 'ACTIVE'
                )
                ORDER BY e.id ASC
                LIMIT 1
                """;
        try (Connection conn = openDb(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn sự kiện chưa phân công: " + e.getMessage(), e);
        }
        throw new SkipException("Không tìm thấy sự kiện nào ngoài danh sách phân công của " + staffEmail);
    }

    /** Tìm 1 mã vé hợp lệ thuộc sự kiện khác để kiểm tra tình huống quét nhầm sự kiện. */
    protected String findTicketCodeOfAnotherEvent(int excludeEventId) {
        String sql = """
                SELECT t.ticket_code
                FROM tickets t
                JOIN booking_items bi ON bi.id = t.booking_items_id
                JOIN bookings b ON b.id = bi.bookings_id
                WHERE b.events_id <> ?
                ORDER BY t.id ASC
                LIMIT 1
                """;
        try (Connection conn = openDb(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, excludeEventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn mã vé sự kiện khác: " + e.getMessage(), e);
        }
        return null;
    }

    protected String getTicketStatus(int ticketId) {
        try (Connection conn = openDb();
             PreparedStatement ps = conn.prepareStatement("SELECT status FROM tickets WHERE id = ?")) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn trạng thái vé #" + ticketId, e);
        }
    }

    protected void setTicketStatus(int ticketId, String status) {
        try (Connection conn = openDb();
             PreparedStatement ps = conn.prepareStatement("UPDATE tickets SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, ticketId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi cập nhật trạng thái vé #" + ticketId, e);
        }
    }

    /**
     * Gọi nghiệp vụ soát vé (check-in) bằng đúng phiên đăng nhập Nhân viên trên trình duyệt.
     */
    @SuppressWarnings("unchecked")
    protected CheckInApiResult performCheckIn(int eventId, String ticketCode) {
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        Object raw = js.executeAsyncScript("""
                const eventId = arguments[0];
                const ticketCode = arguments[1];
                const done = arguments[arguments.length - 1];
                fetch('/api/staff/events/' + eventId + '/check-in', {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-CSRF-Protection': '1'
                    },
                    body: JSON.stringify({ ticketCode: ticketCode })
                })
                .then(async res => {
                    const text = await res.text();
                    done({ status: res.status, body: text });
                })
                .catch(err => done({ status: -1, body: String(err) }));
                """, eventId, ticketCode);

        Map<String, Object> result = (Map<String, Object>) raw;
        int status = ((Number) result.get("status")).intValue();
        String body = String.valueOf(result.get("body"));
        return new CheckInApiResult(status, body);
    }
}

