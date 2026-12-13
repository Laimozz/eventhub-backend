package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.StaffDashboardPage;
import com.eventhub.automation.utils.StaffTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC14_01_ViewAssignedEventsListTest extends BaseTest {

    @Test(description = "TC_UC14_01: Staff xem danh sách sự kiện được phân công và kiểm tra đầy đủ thông tin trên thẻ sự kiện")
    public void testViewAssignedEventsList() {
        String staffEmail = ConfigurationManager.getStaffEmail();
        int expectedAssigned = StaffTestData.countAssignedActiveEvents(staffEmail);
        Assert.assertTrue(expectedAssigned > 0,
                "Tài khoản Staff kiểm thử phải được phân công ít nhất 1 sự kiện ACTIVE trong CSDL");

        new LoginPage(getDriver()).open().login(staffEmail, ConfigurationManager.getStaffPassword());
        StaffDashboardPage staffPage = new StaffDashboardPage(getDriver()).open();

        Assert.assertTrue(staffPage.isLoaded(), "Trang cổng làm việc Staff phải tải thành công");
        Assert.assertEquals(staffPage.getAssignedEventsCount(), expectedAssigned,
                "Số thẻ sự kiện hiển thị phải khớp số sự kiện ACTIVE được phân công trong CSDL");

        String firstCard = staffPage.getFirstEventCardText();
        Assert.assertTrue(firstCard.contains("Đang phân công"), "Thẻ sự kiện phải hiển thị trạng thái phân công");
        Assert.assertTrue(firstCard.contains("Tiến độ soát vé"), "Thẻ sự kiện phải hiển thị tiến độ soát vé");
        Assert.assertTrue(firstCard.contains("Đã check-in:") && firstCard.contains("Tổng vé bán:"),
                "Thẻ sự kiện phải hiển thị số vé đã check-in trên tổng vé bán");
        Assert.assertTrue(firstCard.contains("Chi tiết & Soát vé"), "Thẻ sự kiện phải có nút 'Chi tiết & Soát vé'");
    }
}

