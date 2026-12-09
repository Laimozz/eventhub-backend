package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_06_NewPasswordSameAsCurrentTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_06: Đổi mật khẩu thất bại khi mật khẩu mới trùng mật khẩu hiện tại")
    public void testNewPasswordSameAsCurrent() {
        String currentPassword = ConfigurationManager.getCustomerPassword();
        loginDefaultCustomer();

        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword(currentPassword, currentPassword, currentPassword);

        Assert.assertEquals(changePasswordPage.waitForOutcome(), "ERROR",
                "Hệ thống phải từ chối khi mật khẩu mới trùng mật khẩu hiện tại");
        String errorText = changePasswordPage.getToastMessage();
        Assert.assertTrue(errorText.contains("không được trùng với mật khẩu hiện tại"),
                "Thông báo lỗi phải chỉ rõ không được trùng mật khẩu hiện tại, thực tế: " + errorText);
    }
}
