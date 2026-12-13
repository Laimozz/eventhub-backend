package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Lịch sử đặt vé & Booking của tôi (/customer/booking-cua-toi).
 */
public class BookingHistoryPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(text(), 'Lịch sử đặt vé') or contains(text(), 'Booking của tôi')]");
    private final By loadingIndicator = By.xpath("//p[contains(text(), 'Đang tải thông tin')]");
    private final By totalSummary = By.xpath("//p[contains(., 'booking · Sắp xếp từ mới nhất')]");
    private final By bookingCards = By.cssSelector("article[class*='bookingCard']");
    private final By detailLinks = By.xpath("//a[contains(text(), 'Xem chi tiết booking')]");

    // Empty state
    private final By emptyHeading = By.xpath("//h2[normalize-space()='Bạn chưa có booking nào']");
    private final By exploreEventsLink = By.xpath("//div[contains(@class, 'empty')]//a[contains(., 'Khám phá sự kiện')]");

    // Pagination
    private final By paginationNav = By.cssSelector("nav[aria-label='Phân trang']");
    private final By paginationStatus = By.cssSelector("nav[aria-label='Phân trang'] span");
    private final By prevPageButton = By.xpath("//nav[@aria-label='Phân trang']//button[normalize-space()='Trang trước']");
    private final By nextPageButton = By.xpath("//nav[@aria-label='Phân trang']//button[normalize-space()='Trang sau']");

    public BookingHistoryPage(WebDriver driver) {
        super(driver);
    }

    public BookingHistoryPage open() {
        open(ConfigurationManager.getBaseUrl() + "/customer/booking-cua-toi");
        waitUntilLoaded();
        return this;
    }

    public BookingHistoryPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingIndicator).isEmpty()
                && (!d.findElements(totalSummary).isEmpty() || !d.findElements(emptyHeading).isEmpty()));
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public String getTotalSummaryText() {
        return getText(totalSummary);
    }

    public int getBookingCount() {
        return findElementsInstant(bookingCards).size();
    }

    public String getFirstBookingCardText() {
        List<WebElement> cards = driver.findElements(bookingCards);
        if (cards.isEmpty()) {
            return "";
        }
        highlightElement(cards.get(0));
        return cards.get(0).getText().trim();
    }

    public void clickFirstBookingDetail() {
        List<WebElement> links = driver.findElements(detailLinks);
        if (!links.isEmpty()) {
            WebElement firstLink = links.get(0);
            highlightElement(firstLink);
            firstLink.click();
            delay();
        }
    }

    public void clickBookingDetailById(int bookingId) {
        By link = By.cssSelector("a[href='/customer/bookings/" + bookingId + "']");
        click(link);
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(emptyHeading);
    }

    public boolean isExploreEventsLinkDisplayed() {
        return isDisplayed(exploreEventsLink);
    }

    public void clickExploreEvents() {
        click(exploreEventsLink);
    }

    public boolean isPaginationDisplayed() {
        return isDisplayed(paginationNav);
    }

    public String getPaginationText() {
        return getText(paginationStatus);
    }

    public boolean isPrevPageEnabled() {
        return driver.findElement(prevPageButton).isEnabled();
    }

    public boolean isNextPageEnabled() {
        return driver.findElement(nextPageButton).isEnabled();
    }

    public void clickNextPage() {
        String current = getPaginationText();
        click(nextPageButton);
        waitForPageChange(current);
    }

    public void clickPrevPage() {
        String current = getPaginationText();
        click(prevPageButton);
        waitForPageChange(current);
    }

    private void waitForPageChange(String previousPaginationText) {
        waitInstant(Duration.ofSeconds(15), d -> {
            if (!d.findElements(loadingIndicator).isEmpty()) {
                return false;
            }
            List<WebElement> spans = d.findElements(paginationStatus);
            return !spans.isEmpty() && !spans.get(0).getText().trim().equals(previousPaginationText);
        });
    }
}
