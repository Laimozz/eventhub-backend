package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_07_LoginFailedLockedAccountTest extends LoginTestSupport {

    @Test(description = "TC_UC02_07: Đăng nhập thất bại với tài khoản đang ở trạng thái Bị khóa (LOCKED)")
    public void testLoginFailedLockedAccount() {
        String lockedEmail = ConfigurationManager.getLockedCustomerEmail();
        String password = ConfigurationManager.get("locked.customer.password", ConfigurationManager.getCustomerPassword());
        AuthTestData.requireUserWithRoleAndStatus(lockedEmail, null, "LOCKED");
        int activeTokensBefore = AuthTestData.countActiveRefreshTokens(lockedEmail);

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.enterEmail(lockedEmail);
        loginPage.enterPassword(password);
        loginPage.clickSubmit();

        String errorText = loginPage.waitForErrorMessage();
        Assert.assertEquals(errorText, MSG_INVALID_CREDENTIALS_OR_LOCKED,
                "Tài khoản LOCKED phải bị từ chối với thông báo chung HTTP 401");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Phải giữ nguyên tại /login khi tài khoản bị khóa");
        Assert.assertEquals(AuthTestData.countActiveRefreshTokens(lockedEmail), activeTokensBefore,
                "Không được tạo phiên đăng nhập mới cho tài khoản bị khóa");
    }
}
