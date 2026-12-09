package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.NotificationsPage;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import com.eventhub.automation.utils.DataHelper;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

/** Các bước dùng chung cho kịch bản UC06 - Xem và quản lý thông báo. */
public abstract class NotificationTestSupport extends BaseTest {

    protected WebDriverWait explicitWait() {
        WebDriverWait w = new WebDriverWait(getDriver(), Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        w.ignoring(StaleElementReferenceException.class);
        return w;
    }

    /** Đăng nhập tài khoản theo email/password và chờ rời khỏi /login. */
    protected void loginAs(String email, String password, String expectedUrlPart) {
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);
        explicitWait().until(d -> !d.getCurrentUrl().contains("/login") && d.getCurrentUrl().contains(expectedUrlPart));
    }

    /** Đăng ký một tài khoản Customer mới hoàn toàn (chưa có thông báo nào) và trả về email. */
    protected String registerFreshCustomer(String password) {
        String email = DataHelper.generateRandomEmail();
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("CUSTOMER", DataHelper.generateRandomName(), email, DataHelper.generateRandomPhone(), password, password);
        explicitWait().until(ExpectedConditions.urlContains("/login"));
        return email;
    }

    /** Chờ số badge trên chuông khớp với số lượng mong đợi (hoặc biến mất nếu expected == 0). */
    protected void waitForBellBadgeCount(NotificationsPage page, int expectedUnread) {
        explicitWait().until(d -> {
            if (expectedUnread <= 0) {
                return !page.isBellBadgeDisplayed();
            }
            String expectedText = expectedUnread > 99 ? "99+" : String.valueOf(expectedUnread);
            return page.isBellBadgeDisplayed() && expectedText.equals(page.getBellBadgeText());
        });
    }

    /** Đảm bảo tài khoản seed tồn tại trước khi chạy test. */
    protected void requireSeedAccount(String email, String role) {
        AuthTestData.requireUserWithRoleAndStatus(email, role, "ACTIVE");
    }

    /** Đăng xuất Customer/Staff từ CustomerHeader về /login. */
    protected void logoutCustomer() {
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        header.clickLogoutMenuItem();
        header.confirmLogout();
        explicitWait().until(ExpectedConditions.urlContains("/login"));
    }

    /** Mở trang Thông báo bằng cách nhấn vào biểu tượng chuông trên header. */
    protected NotificationsPage openNotificationsViaBell(String expectedPath) {
        NotificationsPage page = new NotificationsPage(getDriver());
        explicitWait().until(d -> page.isBellDisplayed());
        Assert.assertTrue(page.isBellDisplayed(), "Biểu tượng chuông Thông báo phải hiển thị trên header");
        page.clickBell();
        explicitWait().until(ExpectedConditions.urlContains(expectedPath));
        return page.waitUntilLoaded();
    }
}

