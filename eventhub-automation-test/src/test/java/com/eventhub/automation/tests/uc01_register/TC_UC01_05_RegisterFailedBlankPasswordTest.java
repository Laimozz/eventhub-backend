package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import com.eventhub.automation.utils.DataHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_05_RegisterFailedBlankPasswordTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_05: Đăng ký thất bại khi mật khẩu chỉ chứa khoảng trắng")
    public void testRegisterFailedBlankPassword() {
        int usersBefore = AuthTestData.countUsers();
        String email = DataHelper.generateRandomEmail();
        String blankPassword = "        "; // 8 dấu cách

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("CUSTOMER", "Nguyễn Văn Kiểm Thử", email, null, blankPassword, blankPassword);

        Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                "Phải ở lại /register khi mật khẩu chỉ gồm khoảng trắng");
        Assert.assertEquals(registerPage.getPasswordError(), MSG_PASSWORD_MIN_OR_BLANK,
                "Phải báo lỗi không được chỉ chứa khoảng trắng");
        Assert.assertEquals(registerPage.getPasswordAriaInvalid(), "true",
                "Ô mật khẩu phải được đánh dấu aria-invalid=true");
        Assert.assertEquals(AuthTestData.countUsers(), usersBefore,
                "Không được tạo tài khoản khi mật khẩu chỉ chứa khoảng trắng");
    }
}

