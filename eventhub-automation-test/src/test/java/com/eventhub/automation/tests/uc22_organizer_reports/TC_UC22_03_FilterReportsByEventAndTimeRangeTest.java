package com.eventhub.automation.tests.uc22_organizer_reports;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerReportsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC22_03_FilterReportsByEventAndTimeRangeTest extends BaseTest {

    @Test(description = "TC_UC22_03: Ban tổ chức lọc báo cáo theo sự kiện và khoảng thời gian khác, hệ thống hiển thị số liệu theo điều kiện đã chọn")
    public void testFilterReportsByEventAndTimeRange() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Organizer thất bại");

        OrganizerReportsPage page = new OrganizerReportsPage(getDriver()).open();

        // Chọn khoảng thời gian "Tất cả" và kiểm tra nút active
        page.clickTimeRange("Tất cả");
        Assert.assertEquals(page.getActiveTimeRangeLabel(), "Tất cả",
                "Nút lọc thời gian phải chuyển sang 'Tất cả'");
        Assert.assertEquals(page.getKpiCardCount(), 4,
                "Sau khi đổi khoảng thời gian, 4 thẻ KPI vẫn hiển thị đầy đủ");

        // Chọn sự kiện cụ thể đầu tiên trong dropdown lọc
        String selectedEvent = page.selectFirstEventOption();
        Assert.assertFalse(selectedEvent.isBlank(), "Phải chọn được sự kiện cụ thể trong dropdown");
        Assert.assertEquals(page.getKpiCardCount(), 4,
                "Sau khi lọc theo sự kiện '" + selectedEvent + "', báo cáo phải cập nhật 4 thẻ KPI");
        Assert.assertFalse(page.getTotalRevenueText().isBlank(), "Tổng doanh thu của sự kiện được chọn phải hiển thị");
        Assert.assertFalse(page.getTotalOrdersText().isBlank(), "Số đơn hàng thành công của sự kiện được chọn phải hiển thị");
    }
}

