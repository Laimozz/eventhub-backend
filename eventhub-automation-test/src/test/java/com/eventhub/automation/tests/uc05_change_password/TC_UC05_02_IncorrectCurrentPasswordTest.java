package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_02_IncorrectCurrentPasswordTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_02: Đổi mật khẩu thất bại khi nhập sai mật khẩu hiện tại")
    public void testIncorrectCurrentPassword() {
        String email = ConfigurationManager.getCustomerEmail();
        loginDefaultCustomer();
        String oldHash = AuthTestData.findUserByNormalizedEmail(email).passwordHash();

        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword("WrongPassword@999", "NewPass@2026!", "NewPass@2026!");

        Assert.assertEquals(changePasswordPage.waitForOutcome(), "ERROR",
                "Hệ thống phải trả về lỗi khi nhập sai mật khẩu hiện tại");
        String errorText = changePasswordPage.getToastMessage();
        Assert.assertTrue(errorText.contains("Mật khẩu hiện tại không chính xác"),
                "Thông báo lỗi phải chỉ rõ mật khẩu hiện tại không chính xác, thực tế: " + errorText);
        Assert.assertEquals(AuthTestData.findUserByNormalizedEmail(email).passwordHash(), oldHash,
                "Hash mật khẩu trong CSDL không được thay đổi");
    }
}
