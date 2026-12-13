package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.StaffEventTicketsPage;
import com.eventhub.automation.utils.StaffTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC14_06_StaffUnauthorizedEventAccessTest extends BaseTest {

    @Test(description = "TC_UC14_06: Từ chối truy cập khi Staff mở sự kiện không được phân công")
    public void testStaffUnauthorizedEventAccess() {
        String staffEmail = ConfigurationManager.getStaffEmail();
        int unassignedEventId = StaffTestData.findUnassignedEventId(staffEmail);

        new LoginPage(getDriver()).open().login(staffEmail, ConfigurationManager.getStaffPassword());

        // Cố truy cập trực tiếp URL sự kiện không thuộc phạm vi phân công của Staff
        StaffEventTicketsPage detailPage = new StaffEventTicketsPage(getDriver()).openByEventId(unassignedEventId);
        String alertText = detailPage.waitForErrorAlert();

        Assert.assertFalse(detailPage.isEventHeroDisplayed(),
                "Không được hiển thị thông tin chi tiết của sự kiện không được phân công");
        Assert.assertFalse(alertText.isEmpty(),
                "Phải hiển thị thông báo lỗi từ chối truy cập, thực tế: " + alertText);
    }
}

