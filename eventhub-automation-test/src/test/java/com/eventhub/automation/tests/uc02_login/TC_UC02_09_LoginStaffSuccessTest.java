package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_09_LoginStaffSuccessTest extends LoginTestSupport {

    @Test(description = "TC_UC02_09: Đăng nhập thành công với vai trò Staff, hiển thị thanh kênh Staff và truy cập /staff")
    public void testLoginStaffSuccess() {
        String email = ConfigurationManager.getStaffEmail();
        String password = ConfigurationManager.getStaffPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "STAFF", "ACTIVE");
        int activeTokensBefore = AuthTestData.countActiveRefreshTokens(email);

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);

        // Staff sau đăng nhập vào cổng /customer kèm thanh thông báo & liên kết chuyển sang /staff
        waitForRedirectTo("/customer");
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        Assert.assertTrue(header.isUserLoggedIn(), "Header phải hiển thị menu tài khoản của Staff");
        Assert.assertTrue(header.isStaffWorkspaceLinkDisplayed(),
                "Giao diện Staff phải hiển thị lối vào 'Bảng làm việc Staff' / 'Kênh Staff' dẫn tới /staff");
        Assert.assertTrue(AuthTestData.countActiveRefreshTokens(email) > activeTokensBefore,
                "CSDL phải ghi nhận phiên hoạt động mới cho tài khoản Staff");

        // Nhấn chuyển sang cổng làm việc /staff
        header.clickStaffWorkspaceLink();
        explicitWait().until(ExpectedConditions.urlContains("/staff"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/staff"),
                "Staff phải truy cập thành công giao diện làm việc /staff");
    }
}

