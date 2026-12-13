package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Quản lý Booking của Ban tổ chức (/organizer/bookings - OrganizerBookingsPage.tsx).
 */
public class OrganizerBookingsPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[normalize-space()='Quản lý Booking']");
    private final By loadingRow = By.xpath("//td[contains(., 'Đang tải danh sách đơn đặt vé')]");
    private final By refreshLoadingText = By.xpath("//button[contains(., 'Đang tải…')]");
    private final By kpiCards = By.cssSelector("div[class*='kpiCard']");
    private final By totalFoundText = By.xpath("//div[contains(@class, 'tableInfoRow')]//span[contains(., 'Tìm thấy')]");
    private final By tableHeaders = By.cssSelector("table[class*='table'] thead th");
    private final By bookingRows = By.xpath("//table[contains(@class, 'table')]/tbody/tr[count(td) = 8]");
    private final By emptyRowMessage = By.xpath("//td[contains(., 'Không có đơn đặt vé nào phù hợp')]");
    private final By detailButtons = By.xpath("//table[contains(@class, 'table')]/tbody//button[contains(., 'Chi tiết')]");

    // Filters
    private final By searchInput = By.cssSelector("input[placeholder*='Tìm theo mã #ID']");
    private final By eventFilterSelect = By.cssSelector("select[aria-label='Chọn sự kiện lọc']");
    private final By dateInputs = By.cssSelector("input[type='date']");
    private final By resetFilterButton = By.xpath("//button[normalize-space()='Xóa bộ lọc']");

    // Pagination
    private final By paginationInfo = By.xpath("//div[contains(@class, 'tableInfoRow')]//span[contains(., 'Trang')]");
    private final By prevPageButton = By.xpath("//button[contains(., 'Trước')]");
    private final By nextPageButton = By.xpath("//button[contains(., 'Sau')]");

    // Detail Modal
    private final By modalContent = By.cssSelector("div[class*='modalContent']");
    private final By modalTitle = By.xpath("//div[contains(@class, 'modalContent')]//h2[normalize-space()='Chi tiết Đơn đặt vé']");
    private final By modalLoading = By.xpath("//p[contains(., 'Đang tải dữ liệu chi tiết đơn hàng')]");
    private final By modalCloseButton = By.cssSelector("div[class*='modalContent'] button[aria-label='Đóng']");

    public OrganizerBookingsPage(WebDriver driver) {
        super(driver);
    }

    public OrganizerBookingsPage open() {
        open(ConfigurationManager.getBaseUrl() + "/organizer/bookings");
        return waitUntilLoaded();
    }

    public OrganizerBookingsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingRow).isEmpty()
                && d.findElements(refreshLoadingText).isEmpty()
                && !d.findElements(totalFoundText).isEmpty());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getKpiCardCount() {
        return findElementsInstant(kpiCards).size();
    }

    public String getTotalFoundText() {
        return getText(totalFoundText);
    }

    public List<String> getTableHeaderTexts() {
        return findElementsInstant(tableHeaders).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public int getBookingRowCount() {
        return findElementsInstant(bookingRows).size();
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(emptyRowMessage);
    }

    public void selectFirstEventOption() {
        WebElement sel = waitForVisibility(eventFilterSelect);
        waitInstant(Duration.ofSeconds(10), d -> new Select(sel).getOptions().size() > 1);
        highlightElement(sel);
        new Select(sel).selectByIndex(1);
        waitUntilLoaded();
    }

    public void filterByStatusLabel(String label) {
        By btn = By.xpath("//div[contains(@class, 'statusTabs')]//button[normalize-space()='" + label + "']");
        click(btn);
        waitUntilLoaded();
    }

    public void searchKeyword(String keyword) {
        WebElement input = waitForVisibility(searchInput);
        highlightElement(input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.clear();
        if (keyword != null) {
            input.sendKeys(keyword);
        }
        input.sendKeys(Keys.ENTER);
        waitUntilLoaded();
    }

    public void setDateRange(String fromYmd, String toYmd) {
        List<WebElement> inputs = findElementsInstant(dateInputs);
        if (inputs.size() >= 2) {
            setDateInput(inputs.get(0), fromYmd);
            setDateInput(inputs.get(1), toYmd);
            waitUntilLoaded();
        }
    }

    private void setDateInput(WebElement el, String ymd) {
        highlightElement(el);
        ((JavascriptExecutor) driver).executeScript(
                "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                "setter.call(arguments[0], arguments[1]);" +
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                el, ymd);
    }

    public boolean isResetFilterButtonDisplayed() {
        return isDisplayed(resetFilterButton);
    }

    public void clickResetFilters() {
        click(resetFilterButton);
        waitUntilLoaded();
    }

    public void clickFirstBookingDetail() {
        List<WebElement> buttons = findElementsInstant(detailButtons);
        if (!buttons.isEmpty()) {
            WebElement first = buttons.get(0);
            highlightElement(first);
            first.click();
            waitForVisibility(modalTitle);
            waitInstant(Duration.ofSeconds(15), d -> d.findElements(modalLoading).isEmpty());
        }
    }

    public boolean isDetailModalDisplayed() {
        return isDisplayed(modalContent);
    }

    public String getDetailModalText() {
        return getText(modalContent);
    }

    public void closeDetailModal() {
        click(modalCloseButton);
        waitForInvisibility(modalContent);
    }

    public boolean isPaginationDisplayed() {
        return isDisplayed(paginationInfo);
    }

    public String getPaginationText() {
        return getText(paginationInfo);
    }

    public boolean isPrevPageEnabled() {
        return waitForVisibility(prevPageButton).isEnabled();
    }

    public boolean isNextPageEnabled() {
        return waitForVisibility(nextPageButton).isEnabled();
    }

    public void clickNextPage() {
        String current = getPaginationText();
        click(nextPageButton);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(refreshLoadingText).isEmpty()
                && !getPaginationText().equals(current));
    }

    public void clickPrevPage() {
        String current = getPaginationText();
        click(prevPageButton);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(refreshLoadingText).isEmpty()
                && !getPaginationText().equals(current));
    }
}

