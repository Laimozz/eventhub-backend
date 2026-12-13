package com.eventhub.automation.tests.uc22_organizer_reports;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerDashboardPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC22_01_ViewOrganizerDashboardOverviewTest extends BaseTest {

    @Test(description = "TC_UC22_01: Ban tổ chức mở Tổng quan (Dashboard), hiển thị thống kê theo tháng, hiệu suất sự kiện và cảnh báo check-in")
    public void testViewOrganizerDashboardOverview() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Organizer thất bại");

        OrganizerDashboardPage dashboard = new OrganizerDashboardPage(getDriver()).open();
        Assert.assertTrue(dashboard.isLoaded(), "Trang Tổng quan của Ban tổ chức phải tải thành công");
        Assert.assertTrue(dashboard.isMonthlyStatsDisplayed(),
                "Dashboard phải hiển thị biểu đồ doanh thu và lượng vé bán theo tháng");
        Assert.assertTrue(dashboard.isEventPerformanceDisplayed(),
                "Dashboard phải hiển thị khối hiệu suất bán vé theo sự kiện");
        Assert.assertTrue(dashboard.isCheckinAlertDisplayed(),
                "Dashboard phải hiển thị khối cảnh báo / tiến độ soát vé check-in");
        Assert.assertEquals(dashboard.getTimeFilterCount(), 3,
                "Dashboard phải có đủ 3 nút lọc thời gian (6 tháng gần nhất, Năm nay, Toàn thời gian)");
    }
}

