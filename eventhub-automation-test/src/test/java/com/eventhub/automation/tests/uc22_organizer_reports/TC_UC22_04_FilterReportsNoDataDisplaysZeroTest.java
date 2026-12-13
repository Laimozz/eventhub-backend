package com.eventhub.automation.tests.uc22_organizer_reports;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerReportsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC22_04_FilterReportsNoDataDisplaysZeroTest extends BaseTest {

    @Test(description = "TC_UC22_04: Không có dữ liệu trong khoảng thời gian đã chọn, hệ thống hiển thị các số liệu báo cáo bằng 0")
    public void testFilterReportsNoDataDisplaysZero() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Organizer thất bại");

        OrganizerReportsPage page = new OrganizerReportsPage(getDriver()).open();

        // Chọn khoảng thời gian tùy chọn trong quá khứ không có giao dịch (2020-01-01 đến 2020-01-02)
        page.setCustomDateRange("2020-01-01", "2020-01-02");
        Assert.assertEquals(page.getActiveTimeRangeLabel(), "Tùy chọn ngày",
                "Chế độ lọc phải chuyển sang 'Tùy chọn ngày'");

        String revenueText = page.getTotalRevenueText();
        String ordersText = page.getTotalOrdersText();
        String ticketsText = page.getTicketsSoldText();
        String checkinText = page.getCheckinText();

        Assert.assertTrue(revenueText.startsWith("0"),
                "Tổng doanh thu phải bằng 0 khi không có dữ liệu, thực tế: " + revenueText);
        Assert.assertTrue(ordersText.startsWith("0"),
                "Đơn hàng thành công phải bằng 0 khi không có dữ liệu, thực tế: " + ordersText);
        Assert.assertTrue(ticketsText.startsWith("0"),
                "Vé đã bán phải bằng 0 khi không có dữ liệu, thực tế: " + ticketsText);
        Assert.assertTrue(checkinText.startsWith("0"),
                "Lượt check-in phải bằng 0 khi không có dữ liệu, thực tế: " + checkinText);
    }
}

