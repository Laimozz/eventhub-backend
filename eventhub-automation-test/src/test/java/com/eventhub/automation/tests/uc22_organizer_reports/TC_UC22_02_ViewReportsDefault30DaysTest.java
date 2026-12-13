package com.eventhub.automation.tests.uc22_organizer_reports;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerReportsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC22_02_ViewReportsDefault30DaysTest extends BaseTest {

    @Test(description = "TC_UC22_02: Ban tổ chức mở Báo cáo thống kê, hiển thị 4 thẻ KPI kèm bộ lọc sự kiện và khoảng thời gian mặc định 30 ngày")
    public void testViewReportsDefault30Days() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Organizer thất bại");

        OrganizerReportsPage page = new OrganizerReportsPage(getDriver()).open();
        Assert.assertTrue(page.isLoaded(), "Trang Báo cáo & Thống kê phải tải thành công");
        Assert.assertEquals(page.getKpiCardCount(), 4,
                "Trang báo cáo phải hiển thị đủ 4 thẻ KPI (Doanh thu, Vé bán, Đơn hàng, Check-in)");
        Assert.assertEquals(page.getActiveTimeRangeLabel(), "30 ngày",
                "Khoảng thời gian lọc mặc định khi mở báo cáo phải là '30 ngày'");
        Assert.assertTrue(page.getEventFilterOptionCount() > 1,
                "Dropdown lọc theo sự kiện phải nạp danh sách sự kiện của Ban tổ chức");
        Assert.assertFalse(page.getTotalRevenueText().isBlank(), "Thẻ Tổng doanh thu phải có dữ liệu");
        Assert.assertFalse(page.getTicketsSoldText().isBlank(), "Thẻ Vé đã bán / Mở bán phải có dữ liệu");
    }
}

