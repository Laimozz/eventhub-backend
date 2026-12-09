package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_03_RegisterFailedInvalidEmailTest extends RegisterTestSupport {

    private static final String[] INVALID_EMAILS = {
            "email_sai_dinh_dang",
            "phucna@",
            "@eventhub.test",
            "phuc na@eventhub.test"
    };

    @Test(description = "TC_UC01_03: Đăng ký thất bại khi nhập sai định dạng Email (Exception 3.2)")
    public void testRegisterFailedInvalidEmail() {
        int usersBefore = AuthTestData.countUsers();

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.selectCustomerRole();
        registerPage.enterFullName("Nguyễn Văn Kiểm Thử");
        registerPage.enterPhone("0909123456");
        registerPage.enterPassword("EventHub@123");
        registerPage.enterConfirmPassword("EventHub@123");

        for (String invalidEmail : INVALID_EMAILS) {
            registerPage.enterEmail(invalidEmail);
            registerPage.clickSubmit();

            String alertText = registerPage.waitForAlertError();
            Assert.assertEquals(alertText, MSG_INVALID_INPUT_400,
                    "Phải hiển thị lỗi thông tin chưa hợp lệ cho email: " + invalidEmail);
            Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                    "Vẫn phải ở lại /register khi email sai định dạng: " + invalidEmail);
            Assert.assertTrue(registerPage.isSubmitButtonEnabled(),
                    "Nút Đăng ký phải được bật lại sau lỗi để người dùng sửa");
        }

        Assert.assertEquals(AuthTestData.countUsers(), usersBefore,
                "Không được tạo bản ghi mới trong bảng users khi email sai định dạng");
    }
}
