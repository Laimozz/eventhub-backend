package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CreateEventPage;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Lớp nền cho bộ test UC17 - Tạo sự kiện (Organizer).
 */
public abstract class CreateEventTestSupport extends BaseTest {

    protected static final DateTimeFormatter ISO_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    protected CreateEventPage loginAsOrganizerAndOpenCreateEvent() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Organizer thất bại");
        return new CreateEventPage(getDriver()).open();
    }

    protected String futureDateTime(int daysAhead, int hour) {
        return LocalDateTime.now().plusDays(daysAhead).withHour(hour).withMinute(0).format(ISO_LOCAL);
    }

    protected String pastDateTime(int daysAgo, int hour) {
        return LocalDateTime.now().minusDays(daysAgo).withHour(hour).withMinute(0).format(ISO_LOCAL);
    }

    /** Điền đủ Bước 1 hợp lệ (kèm ảnh bìa và thumbnail) và chuyển sang Bước 2. */
    protected void completeStep1ToCategoryStep(CreateEventPage page, String eventName, String capacity) {
        page.enterBasicInfo(
                eventName,
                "Sự kiện kiểm thử tự động UC17 với đầy đủ thông tin hợp lệ.",
                "Hồ Chí Minh",
                capacity,
                "123 Nguyễn Huệ, Quận 1",
                futureDateTime(20, 18),
                futureDateTime(20, 22));
        page.uploadRequiredEventImages();
        page.clickNextStep();
        page.waitForCategoryStep();
    }

    protected String queryEventStatus(int eventId) {
        try (Connection conn = DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
             PreparedStatement ps = conn.prepareStatement("SELECT status FROM events WHERE id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi truy vấn trạng thái sự kiện #" + eventId, e);
        }
    }

    protected int countTicketTypesOfEvent(int eventId) {
        try (Connection conn = DriverManager.getConnection(
                ConfigurationManager.getDbUrl(),
                ConfigurationManager.getDbUsername(),
                ConfigurationManager.getDbPassword());
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM ticket_types WHERE events_id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi đếm loại vé của sự kiện #" + eventId, e);
        }
    }
}

