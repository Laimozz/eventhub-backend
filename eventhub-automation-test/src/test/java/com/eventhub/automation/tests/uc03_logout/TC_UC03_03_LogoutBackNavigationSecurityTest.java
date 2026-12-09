package com.eventhub.automation.tests.uc03_logout;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC03_03_LogoutBackNavigationSecurityTest extends LogoutTestSupport {

    @Test(description = "TC_UC03_03: Kiểm tra bảo mật không thể truy cập lại trang riêng tư sau khi đăng xuất")
    public void testLogoutBackNavigationSecurity() {
        // Bước 1: Đăng nhập và mở trang riêng tư /customer/ve-cua-toi
        CustomerHeaderComponent header = loginAsCustomer();
        getDriver().get(ConfigurationManager.getBaseUrl() + "/customer/ve-cua-toi");
        explicitWait().until(d -> d.getCurrentUrl().contains("/customer/ve-cua-toi"));

        // Bước 2: Đăng xuất thành công -> chuyển về /login
        header.clickLogoutMenuItem();
        header.confirmLogout();
        waitForRedirectToLogin();

        // Bước 3: Bấm Back trên trình duyệt -> không được xem lại trang vé, phải quay về /login
        getDriver().navigate().back();
        waitForRedirectToLogin();

        // Bước 4: Điều hướng trực tiếp tới /customer/booking-cua-toi -> vẫn bị chặn và chuyển về /login
        getDriver().get(ConfigurationManager.getBaseUrl() + "/customer/booking-cua-toi");
        waitForRedirectToLogin();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Không được phép truy cập trang riêng tư sau khi đã đăng xuất");
    }
}
