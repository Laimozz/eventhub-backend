package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.utils.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Màn hình "Chọn loại vé tham dự" - /customer/events/{eventId}/book (SelectTicketsPage.tsx). */
public class SelectTicketsPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(normalize-space(), 'Chọn loại vé tham dự')]");
    private final By ticketTypeCards = By.xpath("//article[.//button[starts-with(@aria-label, 'Tăng ')]]");
    private final By totalAmount = By.xpath("//div[contains(@class, 'total')][.//span[contains(., 'Tổng tiền tạm tính')]]/strong");
    private final By continueButton = By.xpath("//button[starts-with(normalize-space(), 'Tiếp tục') or contains(., 'Đang giữ vé')]");
    private final By emptySelectionMessage = By.xpath("//p[contains(., 'Bạn chưa chọn vé. Vui lòng chọn ít nhất một vé để tiếp tục.')]");
    private final By submitError = By.cssSelector("section [role='alert']");

    public SelectTicketsPage(WebDriver driver) {
        super(driver);
    }

    public SelectTicketsPage open(int eventId) {
        open(ConfigurationManager.getBaseUrl() + "/customer/events/" + eventId + "/book");
        return waitUntilLoaded();
    }

    public SelectTicketsPage openRaw(int eventId) {
        open(ConfigurationManager.getBaseUrl() + "/customer/events/" + eventId + "/book");
        return this;
    }

    public String waitForLoadError() {
        By alert = By.cssSelector("[role='alert']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(alert)).getText().trim();
    }

    public SelectTicketsPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitForVisibility(continueButton);
        return this;
    }

    private By increaseButton(String ticketType) {
        return By.cssSelector("button[aria-label='Tăng " + ticketType + "']");
    }

    private By quantityOutput(String ticketType) {
        return By.cssSelector("output[aria-label='Số vé " + ticketType + "']");
    }

    private By availabilityBadge(String ticketType) {
        return By.xpath("//article[.//h3[normalize-space()='" + ticketType + "']]//span[contains(@class, 'badge')]");
    }

    private By summaryRow(String ticketType) {
        return By.xpath("//section[.//h2[contains(., 'Tóm tắt đơn hàng tạm tính')]]"
                + "//div[contains(@class, 'row')][span[contains(normalize-space(), '× " + ticketType + "')]]");
    }

    /** Nhấn '+' tối đa {@code times} lần, dừng khi nút bị vô hiệu hóa. Trả về số lần nhấn thành công. */
    public int increase(String ticketType, int times) {
        int clicks = 0;
        for (int i = 0; i < times; i++) {
            WebElement button = waitForVisibility(increaseButton(ticketType));
            if (!button.isEnabled()) {
                break;
            }
            ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", button);
            highlightElement(button);
            int before = getQuantity(ticketType);
            try {
                button.click();
            } catch (org.openqa.selenium.WebDriverException e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
            }
            wait.until(d -> getQuantity(ticketType) == before + 1);
            clicks++;
        }
        delay();
        return clicks;
    }

    /** Nhấn '+' nhanh (không delay quan sát) - dùng cho kịch bản cần chọn nhiều vé. */
    public int increaseQuickly(String ticketType, int times) {
        WebElement button = waitForVisibility(increaseButton(ticketType));
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", button);
        int startQty = getQuantity(ticketType);
        int targetQty = startQty + times;
        int attempts = 0;
        int maxAttempts = times + 20;
        while (getQuantity(ticketType) < targetQty && button.isEnabled() && attempts < maxAttempts) {
            int before = getQuantity(ticketType);
            try {
                button.click();
            } catch (org.openqa.selenium.WebDriverException e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
            }
            attempts++;
            wait.until(d -> getQuantity(ticketType) > before || !button.isEnabled());
        }
        delay();
        return getQuantity(ticketType) - startQty;
    }

    public boolean isIncreaseEnabled(String ticketType) {
        WebElement button = waitForVisibility(increaseButton(ticketType));
        highlightElement(button);
        return button.isEnabled();
    }

    public int getQuantity(String ticketType) {
        return Integer.parseInt(driver.findElement(quantityOutput(ticketType)).getText().trim());
    }

    public String getAvailabilityBadge(String ticketType) {
        return getText(availabilityBadge(ticketType));
    }

    public List<String> getTicketTypeNames() {
        return driver.findElements(ticketTypeCards).stream()
                .map(card -> card.findElement(By.tagName("h3")).getText().trim())
                .toList();
    }

    /** Thành tiền của dòng "n × Loại vé" trong tóm tắt đơn hàng (VND). */
    public long getSummaryRowAmount(String ticketType) {
        return Money.parse(waitForVisibility(summaryRow(ticketType)).findElement(By.tagName("strong")).getText());
    }

    public String getSummaryRowLabel(String ticketType) {
        return waitForVisibility(summaryRow(ticketType)).findElement(By.tagName("span")).getText().trim();
    }

    public long getTotalAmount() {
        return Money.parse(getText(totalAmount));
    }

    public String getContinueButtonText() {
        return getText(continueButton);
    }

    public boolean isContinueEnabled() {
        WebElement button = waitForVisibility(continueButton);
        highlightElement(button);
        return button.isEnabled();
    }

    public boolean isEmptySelectionMessageDisplayed() {
        return isDisplayed(emptySelectionMessage);
    }

    public void clickContinue() {
        click(continueButton);
    }

    /** Thông báo lỗi khi giữ vé thất bại (ví dụ hết vé), chờ tối đa explicit wait. */
    public String waitForSubmitError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(submitError)).getText().trim();
    }

    public void waitForAvailabilityBadge(String ticketType, String expectedText) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(availabilityBadge(ticketType), expectedText));
    }
}
