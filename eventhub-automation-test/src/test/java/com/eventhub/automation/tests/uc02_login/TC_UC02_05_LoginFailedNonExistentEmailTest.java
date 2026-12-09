package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_05_LoginFailedNonExistentEmailTest extends LoginTestSupport {

    @Test(description = "TC_UC02_05: Đăng nhập thất bại khi Email chưa tồn tại trong hệ thống")
    public void testLoginFailedNonExistentEmail() {
        String nonExistentEmail = "notfound_user_99999@eventhub.test";
        Assert.assertNull(AuthTestData.findUserByNormalizedEmail(nonExistentEmail),
                "Email kiểm thử không được tồn tại trong CSDL");

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.enterEmail(nonExistentEmail);
        loginPage.enterPassword("EventHub@123");
        loginPage.clickSubmit();

        String errorText = loginPage.waitForErrorMessage();
        Assert.assertEquals(errorText, MSG_INVALID_CREDENTIALS_OR_LOCKED,
                "Phải hiển thị cùng thông báo lỗi chung để tránh lộ thông tin tài khoản tồn tại");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải giữ nguyên tại /login khi email chưa đăng ký");
        Assert.assertTrue(loginPage.isSubmitButtonEnabled(),
                "Nút Đăng nhập phải bật lại để người dùng nhập lại");
    }
}
