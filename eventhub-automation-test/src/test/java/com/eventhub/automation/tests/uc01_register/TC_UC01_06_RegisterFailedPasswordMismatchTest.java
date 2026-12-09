package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import com.eventhub.automation.utils.DataHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_06_RegisterFailedPasswordMismatchTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_06: Đăng ký thất bại khi Xác nhận mật khẩu không khớp (Exception 3.4)")
    public void testRegisterPasswordMismatch() {
        int usersBefore = AuthTestData.countUsers();

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register(
                "CUSTOMER",
                "Nguyễn Văn Kiểm Thử",
                DataHelper.generateRandomEmail(),
                null,
                "EventHub@123",
                "EventHub@456");

        Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                "Phải ở lại /register khi xác nhận mật khẩu không khớp");
        Assert.assertEquals(registerPage.getConfirmPasswordError(), MSG_CONFIRM_MISMATCH,
                "Nội dung lỗi tại ô Xác nhận mật khẩu");
        Assert.assertEquals(registerPage.getConfirmPasswordAriaInvalid(), "true",
                "Ô xác nhận mật khẩu phải được đánh dấu aria-invalid=true");
        Assert.assertEquals(AuthTestData.countUsers(), usersBefore,
                "Không được tạo tài khoản khi xác nhận mật khẩu không khớp");
    }
}
