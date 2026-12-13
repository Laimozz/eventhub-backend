package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC_UC21_08_NonOrganizerCannotAccessBookingsPageTest extends OrganizerBookingsTestSupport {

    @Test(description = "TC_UC21_08: Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Quản lý Booking")
    public void testNonOrganizerCannotAccessBookingsPage() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        getDriver().get(ConfigurationManager.getBaseUrl() + "/organizer/bookings");

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> !d.getCurrentUrl().contains("/organizer/bookings"));

        Assert.assertFalse(getDriver().getCurrentUrl().contains("/organizer/bookings"),
                "Khách hàng (Customer) không được phép truy cập /organizer/bookings");
    }
}

