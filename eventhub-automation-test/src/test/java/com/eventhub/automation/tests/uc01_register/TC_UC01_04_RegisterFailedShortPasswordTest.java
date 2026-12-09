package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import com.eventhub.automation.utils.DataHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_04_RegisterFailedShortPasswordTest extends RegisterTestSupport {

    private static final String[] SHORT_PASSWORDS = {
            "Pass12@", // biên dưới 7 ký tự
            "Abc12@"   // 6 ký tự
    };

    @Test(description = "TC_UC01_04: Đăng ký thất bại khi mật khẩu ngắn hơn 8 ký tự (Exception 3.3)")
    public void testRegisterFailedShortPassword() {
        int usersBefore = AuthTestData.countUsers();
        String email = DataHelper.generateRandomEmail();

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.selectCustomerRole();
        registerPage.enterFullName("Nguyễn Văn Kiểm Thử");
        registerPage.enterEmail(email);

        for (String shortPassword : SHORT_PASSWORDS) {
            registerPage.enterPassword(shortPassword);
            registerPage.enterConfirmPassword(shortPassword);
            registerPage.clickSubmit();

            Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                    "Phải giữ nguyên tại /register với mật khẩu ngắn: " + shortPassword);
            Assert.assertEquals(registerPage.getPasswordError(), MSG_PASSWORD_MIN_OR_BLANK,
                    "Nội dung cảnh báo mật khẩu dưới 8 ký tự");
            Assert.assertEquals(registerPage.getPasswordAriaInvalid(), "true",
                    "Ô mật khẩu phải được đánh dấu aria-invalid=true");
        }

        Assert.assertEquals(AuthTestData.countUsers(), usersBefore,
                "Không được tạo tài khoản khi mật khẩu ngắn hơn 8 ký tự");
    }
}
