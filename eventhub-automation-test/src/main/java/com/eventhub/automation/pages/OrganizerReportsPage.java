package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Báo cáo & Thống kê của Ban tổ chức (/organizer/reports - OrganizerReportsPage.tsx).
 */
public class OrganizerReportsPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(., 'Báo cáo') and contains(., 'Thống kê')]");
    private final By loadingSpinnerText = By.xpath("//p[contains(., 'Đang tính toán và tải dữ liệu báo cáo')]");
    private final By refreshingButtonText = By.xpath("//button[contains(., 'Đang cập nhật…')]");
    private final By kpiCards = By.cssSelector("div[class*='kpiCard']");
    private final By eventSelect = By.cssSelector("select[aria-label='Chọn sự kiện lọc']");
    private final By activeTimeRangeBtn = By.cssSelector("button[class*='timeRangeBtn'][class*='active']");
    private final By customDateInputs = By.cssSelector("div[class*='customDateRow'] input[type='date']");
    private final By btnExportCsv = By.xpath("//button[contains(., 'Xuất file CSV')]");

    // 4 KPI main values
    private final By totalRevenueValue = By.xpath("//div[contains(@class,'kpiCard')][.//span[normalize-space()='Tổng doanh thu']]//div[contains(@class,'kpiMainValue')]");
    private final By ticketsSoldValue = By.xpath("//div[contains(@class,'kpiCard')][.//span[normalize-space()='Vé đã bán / Mở bán']]//div[contains(@class,'kpiMainValue')]");
    private final By totalOrdersValue = By.xpath("//div[contains(@class,'kpiCard')][.//span[normalize-space()='Đơn hàng thành công']]//div[contains(@class,'kpiMainValue')]");
    private final By checkinValue = By.xpath("//div[contains(@class,'kpiCard')][.//span[normalize-space()='Lượt Check-in thực tế']]//div[contains(@class,'kpiMainValue')]");

    public OrganizerReportsPage(WebDriver driver) {
        super(driver);
    }

    public OrganizerReportsPage open() {
        open(ConfigurationManager.getBaseUrl() + "/organizer/reports");
        return waitUntilLoaded();
    }

    public OrganizerReportsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingSpinnerText).isEmpty()
                && d.findElements(refreshingButtonText).isEmpty()
                && d.findElements(kpiCards).size() >= 4);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getKpiCardCount() {
        return findElementsInstant(kpiCards).size();
    }

    public String getActiveTimeRangeLabel() {
        return waitForVisibility(activeTimeRangeBtn).getText().trim();
    }

    public int getEventFilterOptionCount() {
        WebElement sel = waitForVisibility(eventSelect);
        waitInstant(Duration.ofSeconds(10), d -> new Select(sel).getOptions().size() > 1);
        return new Select(sel).getOptions().size();
    }

    public String selectFirstEventOption() {
        WebElement sel = waitForVisibility(eventSelect);
        waitInstant(Duration.ofSeconds(10), d -> new Select(sel).getOptions().size() > 1);
        highlightElement(sel);
        Select dropdown = new Select(sel);
        dropdown.selectByIndex(1);
        waitUntilLoaded();
        return dropdown.getFirstSelectedOption().getText().trim();
    }

    public void clickTimeRange(String label) {
        By btn = By.xpath("//button[contains(@class,'timeRangeBtn') and normalize-space()='" + label + "']");
        click(btn);
        waitUntilLoaded();
    }

    public void setCustomDateRange(String fromYmd, String toYmd) {
        By customBtn = By.xpath("//button[contains(@class,'timeRangeBtn') and normalize-space()='Tùy chọn ngày']");
        click(customBtn);
        waitInstant(Duration.ofSeconds(8), d -> d.findElements(customDateInputs).size() >= 2);
        List<WebElement> inputs = findElementsInstant(customDateInputs);
        setDateInput(inputs.get(0), fromYmd);
        setDateInput(inputs.get(1), toYmd);
        waitUntilLoaded();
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

    public String getTotalRevenueText() {
        return getText(totalRevenueValue).trim();
    }

    public String getTicketsSoldText() {
        return getText(ticketsSoldValue).trim();
    }

    public String getTotalOrdersText() {
        return getText(totalOrdersValue).trim();
    }

    public String getCheckinText() {
        return getText(checkinValue).trim();
    }

    public boolean isExportCsvButtonEnabled() {
        return waitForVisibility(btnExportCsv).isEnabled();
    }
}
