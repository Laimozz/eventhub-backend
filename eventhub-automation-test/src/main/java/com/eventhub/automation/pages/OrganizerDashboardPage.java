package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object cho trang Tổng quan (Dashboard) của Ban tổ chức (/organizer - OrganizerDashboard.tsx).
 */
public class OrganizerDashboardPage extends BasePage {

    private final By welcomeTitle = By.cssSelector("h1[class*='welcomeTitle']");
    private final By loadingBanner = By.xpath("//p[contains(., 'Đang đồng bộ dữ liệu thời gian thực')]");
    private final By monthlyRevenueChartTitle = By.xpath("//h2[normalize-space()='Doanh thu bán vé theo thời gian']");
    private final By monthlyVolumeChartTitle = By.xpath("//h3[normalize-space()='Số lượng vé bán theo tháng']");
    private final By eventPerformanceCard = By.cssSelector("div[class*='perfCard']");
    private final By checkinAlertCard = By.cssSelector("div[class*='taskItemAlert']");
    private final By timeFilterButtons = By.cssSelector("div[class*='timeFilterGroup'] button");

    public OrganizerDashboardPage(WebDriver driver) {
        super(driver);
    }

    public OrganizerDashboardPage open() {
        open(ConfigurationManager.getBaseUrl() + "/organizer");
        return waitUntilLoaded();
    }

    public OrganizerDashboardPage waitUntilLoaded() {
        waitForVisibility(welcomeTitle);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingBanner).isEmpty()
                && !d.findElements(monthlyRevenueChartTitle).isEmpty());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(welcomeTitle);
    }

    public boolean isMonthlyStatsDisplayed() {
        return isDisplayed(monthlyRevenueChartTitle) && isDisplayed(monthlyVolumeChartTitle);
    }

    public boolean isEventPerformanceDisplayed() {
        return isDisplayed(eventPerformanceCard);
    }

    public boolean isCheckinAlertDisplayed() {
        return isDisplayed(checkinAlertCard);
    }

    public int getTimeFilterCount() {
        return findElementsInstant(timeFilterButtons).size();
    }

    public void selectTimeFilter(String label) {
        By btn = By.xpath("//div[contains(@class,'timeFilterGroup')]//button[normalize-space()='" + label + "']");
        click(btn);
    }
}

