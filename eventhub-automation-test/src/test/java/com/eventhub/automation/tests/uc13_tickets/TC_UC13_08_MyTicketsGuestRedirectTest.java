package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC_UC13_08_MyTicketsGuestRedirectTest extends BaseTest {

    @Test(description = "TC_UC13_08: Khách chưa đăng nhập truy cập trang Vé của tôi bị chuyển hướng sang trang đăng nhập")
    public void testMyTicketsGuestRedirect() {
        getDriver().get(ConfigurationManager.getBaseUrl() + "/customer/ve-cua-toi");

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> d.getCurrentUrl().contains("/login"));

        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Người dùng chưa đăng nhập truy cập /customer/ve-cua-toi phải bị chuyển hướng về /login");
    }
}

