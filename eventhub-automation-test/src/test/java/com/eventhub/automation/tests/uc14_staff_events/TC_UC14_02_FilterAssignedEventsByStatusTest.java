package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.StaffDashboardPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC14_02_FilterAssignedEventsByStatusTest extends BaseTest {

    @Test(description = "TC_UC14_02: Lọc danh sách sự kiện phân công theo các trạng thái (Tất cả / Đang diễn ra / Sắp tới / Đã kết thúc)")
    public void testFilterAssignedEventsByStatus() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getStaffEmail(),
                ConfigurationManager.getStaffPassword());

        StaffDashboardPage staffPage = new StaffDashboardPage(getDriver()).open();
        int totalAssigned = staffPage.getAssignedEventsCount();
        Assert.assertTrue(totalAssigned > 0, "Staff phải có ít nhất 1 sự kiện được phân công");
        Assert.assertTrue(staffPage.isStatusTabActive("Tất cả"), "Mặc định phải chọn tab 'Tất cả'");

        // 1. Lọc "Đang diễn ra"
        staffPage.filterStatusOngoing();
        Assert.assertTrue(staffPage.isStatusTabActive("Đang diễn ra"), "Tab 'Đang diễn ra' phải được kích hoạt");
        Assert.assertTrue(staffPage.getAssignedEventsCount() <= totalAssigned,
                "Số sự kiện sau khi lọc không được lớn hơn tổng số sự kiện ban đầu");

        // 2. Lọc "Sắp tới"
        staffPage.filterStatusUpcoming();
        Assert.assertTrue(staffPage.isStatusTabActive("Sắp tới"), "Tab 'Sắp tới' phải được kích hoạt");
        Assert.assertTrue(staffPage.getAssignedEventsCount() <= totalAssigned);

        // 3. Lọc "Đã kết thúc"
        staffPage.filterStatusCompleted();
        Assert.assertTrue(staffPage.isStatusTabActive("Đã kết thúc"), "Tab 'Đã kết thúc' phải được kích hoạt");
        Assert.assertTrue(staffPage.getAssignedEventsCount() <= totalAssigned);

        // 4. Quay lại "Tất cả"
        staffPage.filterStatusAll();
        Assert.assertTrue(staffPage.isStatusTabActive("Tất cả"), "Phải quay lại tab 'Tất cả'");
        Assert.assertEquals(staffPage.getAssignedEventsCount(), totalAssigned,
                "Khi chọn lại 'Tất cả' phải hiển thị đủ toàn bộ sự kiện phân công");
    }
}

