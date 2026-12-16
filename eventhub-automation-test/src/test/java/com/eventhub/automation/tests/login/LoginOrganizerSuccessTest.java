package com.eventhub.automation.tests.login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginOrganizerSuccessTest extends LoginTestSupport {

    @Test(description = "Đăng nhập thành công với vai trò Organizer và điều hướng tới cổng Ban tổ chức")
    public void testLoginOrganizerSuccess() {
        String email = ConfigurationManager.getOrganizerEmail();
        String password = ConfigurationManager.getOrganizerPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "ORGANIZER", "ACTIVE");
        int activeTokensBefore = AuthTestData.countActiveRefreshTokens(email);

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);

        waitForRedirectTo("/organizer");
        assertLocalStorageEmpty();
        Assert.assertTrue(AuthTestData.countActiveRefreshTokens(email) > activeTokensBefore,
                "CSDL phải ghi nhận phiên mới cho tài khoản Organizer");

        assertSessionPersistsAfterReload("/organizer");
    }
}
