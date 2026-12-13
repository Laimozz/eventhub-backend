package com.eventhub.automation.tests.uc14_staff_events;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC_UC14_08_GuestRedirectFromStaffPortalTest extends BaseTest {

    @Test(description = "TC_UC14_08: Khách chưa đăng nhập truy cập cổng Staff (/staff) bị chuyển hướng sang trang đăng nhập")
    public void testGuestRedirectFromStaffPortal() {
        getDriver().get(ConfigurationManager.getBaseUrl() + "/staff");

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> d.getCurrentUrl().contains("/login"));

        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Người dùng chưa đăng nhập truy cập /staff phải bị chuyển hướng về /login");
    }
}

