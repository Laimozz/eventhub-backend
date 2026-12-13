package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Sự kiện chờ phê duyệt của Admin (/admin/events/pending - PendingEventsPage.tsx).
 */
public class AdminPendingEventsPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[normalize-space()='Sự kiện chờ phê duyệt']");
    private final By loadingState = By.xpath("//*[contains(., 'Đang tải')]");
    private final By tableRows = By.cssSelector("table tbody tr");
    private final By eventLinks = By.cssSelector("table tbody tr td:first-child a");
    private final By emptyMessage = By.cssSelector("p[class*='empty']");
    private final By noticeStatus = By.cssSelector("p[role='status']");

    public AdminPendingEventsPage(WebDriver driver) {
        super(driver);
    }

    public AdminPendingEventsPage open() {
        super.open(ConfigurationManager.getBaseUrl() + "/admin/events/pending");
        return waitUntilLoaded();
    }

    public AdminPendingEventsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitInstant(Duration.ofSeconds(15), d -> !d.findElements(tableRows).isEmpty()
                || !d.findElements(emptyMessage).isEmpty()
                || d.findElements(loadingState).isEmpty());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getPendingEventsCount() {
        return findElementsInstant(tableRows).size();
    }

    public void openEventReviewById(int eventId) {
        By link = By.cssSelector("a[href='/admin/events/pending/" + eventId + "']");
        click(link);
    }

    public void clickFirstPendingEvent() {
        List<WebElement> links = findElementsInstant(eventLinks);
        if (!links.isEmpty()) {
            WebElement first = links.get(0);
            highlightElement(first);
            first.click();
        }
    }

    public boolean hasEmptyMessage() {
        return !findElementsInstant(emptyMessage).isEmpty() && findElementsInstant(emptyMessage).get(0).isDisplayed();
    }

    public String getEmptyMessageText() {
        return getText(emptyMessage).trim();
    }

    public boolean waitForNotice() {
        return Boolean.TRUE.equals(waitInstant(Duration.ofSeconds(10), d -> !d.findElements(noticeStatus).isEmpty()));
    }

    public String getNoticeText() {
        return getText(noticeStatus).trim();
    }
}
