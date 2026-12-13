package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CustomerHeaderComponent extends BasePage {
    private final By accountMenuButton = By.cssSelector("button[aria-controls='customer-account-menu'], button[class*='userMenuBtn']");
    private final By accountDropdown = By.id("customer-account-menu");
    private final By dropdownEmail = By.cssSelector("#customer-account-menu p[class*='dropdownEmail']");
    private final By profileMenuItem = By.xpath("//button[contains(., 'Thông tin cá nhân')]");
    private final By changePasswordMenuItem = By.xpath("//button[contains(., 'Đổi mật khẩu')]");
    private final By myBookingsMenuItem = By.cssSelector("a[href='/customer/booking-cua-toi']");
    private final By myTicketsMenuItem = By.cssSelector("a[href='/customer/ve-cua-toi']");
    private final By notificationsMenuItem = By.cssSelector("a[href='/customer/thong-bao']");
    private final By logoutMenuItem = By.cssSelector("button[class*='danger']");

    // Modal xác nhận đăng xuất
    private final By logoutModal = By.xpath("//h3[contains(text(), 'Xác nhận đăng xuất')]");
    private final By logoutModalBody = By.cssSelector("p[class*='modalBodyText']");
    private final By confirmLogoutButton = By.cssSelector("button[class*='btnConfirmLogout']");
    private final By cancelLogoutButton = By.cssSelector("button[class*='btnCancel']");

    // Guest actions
    private final By loginButton = By.cssSelector("a[href='/login']");
    private final By registerButton = By.cssSelector("a[href='/register']");
    private final By exploreNavLink = By.cssSelector("a[href='/customer/explore']");
    private final By staffWorkspaceLink = By.cssSelector("a[href='/staff']");

    public CustomerHeaderComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isUserLoggedIn() {
        return isDisplayed(accountMenuButton);
    }

    public void openAccountMenu() {
        click(accountMenuButton);
        waitForVisibility(accountDropdown);
    }

    public boolean isAccountDropdownDisplayed() {
        return isDisplayed(accountDropdown);
    }

    public boolean isProfileItemDisplayed() {
        return isDisplayed(profileMenuItem);
    }

    public void clickProfileMenuItem() {
        openAccountMenu();
        click(profileMenuItem);
    }

    public boolean isChangePasswordItemDisplayed() {
        return isDisplayed(changePasswordMenuItem);
    }

    public void clickChangePasswordMenuItem() {
        openAccountMenu();
        click(changePasswordMenuItem);
    }

    public boolean isMyBookingsItemDisplayed() {
        return isDisplayed(myBookingsMenuItem);
    }

    public void clickMyBookingsMenuItem() {
        if (!isDisplayed(myBookingsMenuItem)) {
            openAccountMenu();
        }
        click(myBookingsMenuItem);
    }

    public boolean isMyTicketsItemDisplayed() {
        return isDisplayed(myTicketsMenuItem);
    }

    public void clickMyTicketsMenuItem() {
        if (!isDisplayed(myTicketsMenuItem)) {
            openAccountMenu();
        }
        click(myTicketsMenuItem);
    }

    public boolean isNotificationsItemDisplayed() {
        return isDisplayed(notificationsMenuItem);
    }

    public boolean isLogoutItemDisplayed() {
        return isDisplayed(logoutMenuItem);
    }

    public String getDropdownEmailText() {
        return getText(dropdownEmail);
    }

    public void clickLogoutInOpenMenu() {
        click(logoutMenuItem);
        waitForVisibility(logoutModal);
    }

    public void clickLogoutMenuItem() {
        openAccountMenu();
        clickLogoutInOpenMenu();
    }

    public boolean isLogoutModalDisplayed() {
        return isDisplayed(logoutModal);
    }

    public String getLogoutModalBodyText() {
        return getText(logoutModalBody);
    }

    public void confirmLogout() {
        click(confirmLogoutButton);
    }

    public void cancelLogout() {
        click(cancelLogoutButton);
        waitForInvisibility(logoutModal);
    }

    public CustomerHeaderComponent openHome() {
        open(ConfigurationManager.getBaseUrl() + "/customer");
        wait.until(d -> isDisplayed(loginButton) || isDisplayed(accountMenuButton));
        return this;
    }

    public boolean isLoginButtonDisplayed() {
        return isDisplayed(loginButton);
    }

    public void clickLogin() {
        click(loginButton);
    }

    public boolean isRegisterButtonDisplayed() {
        return isDisplayed(registerButton);
    }

    public void clickRegister() {
        click(registerButton);
    }

    public boolean isStaffWorkspaceLinkDisplayed() {
        return isDisplayed(staffWorkspaceLink);
    }

    public void clickStaffWorkspaceLink() {
        click(staffWorkspaceLink);
    }

    public void clickExplore() {
        click(exploreNavLink);
    }
}

