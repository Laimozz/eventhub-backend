package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho cổng làm việc Nhân viên soát vé (/staff - StaffDashboardPage.tsx).
 */
public class StaffDashboardPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(text(), 'Giao diện của Staff')]");
    private final By listHeading = By.xpath("//h2[contains(text(), 'Danh sách ca trực sự kiện')]");
    private final By loadingSubtitle = By.xpath("//p[contains(text(), 'Đang tải dữ liệu ca trực')]");
    private final By listSubtitle = By.xpath("//section[.//h2[contains(text(), 'Danh sách ca trực sự kiện')]]//p");
    private final By assignedEventCards = By.cssSelector("article[class*='card'], article[class*='eventCard'], div[class*='eventCard']");
    private final By eventDetailLinks = By.xpath("//a[contains(., 'Chi tiết sự kiện') or contains(., 'Soát vé')]");

    // Bộ lọc (EventFilterBar)
    private final By searchInput = By.cssSelector("input[placeholder*='Tìm kiếm nhanh']");
    private final By clearSearchButton = By.cssSelector("button[title='Xóa tìm kiếm']");
    private final By tabAll = By.xpath("//button[starts-with(normalize-space(), 'Tất cả')]");
    private final By tabOngoing = By.xpath("//button[contains(normalize-space(), 'Đang diễn ra')]");
    private final By tabApproved = By.xpath("//button[normalize-space()='Sắp tới']");
    private final By tabCompleted = By.xpath("//button[normalize-space()='Đã kết thúc']");
    private final By dateAllButton = By.xpath("//button[normalize-space()='Tất cả ngày']");
    private final By dateTodayButton = By.xpath("//button[normalize-space()='Hôm nay']");
    private final By customDateInput = By.cssSelector("input[type='date'][title='Chọn ngày cụ thể']");
    private final By resetFilterButton = By.xpath("//button[contains(., 'Đặt lại bộ lọc') or contains(., 'Xem tất cả sự kiện')]");

    // Empty states (MyEvents)
    private final By emptyNoEventsTitle = By.xpath("//h3[normalize-space()='Chưa có sự kiện nào']");
    private final By emptyNoMatchTitle = By.xpath("//h3[normalize-space()='Không tìm thấy sự kiện phù hợp']");
    private final By emptyStateText = By.cssSelector("div[class*='emptyState'] p");

    public StaffDashboardPage(WebDriver driver) {
        super(driver);
    }

    public StaffDashboardPage open() {
        open(ConfigurationManager.getBaseUrl() + "/staff");
        return waitUntilLoaded();
    }

    public StaffDashboardPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitForVisibility(listHeading);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingSubtitle).isEmpty());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public String getListSubtitle() {
        return getText(listSubtitle);
    }

    public int getAssignedEventsCount() {
        return findElementsInstant(assignedEventCards).size();
    }

    public String getFirstEventCardText() {
        List<WebElement> cards = driver.findElements(assignedEventCards);
        if (cards.isEmpty()) {
            return "";
        }
        highlightElement(cards.get(0));
        return cards.get(0).getText().trim();
    }

    public void clickFirstAssignedEvent() {
        List<WebElement> links = driver.findElements(eventDetailLinks);
        if (!links.isEmpty()) {
            WebElement firstLink = links.get(0);
            highlightElement(firstLink);
            firstLink.click();
            waitInstant(Duration.ofSeconds(10), d -> d.getCurrentUrl().contains("/staff/events/"));
            new StaffEventTicketsPage(driver).waitUntilLoaded();
            delay();
        }
    }

    public void clickFirstManageTickets() {
        clickFirstAssignedEvent();
    }

    public void enterSearch(String keyword) {
        type(searchInput, keyword);
    }

    public void clearSearch() {
        if (isDisplayed(clearSearchButton)) {
            click(clearSearchButton);
        }
    }

    public void filterStatusAll() {
        click(tabAll);
    }

    public void filterStatusOngoing() {
        click(tabOngoing);
    }

    public void filterStatusUpcoming() {
        click(tabApproved);
    }

    public void filterStatusCompleted() {
        click(tabCompleted);
    }

    public boolean isStatusTabActive(String tabText) {
        By tab = By.xpath("//button[contains(normalize-space(), '" + tabText + "')]");
        String cls = waitForVisibility(tab).getAttribute("class");
        return cls != null && cls.contains("Active");
    }

    public void selectDateAll() {
        click(dateAllButton);
    }

    public void selectDateToday() {
        click(dateTodayButton);
    }

    public void setCustomDate(String yyyyMmDd) {
        WebElement input = waitForVisibility(customDateInput);
        highlightElement(input);
        ((JavascriptExecutor) driver).executeScript(
                "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                "setter.call(arguments[0], arguments[1]);" +
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                input, yyyyMmDd);
        delay();
    }

    public boolean isResetFilterButtonDisplayed() {
        return isDisplayed(resetFilterButton);
    }

    public void clickResetFilters() {
        click(resetFilterButton);
    }

    public boolean isEmptyNoEventsDisplayed() {
        return isDisplayed(emptyNoEventsTitle);
    }

    public boolean isEmptyNoMatchDisplayed() {
        return isDisplayed(emptyNoMatchTitle);
    }

    public String getEmptyStateDescription() {
        return getText(emptyStateText);
    }
}
