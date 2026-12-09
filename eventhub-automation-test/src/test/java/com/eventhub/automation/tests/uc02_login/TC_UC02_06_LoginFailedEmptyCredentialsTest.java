package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_06_LoginFailedEmptyCredentialsTest extends LoginTestSupport {

    @Test(description = "TC_UC02_06: Đăng nhập thất bại khi bỏ trống Email, Mật khẩu hoặc mật khẩu chỉ chứa khoảng trắng")
    public void testLoginFailedEmptyCredentials() {
        LoginPage loginPage = new LoginPage(getDriver()).open();

        // Trường hợp 1: Bỏ trống cả Email và Mật khẩu -> HTML5 required chặn submit
        loginPage.clickSubmit();
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải ở lại /login khi bỏ trống cả Email và Mật khẩu");
        Assert.assertTrue(loginPage.isEmailValueMissing(),
                "Trường Email phải ở trạng thái thiếu dữ liệu (validity.valueMissing)");

        // Trường hợp 2: Nhập Email, bỏ trống Mật khẩu -> HTML5 required chặn submit
        loginPage.enterEmail(ConfigurationManager.getCustomerEmail());
        loginPage.clickSubmit();
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải ở lại /login khi bỏ trống Mật khẩu");
        Assert.assertTrue(loginPage.isPasswordValueMissing(),
                "Trường Mật khẩu phải ở trạng thái thiếu dữ liệu (validity.valueMissing)");

        // Trường hợp 3: Mật khẩu chỉ gồm khoảng trắng -> client báo lỗi [role='alert']
        loginPage.enterPassword("   ");
        loginPage.clickSubmit();
        Assert.assertTrue(loginPage.waitForErrorMessage().contains("Mật khẩu không được để trống"),
                "Mật khẩu toàn khoảng trắng phải hiển thị cảnh báo không được để trống");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải ở lại /login khi mật khẩu chỉ gồm khoảng trắng");
    }
}
