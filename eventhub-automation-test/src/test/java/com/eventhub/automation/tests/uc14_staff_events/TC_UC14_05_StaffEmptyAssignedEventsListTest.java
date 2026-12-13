package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.StaffDashboardPage;
import com.eventhub.automation.utils.StaffTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC14_05_StaffEmptyAssignedEventsListTest extends BaseTest {

    @Test(description = "TC_UC14_05: Hiển thị danh sách trống khi Staff chưa được phân công sự kiện nào")
    public void testStaffEmptyAssignedEventsList() {
        // Tạo tài khoản Staff tạm chưa được phân công sự kiện nào (DatabaseCleaner tự dọn sau test)
        String emptyStaffEmail = StaffTestData.createUnassignedStaffAccount();

        new LoginPage(getDriver()).open().login(emptyStaffEmail, "EventHub@123");
        StaffDashboardPage staffPage = new StaffDashboardPage(getDriver()).open();

        Assert.assertEquals(staffPage.getAssignedEventsCount(), 0,
                "Staff chưa được phân công không được hiển thị thẻ sự kiện nào");
        Assert.assertTrue(staffPage.isEmptyNoEventsDisplayed(),
                "Phải hiển thị tiêu đề trạng thái trống 'Chưa có sự kiện nào'");
        Assert.assertTrue(staffPage.getEmptyStateDescription().contains("chưa được phân công"),
                "Phải hiển thị thông báo giải thích Staff chưa được phân công sự kiện nào");
    }
}

