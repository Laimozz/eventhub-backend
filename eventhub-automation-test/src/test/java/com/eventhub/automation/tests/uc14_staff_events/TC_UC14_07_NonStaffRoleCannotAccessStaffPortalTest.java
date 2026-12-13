package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC_UC14_07_NonStaffRoleCannotAccessStaffPortalTest extends BaseTest {

    @Test(description = "TC_UC14_07: Tài khoản không phải vai trò Staff (Customer) không thể truy cập cổng /staff")
    public void testNonStaffRoleCannotAccessStaffPortal() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        getDriver().get(ConfigurationManager.getBaseUrl() + "/staff");

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> !d.getCurrentUrl().contains("/staff"));

        Assert.assertFalse(getDriver().getCurrentUrl().contains("/staff"),
                "Khách hàng (Customer) không được phép truy cập cổng làm việc của Staff (/staff)");
    }
}

