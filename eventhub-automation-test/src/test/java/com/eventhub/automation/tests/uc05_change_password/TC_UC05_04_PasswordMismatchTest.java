package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_04_PasswordMismatchTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_04: Đổi mật khẩu thất bại khi xác nhận mật khẩu mới không khớp")
    public void testPasswordMismatch() {
        String email = ConfigurationManager.getCustomerEmail();
        loginDefaultCustomer();
        String oldHash = AuthTestData.findUserByNormalizedEmail(email).passwordHash();

        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword(ConfigurationManager.getCustomerPassword(), "NewPass@2026!", "DifferentPass@2026!");

        Assert.assertEquals(changePasswordPage.waitForOutcome(), "ERROR",
                "Phải chặn đổi mật khẩu khi xác nhận không khớp");
        Assert.assertEquals(changePasswordPage.getFieldError(), "Mật khẩu xác nhận không trùng khớp.",
                "Thông báo lỗi xác nhận mật khẩu không trùng khớp");
        Assert.assertEquals(AuthTestData.findUserByNormalizedEmail(email).passwordHash(), oldHash,
                "Hash mật khẩu trong CSDL không được thay đổi");
    }
}
