package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.StaffDashboardPage;
import com.eventhub.automation.pages.StaffEventTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC14_04_ViewAssignedEventDetailAndCheckinStatsTest extends BaseTest {

    @Test(description = "TC_UC14_04: Chọn một sự kiện được phân công để xem chi tiết sự kiện và thống kê soát vé")
    public void testViewAssignedEventDetailAndCheckinStats() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getStaffEmail(),
                ConfigurationManager.getStaffPassword());

        StaffDashboardPage staffPage = new StaffDashboardPage(getDriver()).open();
        Assert.assertTrue(staffPage.getAssignedEventsCount() > 0, "Staff phải có ít nhất 1 sự kiện phân công");

        // Chọn sự kiện đầu tiên
        staffPage.clickFirstAssignedEvent();

        StaffEventTicketsPage detailPage = new StaffEventTicketsPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/staff/events/"),
                "Phải điều hướng sang trang chi tiết sự kiện Staff (/staff/events/{id})");
        Assert.assertFalse(detailPage.getEventTitle().isEmpty(), "Tiêu đề tên sự kiện phải hiển thị");

        String heroText = detailPage.getEventHeroText();
        Assert.assertTrue(heroText.contains("Phân công:") && heroText.contains("ACTIVE"),
                "Thẻ chi tiết sự kiện phải hiển thị trạng thái phân công ACTIVE");
        Assert.assertTrue(detailPage.isAllFourKpiCardsDisplayed(),
                "Phải hiển thị đủ 4 thẻ thống kê soát vé: Tổng vé phát hành, Đã check-in thành công, Chưa check-in, Tỷ lệ vào cổng");

        // Quay lại danh sách sự kiện phân công
        detailPage.clickBackToList();
        staffPage.waitUntilLoaded();
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/staff"),
                "Nhấn 'Quay lại danh sách' phải trở về /staff");
    }
}

