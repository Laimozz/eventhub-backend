package com.eventhub.automation.tests.uc03_logout;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

/** Các bước dùng chung cho kịch bản UC03 - Đăng xuất. */
public abstract class LogoutTestSupport extends BaseTest {

    protected static final String MSG_LOGOUT_CONFIRM_BODY =
            "Bạn có chắc chắn muốn đăng xuất khỏi tài khoản EventHub không?";

    protected WebDriverWait explicitWait() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
    }

    /** Đăng nhập Customer mặc định và đảm bảo đã vào cổng /customer với header đã đăng nhập. */
    protected CustomerHeaderComponent loginAsCustomer() {
        String email = ConfigurationManager.getCustomerEmail();
        String password = ConfigurationManager.getCustomerPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "CUSTOMER", "ACTIVE");

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);
        explicitWait().until(d -> !d.getCurrentUrl().contains("/login") && d.getCurrentUrl().contains("/customer"));

        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        Assert.assertTrue(header.isUserLoggedIn(),
                "Người dùng phải ở trạng thái đã đăng nhập trước khi kiểm thử đăng xuất");
        return header;
    }

    /** Chờ trình duyệt điều hướng về /login sau khi đăng xuất. */
    protected void waitForRedirectToLogin() {
        explicitWait().until(ExpectedConditions.urlContains("/login"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Sau khi đăng xuất phải chuyển về /login, thực tế: " + getDriver().getCurrentUrl());
    }

    /** Mở lại trang chủ /customer và kiểm tra header hiển thị đúng trạng thái khách (Đăng nhập / Đăng ký). */
    protected void assertGuestHeaderOnHome() {
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver()).openHome();
        Assert.assertFalse(header.isUserLoggedIn(),
                "Menu tài khoản không được hiển thị sau khi đã đăng xuất");
        Assert.assertTrue(header.isLoginButtonDisplayed(),
                "Nút 'Đăng nhập' phải hiển thị lại ở trạng thái khách");
        Assert.assertTrue(header.isRegisterButtonDisplayed(),
                "Nút 'Đăng ký' phải hiển thị lại ở trạng thái khách");
    }
}

