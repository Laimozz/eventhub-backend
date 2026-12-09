package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_09_LoginWithNewPasswordTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_09: Đăng nhập thành công bằng mật khẩu mới sau khi đổi")
    public void testLoginWithNewPassword() {
        String email = ConfigurationManager.getCustomerEmail();
        String oldPass = ConfigurationManager.getCustomerPassword();
        String newPass = "NewPass@2026!";

        // 1. Đăng nhập và đổi sang mật khẩu mới
        loginDefaultCustomer();
        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword(oldPass, newPass, newPass);
        Assert.assertEquals(changePasswordPage.waitForOutcome(), "SUCCESS",
                "Đổi mật khẩu sang NewPass@2026! phải thành công");

        // 2. Đăng xuất và đăng nhập lại bằng mật khẩu mới
        logoutAndWaitForLogin();
        loginWith(email, newPass);
    }
}
