package com.eventhub.automation.tests.uc03_logout;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC03_05_AdminLogoutSuccessTest extends LogoutTestSupport {

    private static final By ADMIN_LOGOUT_BUTTON = By.xpath("//aside//button[contains(., 'Đăng xuất')]");

    @Test(description = "TC_UC03_05: Đăng xuất thành công trên cổng Quản trị (Admin)")
    public void testAdminLogoutSuccess() {
        String adminEmail = ConfigurationManager.getAdminEmail();
        String adminPassword = ConfigurationManager.getAdminPassword();
        AuthTestData.requireUserWithRoleAndStatus(adminEmail, "ADMIN", "ACTIVE");
        int activeTokensBeforeLogin = AuthTestData.countActiveRefreshTokens(adminEmail);

        // Bước 1: Đăng nhập Admin -> vào /admin/events/pending
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(adminEmail, adminPassword);
        explicitWait().until(d -> d.getCurrentUrl().contains("/admin"));
        Assert.assertTrue(AuthTestData.countActiveRefreshTokens(adminEmail) > activeTokensBeforeLogin,
                "Admin phải có phiên active mới trong refresh_tokens");

        // Bước 2: Nhấn nút Đăng xuất trên sidebar quản trị
        WebElement logoutButton = explicitWait().until(ExpectedConditions.elementToBeClickable(ADMIN_LOGOUT_BUTTON));
        logoutButton.click();

        // Bước 3: Điều hướng về /login, thu hồi phiên và không vào lại được /admin
        waitForRedirectToLogin();
        Assert.assertEquals(AuthTestData.countActiveRefreshTokens(adminEmail), activeTokensBeforeLogin,
                "Phiên của Admin phải bị thu hồi trong refresh_tokens sau khi đăng xuất");

        getDriver().get(ConfigurationManager.getBaseUrl() + "/admin/events/pending");
        waitForRedirectToLogin();
    }
}

