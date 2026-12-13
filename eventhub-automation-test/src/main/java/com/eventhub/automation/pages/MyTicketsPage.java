package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Vé điện tử của tôi (/customer/ve-cua-toi và /customer/bookings/:bookingId/tickets).
 */
public class MyTicketsPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(text(), 'Vé điện tử của tôi')]");
    private final By loadingIndicator = By.xpath("//p[contains(text(), 'Đang tải thông tin')]");
    private final By ticketCards = By.cssSelector("article[class*='ticketCard']");
    private final By btnZoomQrList = By.xpath("//button[contains(., 'Phóng to mã QR')]");
    private final By bookingDetailLinks = By.xpath("//article[contains(@class, 'ticketCard')]//a[normalize-space()='Chi tiết booking']");

    // Tabs lọc trạng thái
    private final By tabAll = By.xpath("//div[@aria-label='Lọc vé']//button[normalize-space()='Tất cả vé']");
    private final By tabValid = By.xpath("//div[@aria-label='Lọc vé']//button[normalize-space()='Vé chưa sử dụng']");
    private final By tabUsed = By.xpath("//div[@aria-label='Lọc vé']//button[normalize-space()='Đã check-in']");

    // Empty state
    private final By emptyMessage = By.xpath("//h2[contains(text(), 'Chưa có vé trong mục này') or contains(text(), 'chưa có vé')]");
    private final By exploreEventsLink = By.xpath("//div[contains(@class, 'empty')]//a[contains(., 'Khám phá sự kiện')]");

    // QR Dialog
    private final By dialogQr = By.cssSelector("dialog[open]");
    private final By dialogQrTitle = By.cssSelector("dialog[open] #qr-title");
    private final By dialogQrSvgTitle = By.xpath("//dialog[@open]//*[local-name()='svg']/*[local-name()='title'][starts-with(normalize-space(), 'QR phóng to ')]");
    private final By btnCloseDialog = By.xpath("//dialog[@open]//button[contains(., 'Đóng')]");

    // Each scannable ticket renders <svg><title>QR vé {ticketCode}</title>...</svg>.
    private final By scannableQrCodes = By.xpath("//*[local-name()='svg']/*[local-name()='title'][starts-with(normalize-space(), 'QR vé ')]");

    public MyTicketsPage(WebDriver driver) {
        super(driver);
    }

    public MyTicketsPage open() {
        open(ConfigurationManager.getBaseUrl() + "/customer/ve-cua-toi");
        return waitUntilLoaded();
    }

    public MyTicketsPage openForBooking(int bookingId) {
        open(ConfigurationManager.getBaseUrl() + "/customer/bookings/" + bookingId + "/tickets");
        return waitUntilLoaded();
    }

    public MyTicketsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingIndicator).isEmpty()
                && (!d.findElements(ticketCards).isEmpty() || !d.findElements(emptyMessage).isEmpty()));
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getTicketCardsCount() {
        return findElementsInstant(ticketCards).size();
    }

    public String getFirstTicketCardText() {
        List<WebElement> cards = findElementsInstant(ticketCards);
        if (cards.isEmpty()) {
            return "";
        }
        highlightElement(cards.get(0));
        return cards.get(0).getText().trim();
    }

    public List<String> getAllTicketCardTexts() {
        return findElementsInstant(ticketCards).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public int getScannableQrCount() {
        return findElementsInstant(scannableQrCodes).size();
    }

    public int getZoomQrButtonsCount() {
        return findElementsInstant(btnZoomQrList).size();
    }

    public void clickZoomFirstQr() {
        List<WebElement> zoomBtns = driver.findElements(btnZoomQrList);
        if (!zoomBtns.isEmpty()) {
            WebElement btn = zoomBtns.get(0);
            highlightElement(btn);
            btn.click();
            waitForVisibility(dialogQr);
            delay();
        }
    }

    public boolean isQrDialogDisplayed() {
        return isDisplayed(dialogQr);
    }

    public String getQrDialogText() {
        return getText(dialogQr);
    }

    public String getQrDialogTitle() {
        return getText(dialogQrTitle);
    }

    public boolean isZoomedQrSvgDisplayed() {
        return !driver.findElements(dialogQrSvgTitle).isEmpty();
    }

    public void closeQrDialog() {
        click(btnCloseDialog);
        waitForInvisibility(dialogQr);
    }

    public void filterAllTickets() {
        click(tabAll);
        waitUntilLoaded();
    }

    public void filterValidTickets() {
        click(tabValid);
        waitUntilLoaded();
    }

    public void filterUsedTickets() {
        click(tabUsed);
        waitUntilLoaded();
    }

    public boolean isTabSelected(String label) {
        By tab = By.xpath("//div[@aria-label='Lọc vé']//button[normalize-space()='" + label + "']");
        return "true".equals(waitForVisibility(tab).getAttribute("aria-pressed"));
    }

    public boolean isEmptyMessageDisplayed() {
        return isDisplayed(emptyMessage);
    }

    public boolean isExploreEventsLinkDisplayed() {
        return isDisplayed(exploreEventsLink);
    }

    public void clickExploreEvents() {
        click(exploreEventsLink);
    }

    public void clickFirstBookingDetailLink() {
        List<WebElement> links = driver.findElements(bookingDetailLinks);
        if (!links.isEmpty()) {
            WebElement first = links.get(0);
            highlightElement(first);
            first.click();
            delay();
        }
    }

    /** Chờ trang vé hiển thị đúng {@code expected} mã QR có thể quét, trả về số mã QR đếm được. */
    public int waitForScannableQrCodes(int expected) {
        waitForVisibility(pageTitle);
        try {
            waitInstant(Duration.ofSeconds(ConfigurationManager.getExplicitWait()),
                    d -> d.findElements(scannableQrCodes).size() >= expected);
        } catch (org.openqa.selenium.TimeoutException ignored) {
        }
        delay();
        return findElementsInstant(scannableQrCodes).size();
    }
}
