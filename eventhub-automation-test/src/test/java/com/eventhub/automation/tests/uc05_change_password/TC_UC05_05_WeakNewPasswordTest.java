package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_05_WeakNewPasswordTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_05: Đổi mật khẩu thất bại khi mật khẩu mới dưới 8 ký tự hoặc không đủ độ mạnh")
    public void testWeakNewPassword() {
        String email = ConfigurationManager.getCustomerEmail();
        String currentPassword = ConfigurationManager.getCustomerPassword();
        loginDefaultCustomer();
        String oldHash = AuthTestData.findUserByNormalizedEmail(email).passwordHash();

        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();

        // Trường hợp 1: Mật khẩu mới ngắn hơn 8 ký tự
        changePasswordPage.changePassword(currentPassword, "Pass1@", "Pass1@");
        Assert.assertEquals(changePasswordPage.getFieldError(), "Mật khẩu mới phải từ 8 đến 72 ký tự.",
                "Phải báo lỗi khi mật khẩu mới ngắn hơn 8 ký tự");

        // Trường hợp 2: Mật khẩu mới yếu (chỉ có chữ thường)
        changePasswordPage.changePassword(currentPassword, "weakpass", "weakpass");
        Assert.assertEquals(changePasswordPage.getFieldError(),
                "Mật khẩu mới phải bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.",
                "Phải báo lỗi khi mật khẩu mới không đủ độ phức tạp");

        Assert.assertEquals(AuthTestData.findUserByNormalizedEmail(email).passwordHash(), oldHash,
                "Hash mật khẩu trong CSDL không được thay đổi");
    }
}
