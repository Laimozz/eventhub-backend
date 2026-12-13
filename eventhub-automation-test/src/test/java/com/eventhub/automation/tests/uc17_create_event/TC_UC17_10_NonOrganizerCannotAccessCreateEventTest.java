package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC_UC17_10_NonOrganizerCannotAccessCreateEventTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_10: Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Tạo sự kiện")
    public void testNonOrganizerCannotAccessCreateEvent() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        getDriver().get(ConfigurationManager.getBaseUrl() + "/organizer/events/new/details");

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> !d.getCurrentUrl().contains("/organizer/events/new"));

        Assert.assertFalse(getDriver().getCurrentUrl().contains("/organizer/events/new"),
                "Khách hàng (Customer) không được phép truy cập trang tạo sự kiện của Organizer");
    }
}

