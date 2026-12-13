package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC_UC12_08_BookingHistoryGuestRedirectTest extends BaseTest {

    @Test(description = "TC_UC12_08: Khách chưa đăng nhập truy cập trang Lịch sử booking bị chuyển hướng sang trang đăng nhập")
    public void testBookingHistoryGuestRedirect() {
        getDriver().get(ConfigurationManager.getBaseUrl() + "/customer/booking-cua-toi");

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> d.getCurrentUrl().contains("/login"));

        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Người dùng chưa đăng nhập truy cập /customer/booking-cua-toi phải bị chuyển hướng về /login");
    }
}

