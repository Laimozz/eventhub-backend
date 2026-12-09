package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_07_PasswordUsedWithin45DaysTest extends ChangePasswordTestSupport {

    private static final String CHANGED_PASS = "ChangedPass@2026!";

    @Test(description = "TC_UC05_07: Đổi mật khẩu thất bại khi trùng mật khẩu đã sử dụng trong 45 ngày gần nhất")
    public void testPasswordUsedWithin45DaysRejected() {
        String initialPass = ConfigurationManager.getCustomerPassword();

        // 1. Đăng nhập bằng tài khoản có sẵn (demo20.customer1@example.test / EventHub@123)
        loginDefaultCustomer();

        // 2. Đổi mật khẩu lần 1: từ mật khẩu ban đầu (EventHub@123) sang ChangedPass@2026!
        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword(initialPass, CHANGED_PASS, CHANGED_PASS);
        Assert.assertEquals(changePasswordPage.waitForOutcome(), "SUCCESS",
                "Đổi mật khẩu lần 1 sang ChangedPass@2026! phải thành công");

        // 3. Đổi mật khẩu lần 2 liên tiếp: từ ChangedPass@2026! quay về lại mật khẩu ban đầu (EventHub@123)
        changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword(CHANGED_PASS, initialPass, initialPass);
        Assert.assertEquals(changePasswordPage.waitForOutcome(), "ERROR",
                "Hệ thống phải từ chối dùng lại mật khẩu đã sử dụng trong 45 ngày gần nhất (" + initialPass + ")");
    }
}
