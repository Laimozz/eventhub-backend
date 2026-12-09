package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_01_ChangePasswordSuccessTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_01: Đổi mật khẩu thành công với dữ liệu hợp lệ")
    public void testChangePasswordSuccess() {
        String email = ConfigurationManager.getCustomerEmail();
        String currentPassword = ConfigurationManager.getCustomerPassword();
        loginDefaultCustomer();
        String oldHash = AuthTestData.findUserByNormalizedEmail(email).passwordHash();

        // Bước 1-3: Mở Đổi mật khẩu từ menu Tài khoản và nhập mật khẩu mới hợp lệ
        ChangePasswordPage changePasswordPage = openChangePasswordViaMenu();
        changePasswordPage.changePassword(currentPassword, "NewPass@2026!", "NewPass@2026!");

        // Bước 4: Xác nhận kết quả SUCCESS và hash mật khẩu mới trong CSDL
        Assert.assertEquals(changePasswordPage.waitForOutcome(), "SUCCESS",
                "Đổi mật khẩu hợp lệ phải trả về trạng thái thành công");

        String newHash = AuthTestData.findUserByNormalizedEmail(email).passwordHash();
        Assert.assertTrue(AuthTestData.isBcryptHash(newHash), "Mật khẩu mới phải được băm BCrypt");
        Assert.assertNotEquals(newHash, oldHash, "Hash mật khẩu trong bảng users phải thay đổi sau khi đổi mật khẩu");
    }
}
