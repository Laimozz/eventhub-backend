package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_04_LoginFailedWrongPasswordTest extends LoginTestSupport {

    @Test(description = "TC_UC02_04: Đăng nhập thất bại khi nhập sai Mật khẩu")
    public void testLoginFailedWrongPassword() {
        String email = ConfigurationManager.getCustomerEmail();
        AuthTestData.requireUserWithRoleAndStatus(email, "CUSTOMER", "ACTIVE");
        int activeTokensBefore = AuthTestData.countActiveRefreshTokens(email);

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.enterEmail(email);
        loginPage.enterPassword("SaiMatKhau123@");
        loginPage.clickSubmit();

        String errorText = loginPage.waitForErrorMessage();
        Assert.assertEquals(errorText, MSG_INVALID_CREDENTIALS_OR_LOCKED,
                "Phải hiển thị thông báo lỗi chung khi sai mật khẩu");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải giữ nguyên tại /login khi sai mật khẩu");
        Assert.assertEquals(loginPage.getEmailValue(), email,
                "Email đã nhập phải được giữ nguyên để người dùng thử lại");
        Assert.assertTrue(loginPage.isSubmitButtonEnabled(),
                "Nút Đăng nhập phải bật lại sau khi báo lỗi");
        Assert.assertEquals(AuthTestData.countActiveRefreshTokens(email), activeTokensBefore,
                "Không được tạo phiên đăng nhập mới khi sai mật khẩu");
    }
}
