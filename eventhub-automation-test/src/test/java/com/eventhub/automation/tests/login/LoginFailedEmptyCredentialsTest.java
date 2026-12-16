package com.eventhub.automation.tests.login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginFailedEmptyCredentialsTest extends LoginTestSupport {

    @Test(description = "Đăng nhập thất bại khi bỏ trống Email hoặc Mật khẩu")
    public void testLoginFailedEmptyCredentials() {
        LoginPage loginPage = new LoginPage(getDriver()).open();

        // 1. Bỏ trống cả Email và Mật khẩu
        loginPage.clickSubmit();
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải giữ nguyên ở /login khi bỏ trống cả 2 trường");
        Assert.assertTrue(loginPage.isEmailValueMissing(), "Ô Email phải báo thiếu dữ liệu (required)");
        Assert.assertTrue(loginPage.isPasswordValueMissing(), "Ô Mật khẩu phải báo thiếu dữ liệu (required)");

        // 2. Nhập Email, bỏ trống Mật khẩu
        loginPage.enterEmail(ConfigurationManager.getCustomerEmail());
        loginPage.clickSubmit();
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải giữ nguyên ở /login khi bỏ trống Mật khẩu");
        Assert.assertTrue(loginPage.isPasswordValueMissing(), "Ô Mật khẩu phải báo thiếu dữ liệu (required)");

        // 3. Bỏ trống Email, nhập Mật khẩu
        loginPage.enterEmail("");
        loginPage.enterPassword(ConfigurationManager.getCustomerPassword());
        loginPage.clickSubmit();
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải giữ nguyên ở /login khi bỏ trống Email");
        Assert.assertTrue(loginPage.isEmailValueMissing(), "Ô Email phải báo thiếu dữ liệu (required)");
    }
}

