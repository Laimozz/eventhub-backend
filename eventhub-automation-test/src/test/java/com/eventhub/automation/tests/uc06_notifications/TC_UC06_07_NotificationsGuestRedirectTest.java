package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.config.ConfigurationManager;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC06_07_NotificationsGuestRedirectTest extends NotificationTestSupport {

    @Test(description = "TC_UC06_07: Khách chưa đăng nhập truy cập trang Thông báo bị chuyển hướng sang trang đăng nhập")
    public void testNotificationsGuestRedirect() {
        getDriver().get(ConfigurationManager.getBaseUrl() + "/customer/thong-bao");
        explicitWait().until(d -> d.getCurrentUrl().contains("/login"));

        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Người dùng chưa đăng nhập truy cập /customer/thong-bao phải bị chuyển hướng về /login");
    }
}

