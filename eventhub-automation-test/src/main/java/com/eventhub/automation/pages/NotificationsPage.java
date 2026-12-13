package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

public class NotificationsPage extends BasePage {

    private final By bellLink = By.cssSelector("a[href='/customer/thong-bao'][aria-label^='Thông báo'], a[href='/organizer/notifications'][aria-label^='Thông báo'], a[href='/admin/notifications'][aria-label^='Thông báo']");
    private final By bellBadgeCount = By.cssSelector("a[aria-label^='Thông báo'] span[class*='count']");

    private final By pageTitle = By.xpath("//h1[contains(text(), 'Thông báo')]");
    private final By loadingStatus = By.xpath("//p[@role='status' and contains(., 'Đang tải thông báo')]");
    private final By notificationItems = By.cssSelector("article");
    private final By unreadItems = By.cssSelector("article[class*='unread']");
    private final By emptyMessage = By.xpath("//p[normalize-space()='Chưa có thông báo.']");
    private final By footerCountText = By.cssSelector("footer span");
    private final By btnMarkAllRead = By.xpath("//button[contains(text(), 'Đánh dấu tất cả đã đọc')]");
    private final By btnReload = By.xpath("//button[normalize-space()='Làm mới']");
    private final By btnPrevPage = By.xpath("//footer//button[normalize-space()='Trước']");
    private final By btnNextPage = By.xpath("//footer//button[normalize-space()='Sau']");

    public NotificationsPage(WebDriver driver) {
        super(driver);
    }

    public NotificationsPage open() {
        open(ConfigurationManager.getBaseUrl() + "/customer/thong-bao");
        return waitUntilLoaded();
    }

    public NotificationsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitForInvisibility(loadingStatus);
        waitForVisibility(footerCountText);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public boolean isBellDisplayed() {
        return isDisplayed(bellLink);
    }

    public void clickBell() {
        click(bellLink);
    }

    public String getBellBadgeText() {
        return isDisplayed(bellBadgeCount) ? getText(bellBadgeCount) : "";
    }

    public boolean isBellBadgeDisplayed() {
        return isDisplayed(bellBadgeCount);
    }

    public int getNotificationsCount() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver.findElements(notificationItems).size();
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    public int getUnreadCountOnPage() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver.findElements(unreadItems).size();
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    public boolean hasUnreadNotification() {
        return getUnreadCountOnPage() > 0;
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(emptyMessage);
    }

    public String getFooterCountText() {
        return getText(footerCountText);
    }

    public boolean isMarkAllReadButtonEnabled() {
        WebElement btn = waitForVisibility(btnMarkAllRead);
        return btn.isEnabled();
    }

    public void clickMarkAllRead() {
        click(btnMarkAllRead);
    }

    public void clickReload() {
        click(btnReload);
        waitForInvisibility(loadingStatus);
    }

    public WebElement findNotificationCardByTitle(String title) {
        By cardLocator = By.xpath("//article[.//h2[normalize-space()='" + title + "']]");
        return waitForVisibility(cardLocator);
    }

    public String getStatusLabelOfTitle(String title) {
        By labelLocator = By.xpath("//article[.//h2[normalize-space()='" + title + "']]//span");
        return getText(labelLocator);
    }

    public String getContentOfTitle(String title) {
        By contentLocator = By.xpath("//article[.//h2[normalize-space()='" + title + "']]//p");
        return getText(contentLocator);
    }

    public String getTimeOfTitle(String title) {
        By timeLocator = By.xpath("//article[.//h2[normalize-space()='" + title + "']]//time");
        return getText(timeLocator);
    }

    public boolean isCardUnread(String title) {
        WebElement card = findNotificationCardByTitle(title);
        String cls = card.getAttribute("class");
        return cls != null && cls.contains("unread");
    }

    public boolean hasMarkReadButtonForTitle(String title) {
        By btnLocator = By.xpath("//article[.//h2[normalize-space()='" + title + "']]//button[contains(., 'Đánh dấu đã đọc')]");
        return isDisplayed(btnLocator);
    }

    public void clickMarkReadForTitle(String title) {
        By btnLocator = By.xpath("//article[.//h2[normalize-space()='" + title + "']]//button[contains(., 'Đánh dấu đã đọc')]");
        click(btnLocator);
    }

    public boolean isPrevPageEnabled() {
        return waitForVisibility(btnPrevPage).isEnabled();
    }

    public boolean isNextPageEnabled() {
        return waitForVisibility(btnNextPage).isEnabled();
    }

    public void clickNextPage() {
        click(btnNextPage);
        waitForInvisibility(loadingStatus);
    }

    public void clickPrevPage() {
        click(btnPrevPage);
        waitForInvisibility(loadingStatus);
    }

    public List<WebElement> getAllCards() {
        return driver.findElements(notificationItems);
    }
}
