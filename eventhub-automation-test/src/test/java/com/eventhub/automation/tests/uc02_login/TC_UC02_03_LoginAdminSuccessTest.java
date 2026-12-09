package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_03_LoginAdminSuccessTest extends LoginTestSupport {

    @Test(description = "TC_UC02_03: Đăng nhập thành công với vai trò Admin và điều hướng tới cổng Quản trị")
    public void testLoginAdminSuccess() {
        String email = ConfigurationManager.getAdminEmail();
        String password = ConfigurationManager.getAdminPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "ADMIN", "ACTIVE");
        int activeTokensBefore = AuthTestData.countActiveRefreshTokens(email);

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);

        waitForRedirectTo("/admin/events/pending");
        assertLocalStorageEmpty();
        Assert.assertTrue(AuthTestData.countActiveRefreshTokens(email) > activeTokensBefore,
                "CSDL phải ghi nhận phiên mới cho tài khoản Admin");

        assertSessionPersistsAfterReload("/admin");
    }
}
