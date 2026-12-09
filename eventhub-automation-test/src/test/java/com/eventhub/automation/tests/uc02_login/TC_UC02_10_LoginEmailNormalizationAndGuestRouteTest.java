package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Locale;

public class TC_UC02_10_LoginEmailNormalizationAndGuestRouteTest extends LoginTestSupport {

    @Test(description = "TC_UC02_10: Chuẩn hóa Email (chữ hoa, khoảng trắng) khi đăng nhập và chặn truy cập /login khi đã đăng nhập")
    public void testLoginEmailNormalizationAndGuestRoute() {
        String email = ConfigurationManager.getCustomerEmail();
        String password = ConfigurationManager.getCustomerPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "CUSTOMER", "ACTIVE");

        // Bước 1-2: Đăng nhập bằng email viết hoa kèm khoảng trắng đầu/cuối
        String rawEmail = "  " + email.toUpperCase(Locale.ROOT) + "  ";
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(rawEmail, password);

        waitForRedirectTo("/customer");
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        Assert.assertTrue(header.isUserLoggedIn(),
                "Đăng nhập với email chữ hoa + khoảng trắng đầu/cuối phải thành công");

        // Bước 3: Đã đăng nhập nhưng mở lại /login -> GuestRoute tự động chuyển hướng về /customer
        getDriver().get(ConfigurationManager.getBaseUrl() + "/login");
        waitForRedirectTo("/customer");
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Người dùng đã đăng nhập không được phép ở lại trang /login");
    }
}

