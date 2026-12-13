package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Chi tiết booking (/customer/bookings/:bookingId).
 */
public class BookingDetailPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(text(), 'Chi tiết booking')]");
    private final By bookingDateSubtitle = By.xpath("//div[contains(@class, 'heading')]//p[contains(text(), 'Ngày đặt:')]");
    private final By totalAmount = By.cssSelector("div[class*='total'] strong");
    private final By bookingStatusBadge = By.xpath("//div[contains(@class, 'actions')]/span[contains(@class, 'badge')]");
    private final By qrButton = By.xpath("//a[contains(., 'Xem vé điện tử / QR') or contains(., 'Xem vé QR')]");
    private final By continuePaymentLink = By.xpath("//a[normalize-space()='Tiếp tục thanh toán']");
    private final By linkBackToEvent = By.xpath("//a[contains(text(), 'Xem sự kiện')]");
    private final By backToHistoryLink = By.xpath("//a[contains(., 'Lịch sử booking')]");
    private final By printButton = By.xpath("//button[contains(., 'In thông tin')]");

    // Event & Tickets & Payment sections
    private final By eventSummaryCard = By.cssSelector("article[class*='eventCard']");
    private final By ticketTableHeaders = By.cssSelector("table[class*='table'] thead th");
    private final By ticketTableRows = By.cssSelector("table[class*='table'] tbody tr");
    private final By paymentSectionHeading = By.xpath("//section//h2[normalize-space()='Thông tin thanh toán']");
    private final By paymentSection = By.xpath("//section[.//h2[normalize-space()='Thông tin thanh toán']]");

    // Free booking success banner
    private final By freeBookingSuccessTitle = By.xpath("//div[contains(@class, 'successHero')]/h1[normalize-space()='Đặt vé thành công!']");
    private final By freeBookingSuccessMessage = By.xpath("//div[contains(@class, 'successHero')]/p");

    // Error / Unauthorized state (LoadState)
    private final By errorContainer = By.cssSelector("div[role='alert']");
    private final By errorTitle = By.cssSelector("div[role='alert'] h2");
    private final By errorMessage = By.cssSelector("div[role='alert'] p");

    public BookingDetailPage(WebDriver driver) {
        super(driver);
    }

    public BookingDetailPage openById(int bookingId) {
        open(ConfigurationManager.getBaseUrl() + "/customer/bookings/" + bookingId);
        return this;
    }

    public BookingDetailPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitForVisibility(bookingStatusBadge);
        return this;
    }

    public String waitForErrorState() {
        WebElement alert = new WebDriverWait(driver, Duration.ofSeconds(15), Duration.ofMillis(200))
                .until(ExpectedConditions.visibilityOfElementLocated(errorContainer));
        highlightElement(alert);
        return alert.getText().trim();
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public String getBookingTitle() {
        return getText(pageTitle);
    }

    public String getBookingDateText() {
        return getText(bookingDateSubtitle);
    }

    public String getTotalAmount() {
        return getText(totalAmount);
    }

    public String getBookingStatusText() {
        return getText(bookingStatusBadge);
    }

    public boolean isQrButtonAvailable() {
        return isDisplayed(qrButton);
    }

    public void clickQrButton() {
        click(qrButton);
    }

    public boolean isContinuePaymentLinkDisplayed() {
        return isDisplayed(continuePaymentLink);
    }

    public boolean isEventSummaryDisplayed() {
        return isDisplayed(eventSummaryCard);
    }

    public List<String> getTicketTableHeaders() {
        return driver.findElements(ticketTableHeaders).stream()
                .map(el -> el.getText().trim().toUpperCase())
                .toList();
    }

    public int getTicketRowCount() {
        return driver.findElements(ticketTableRows).size();
    }

    public boolean isPaymentSectionDisplayed() {
        return isDisplayed(paymentSectionHeading);
    }

    public String getPaymentSectionText() {
        return getText(paymentSection);
    }

    public boolean isPrintButtonDisplayed() {
        return isDisplayed(printButton);
    }

    /**
     * Chặn hộp thoại in thật của trình duyệt bằng stub window.print, nhấn nút "In thông tin"
     * và trả về true nếu window.print() được kích hoạt đúng.
     */
    public boolean clickPrintAndVerifyTriggered() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.__ehPrintCalled = false; window.print = function() { window.__ehPrintCalled = true; };");
        click(printButton);
        return Boolean.TRUE.equals(js.executeScript("return window.__ehPrintCalled === true;"));
    }

    public void clickBackToEvent() {
        click(linkBackToEvent);
    }

    public void clickBackToHistory() {
        click(backToHistoryLink);
    }

    public boolean isFreeBookingSuccessDisplayed() {
        return isDisplayed(freeBookingSuccessTitle);
    }

    public String getFreeBookingSuccessMessage() {
        return getText(freeBookingSuccessMessage);
    }

    public String getErrorTitle() {
        return getText(errorTitle);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }
}
