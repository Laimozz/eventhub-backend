package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_10_LoginWithOldPasswordFailedTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_10: Đăng nhập thất bại bằng mật khẩu cũ sau khi đổi")
    public void testLoginWithOldPasswordFailed() {
        String email = ConfigurationManager.getCustomerEmail();
        String oldPass = ConfigurationManager.getCustomerPassword();
        String newPass = "NewPass@2026!";

        // 1. Đăng nhập và đổi sang mật khẩu mới
        loginDefaultCustomer();
        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword(oldPass, newPass, newPass);
        Assert.assertEquals(changePasswordPage.waitForOutcome(), "SUCCESS",
                "Đổi mật khẩu sang NewPass@2026! phải thành công");

        // 2. Đăng xuất
        logoutAndWaitForLogin();

        // 3. Thử đăng nhập lại bằng mật khẩu cũ -> bị từ chối với thông báo 401
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.enterEmail(email);
        loginPage.enterPassword(oldPass);
        loginPage.clickSubmit();

        Assert.assertEquals(loginPage.waitForErrorMessage(), MSG_LOGIN_INVALID,
                "Hệ thống phải từ chối đăng nhập bằng mật khẩu cũ");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải giữ nguyên tại /login khi đăng nhập bằng mật khẩu cũ");
    }
}
