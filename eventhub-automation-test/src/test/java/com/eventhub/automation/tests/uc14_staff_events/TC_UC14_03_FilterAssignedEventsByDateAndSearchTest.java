package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.StaffDashboardPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC14_03_FilterAssignedEventsByDateAndSearchTest extends BaseTest {

    @Test(description = "TC_UC14_03: Lọc sự kiện phân công theo ngày, tìm kiếm không khớp và đặt lại bộ lọc")
    public void testFilterAssignedEventsByDateAndSearch() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getStaffEmail(),
                ConfigurationManager.getStaffPassword());

        StaffDashboardPage staffPage = new StaffDashboardPage(getDriver()).open();
        int totalAssigned = staffPage.getAssignedEventsCount();
        Assert.assertTrue(totalAssigned > 0, "Staff phải có ít nhất 1 sự kiện được phân công");

        // 1. Lọc theo ngày cụ thể không có sự kiện (ví dụ 2020-01-01)
        staffPage.setCustomDate("2020-01-01");
        Assert.assertEquals(staffPage.getAssignedEventsCount(), 0,
                "Ngày không có sự kiện phải trả về 0 sự kiện");
        Assert.assertTrue(staffPage.isEmptyNoMatchDisplayed(),
                "Phải hiển thị thông báo 'Không tìm thấy sự kiện phù hợp'");
        Assert.assertTrue(staffPage.isResetFilterButtonDisplayed(),
                "Phải hiển thị nút đặt lại bộ lọc");

        // 2. Đặt lại bộ lọc -> khôi phục toàn bộ sự kiện
        staffPage.clickResetFilters();
        Assert.assertEquals(staffPage.getAssignedEventsCount(), totalAssigned,
                "Sau khi đặt lại bộ lọc phải hiển thị đầy đủ sự kiện ban đầu");

        // 3. Nhập từ khóa tìm kiếm không tồn tại -> hiển thị không khớp và xóa tìm kiếm
        staffPage.enterSearch("SuKienKhongTonTai_UC14_XYZ");
        Assert.assertEquals(staffPage.getAssignedEventsCount(), 0);
        Assert.assertTrue(staffPage.isEmptyNoMatchDisplayed());

        staffPage.clearSearch();
        Assert.assertEquals(staffPage.getAssignedEventsCount(), totalAssigned,
                "Sau khi xóa từ khóa tìm kiếm phải khôi phục toàn bộ danh sách sự kiện");
    }
}

