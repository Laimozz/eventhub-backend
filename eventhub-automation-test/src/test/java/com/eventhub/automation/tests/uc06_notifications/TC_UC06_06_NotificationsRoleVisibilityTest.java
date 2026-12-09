package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.NotificationsPage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC06_06_NotificationsRoleVisibilityTest extends NotificationTestSupport {

    private static final By ADMIN_LOGOUT_BUTTON = By.xpath("//aside//button[contains(., 'Đăng xuất')]");

    @Test(description = "TC_UC06_06: Kiểm tra hiển thị biểu tượng Thông báo theo vai trò (Organizer, Admin có; Staff không)")
    public void testNotificationsRoleVisibility() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String adminEmail = ConfigurationManager.getAdminEmail();
        String staffEmail = ConfigurationManager.getStaffEmail();
        requireSeedAccount(organizerEmail, "ORGANIZER");
        requireSeedAccount(adminEmail, "ADMIN");
        requireSeedAccount(staffEmail, "STAFF");

        // 1. Organizer thấy chuông và mở được /organizer/notifications
        loginAs(organizerEmail, ConfigurationManager.getOrganizerPassword(), "/organizer");
        NotificationsPage orgNotifPage = openNotificationsViaBell("/organizer/notifications");
        Assert.assertTrue(orgNotifPage.isLoaded(), "Organizer phải mở được trang Thông báo");

        // Kết thúc phiên Organizer (thu hồi cookie HttpOnly trên /api/auth) trước khi đăng nhập Admin
        ((JavascriptExecutor) getDriver()).executeAsyncScript(
                "var done = arguments[arguments.length - 1];" +
                "fetch('/api/auth/logout', { method: 'POST', credentials: 'include', headers: { 'X-CSRF-Protection': '1' } })" +
                ".finally(function() { done(); });");

        // 2. Admin thấy chuông và mở được /admin/notifications
        loginAs(adminEmail, ConfigurationManager.getAdminPassword(), "/admin");
        NotificationsPage adminNotifPage = openNotificationsViaBell("/admin/notifications");
        Assert.assertTrue(adminNotifPage.isLoaded(), "Admin phải mở được trang Thông báo");

        explicitWait().until(ExpectedConditions.elementToBeClickable(ADMIN_LOGOUT_BUTTON)).click();
        explicitWait().until(ExpectedConditions.urlContains("/login"));

        // 3. Staff không hiển thị biểu tượng chuông Thông báo
        loginAs(staffEmail, ConfigurationManager.getStaffPassword(), "/customer");
        NotificationsPage staffPage = new NotificationsPage(getDriver());
        Assert.assertFalse(staffPage.isBellDisplayed(),
                "Staff không được hiển thị biểu tượng chuông Thông báo trên header");
    }
}

