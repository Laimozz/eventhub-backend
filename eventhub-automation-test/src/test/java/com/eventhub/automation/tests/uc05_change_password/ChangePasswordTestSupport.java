package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

/** Các hằng thông báo và bước dùng chung cho kịch bản UC25 - Đổi mật khẩu. */
public abstract class ChangePasswordTestSupport extends BaseTest {

    protected static final String MSG_LOGIN_INVALID =
            "Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.";

    protected WebDriverWait explicitWait() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
    }

    /** Đăng nhập Customer mặc định và chờ vào giao diện /customer. */
    protected void loginDefaultCustomer() {
        String email = ConfigurationManager.getCustomerEmail();
        String password = ConfigurationManager.getCustomerPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "CUSTOMER", "ACTIVE");
        loginWith(email, password);
    }

    /** Đăng nhập với email/password cho trước và chờ vào /customer. */
    protected void loginWith(String email, String password) {
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);
        explicitWait().until(d -> !d.getCurrentUrl().contains("/login") && d.getCurrentUrl().contains("/customer"));
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        Assert.assertTrue(header.isUserLoggedIn(),
                "Người dùng phải ở trạng thái đã đăng nhập với " + email);
    }

    /** Mở màn hình Đổi mật khẩu từ menu Tài khoản trên header. */
    protected ChangePasswordPage openChangePasswordViaMenu() {
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        header.clickChangePasswordMenuItem();
        explicitWait().until(d -> d.getCurrentUrl().contains("mode=CHANGE_PASSWORD"));
        return new ChangePasswordPage(getDriver()).waitUntilLoaded();
    }

    /** Đăng xuất từ header và chờ chuyển về /login. */
    protected void logoutAndWaitForLogin() {
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        header.clickLogoutMenuItem();
        header.confirmLogout();
        explicitWait().until(ExpectedConditions.urlContains("/login"));
    }
}

