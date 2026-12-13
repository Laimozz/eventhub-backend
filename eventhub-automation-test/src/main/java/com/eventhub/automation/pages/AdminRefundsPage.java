package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object cho trang Danh sách sự kiện đã hủy của Admin (/admin/refunds - RefundEventsPage.tsx).
 */
public class AdminRefundsPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[normalize-space()='Sự kiện đã hủy']");
    private final By tableRows = By.cssSelector("table tbody tr");
    private final By emptyMessage = By.xpath("//p[contains(., 'Chưa có sự kiện đã hủy')]");

    public AdminRefundsPage(WebDriver driver) {
        super(driver);
    }

    public AdminRefundsPage open() {
        super.open(ConfigurationManager.getBaseUrl() + "/admin/refunds");
        return waitUntilLoaded();
    }

    public AdminRefundsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitInstant(Duration.ofSeconds(15), d -> !d.findElements(tableRows).isEmpty()
                || !d.findElements(emptyMessage).isEmpty());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getCanceledEventsCount() {
        return findElementsInstant(tableRows).size();
    }

    public void openRefundDetailForEvent(int eventId) {
        By link = By.cssSelector("a[href='/admin/refunds/" + eventId + "']");
        click(link);
    }
}
