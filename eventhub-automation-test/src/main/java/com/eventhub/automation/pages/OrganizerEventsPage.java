package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Sự kiện của tôi (/organizer/events - OrganizerEventsPage.tsx).
 */
public class OrganizerEventsPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(text(), 'Sự kiện của tôi')]");
    private final By loadingIndicator = By.xpath("//div[@role='status' and contains(., 'Đang tải danh sách sự kiện')]");
    private final By eventCards = By.cssSelector("article[class*='eventCard']");
    private final By searchInput = By.cssSelector("input[name='search']");
    private final By searchButton = By.xpath("//form//button[normalize-space()='Tìm kiếm']");
    private final By filterNav = By.cssSelector("nav[aria-label='Lọc trạng thái sự kiện']");

    // Empty states
    private final By emptyNoEventsTitle = By.xpath("//h2[normalize-space()='Chưa có sự kiện nào']");
    private final By emptyNoMatchTitle = By.xpath("//h2[normalize-space()='Không tìm thấy sự kiện phù hợp']");
    private final By clearFilterButton = By.xpath("//button[normalize-space()='Bỏ bộ lọc']");
    private final By createNewEventLink = By.xpath("//a[contains(., 'Tạo sự kiện mới')]");

    // Cancel event modal (giữ nguyên tương thích với package cancel_event)
    private final By cancelButtons = By.cssSelector("button[class*='cancelButton']");
    private final By cancelReasonTextarea = By.id("cancel-reason");
    private final By btnConfirmCancel = By.xpath("//button[contains(., 'Xác nhận hủy')]");
    private final By btnKeepEvent = By.xpath("//button[contains(., 'Giữ sự kiện')]");
    private final By errorBanner = By.cssSelector("p[role='alert'], p[class*='errorBanner']");
    private final By cancelDialog = By.xpath("//h2[contains(text(), 'Xác nhận hủy sự kiện')]");

    public OrganizerEventsPage(WebDriver driver) {
        super(driver);
    }

    public OrganizerEventsPage open() {
        open(ConfigurationManager.getBaseUrl() + "/organizer/events");
        return waitUntilLoaded();
    }

    public OrganizerEventsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15), Duration.ofMillis(150))
                    .until(d -> d.findElements(loadingIndicator).isEmpty()
                            && (!d.findElements(eventCards).isEmpty()
                            || !d.findElements(emptyNoEventsTitle).isEmpty()
                            || !d.findElements(emptyNoMatchTitle).isEmpty()));
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getEventCardsCount() {
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            return driver.findElements(eventCards).size();
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    /** Giữ tương thích với package cancel_event. */
    public int getEventsCount() {
        return driver.findElements(By.cssSelector("article, div[class*='eventCard']")).size();
    }

    public String getFirstEventCardText() {
        List<WebElement> cards = driver.findElements(eventCards);
        if (cards.isEmpty()) {
            return "";
        }
        highlightElement(cards.get(0));
        return cards.get(0).getText().trim();
    }

    public void clickViewDetailByEventId(int eventId) {
        By link = By.xpath("//article[contains(@class, 'eventCard')]//a[@href='/organizer/events/" + eventId
                + "' and normalize-space()='Xem chi tiết']");
        click(link);
    }

    public void filterByStatusLabel(String statusLabel) {
        By btn = By.xpath("//nav[@aria-label='Lọc trạng thái sự kiện']//button[starts-with(normalize-space(), '"
                + statusLabel + "')]");
        click(btn);
        waitUntilLoaded();
    }

    public boolean isStatusFilterSelected(String statusLabel) {
        By btn = By.xpath("//nav[@aria-label='Lọc trạng thái sự kiện']//button[starts-with(normalize-space(), '"
                + statusLabel + "')]");
        return "true".equals(waitForVisibility(btn).getAttribute("aria-pressed"));
    }

    public void searchByName(String keyword) {
        type(searchInput, keyword);
        click(searchButton);
        waitUntilLoaded();
    }

    public boolean isEmptyNoEventsDisplayed() {
        return isDisplayed(emptyNoEventsTitle);
    }

    public boolean isEmptyNoMatchDisplayed() {
        return isDisplayed(emptyNoMatchTitle);
    }

    public boolean isCreateNewEventLinkDisplayed() {
        return isDisplayed(createNewEventLink);
    }

    public void clickClearFilters() {
        click(clearFilterButton);
        waitUntilLoaded();
    }

    public boolean hasCancelableEvent() {
        return !driver.findElements(cancelButtons).isEmpty();
    }

    public void clickFirstCancelButton() {
        List<WebElement> btns = driver.findElements(cancelButtons);
        if (!btns.isEmpty()) {
            WebElement btn = btns.get(0);
            highlightElement(btn);
            btn.click();
            delay();
            waitForVisibility(cancelReasonTextarea);
        }
    }

    public boolean isCancelDialogDisplayed() {
        return isDisplayed(cancelDialog);
    }

    public void enterCancelReason(String reason) {
        type(cancelReasonTextarea, reason);
    }

    public void clickConfirmCancel() {
        click(btnConfirmCancel);
    }

    public void clickKeepEvent() {
        click(btnKeepEvent);
    }

    public void dismissCancelDialog() {
        clickKeepEvent();
    }

    public boolean isErrorBannerDisplayed() {
        return isDisplayed(errorBanner);
    }

    public String getErrorBannerText() {
        return getText(errorBanner);
    }
}
