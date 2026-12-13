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
 * Page Object cho trang Chi tiết sự kiện & Soát vé của Staff (/staff/events/:eventId).
 */
public class StaffEventTicketsPage extends BasePage {

    private final By eventTitle = By.tagName("h1");
    private final By eventHeroCard = By.cssSelector("div[class*='eventHeroCard']");
    private final By backToListLink = By.xpath("//a[contains(., 'Quay lại danh sách')]");
    private final By errorAlert = By.cssSelector("div[class*='alertError']");

    // KPI Cards (TicketStatsCard)
    private final By kpiTotalTickets = By.xpath("//span[normalize-space()='Tổng vé phát hành']");
    private final By kpiCheckedIn = By.xpath("//*[contains(text(), 'Đã check-in')]");
    private final By kpiRemaining = By.xpath("//*[contains(text(), 'Chưa check-in')]");
    private final By kpiCheckInRate = By.xpath("//span[normalize-space()='Tỷ lệ vào cổng']");

    // Ticket search & filters
    private final By searchTicketInput = By.cssSelector("input[placeholder*='mã vé'], input[placeholder*='Tìm kiếm']");
    private final By ticketRows = By.cssSelector("table tbody tr, article[class*='ticket'], div[class*='ticketCard']");
    private final By filterCheckedInBtn = By.xpath("//button[contains(., 'Đã check-in')]");
    private final By filterUncheckedInBtn = By.xpath("//button[contains(., 'Chưa check-in')]");
    private final By filterAllBtn = By.xpath("//button[contains(., 'Tất cả')]");

    public StaffEventTicketsPage(WebDriver driver) {
        super(driver);
    }

    public StaffEventTicketsPage openByEventId(int eventId) {
        open(ConfigurationManager.getBaseUrl() + "/staff/events/" + eventId);
        return this;
    }

    public StaffEventTicketsPage waitUntilLoaded() {
        waitForVisibility(eventHeroCard);
        waitForVisibility(kpiTotalTickets);
        return this;
    }

    public String waitForErrorAlert() {
        WebElement alert = new WebDriverWait(driver, Duration.ofSeconds(15), Duration.ofMillis(200))
                .until(ExpectedConditions.visibilityOfElementLocated(errorAlert));
        highlightElement(alert);
        return alert.getText().trim();
    }

    public boolean isLoaded() {
        return isDisplayed(eventTitle);
    }

    public boolean isEventHeroDisplayed() {
        return isDisplayed(eventHeroCard);
    }

    public String getEventHeroText() {
        return getText(eventHeroCard);
    }

    public String getEventTitle() {
        return getText(eventTitle);
    }

    public boolean isAllFourKpiCardsDisplayed() {
        return isDisplayed(kpiTotalTickets)
                && isDisplayed(kpiCheckedIn)
                && isDisplayed(kpiRemaining)
                && isDisplayed(kpiCheckInRate);
    }

    public void clickBackToList() {
        click(backToListLink);
    }

    public int getTicketListCount() {
        List<WebElement> rows = driver.findElements(ticketRows);
        return rows.size();
    }

    public void searchTicket(String query) {
        if (isDisplayed(searchTicketInput)) {
            type(searchTicketInput, query);
        }
    }

    public void filterByCheckedIn() {
        click(filterCheckedInBtn);
    }

    public void filterByUncheckedIn() {
        click(filterUncheckedInBtn);
    }

    public void filterByAll() {
        click(filterAllBtn);
    }

    public boolean isKpiDisplayed() {
        return isDisplayed(kpiCheckedIn) && isDisplayed(kpiRemaining);
    }
}
