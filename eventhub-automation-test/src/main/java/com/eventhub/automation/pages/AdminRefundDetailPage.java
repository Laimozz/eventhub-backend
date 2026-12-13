package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object cho trang Chi tiết hoàn tiền sự kiện đã hủy (/admin/refunds/{eventId} - RefundDetailPage.tsx + RefundManagement.tsx).
 */
public class AdminRefundDetailPage extends BasePage {

    private final By headingTitle = By.tagName("h1");
    private final By sectionHeading = By.xpath("//h2[normalize-space()='Hoàn tiền cho sự kiện']");
    private final By tableRows = By.cssSelector("table tbody tr");
    private final By emptyTransactionsMsg = By.xpath("//p[contains(., 'Chưa có hồ sơ hoàn tiền')]");

    // RefundEditor dialog controls
    private final By dialogTitle = By.xpath("//h2[contains(., 'Hoàn giao dịch #')]");
    private final By dialogRefundBtn = By.xpath("//button[normalize-space()='Hoàn tiền']");
    private final By dialogConfirmRefundBtn = By.xpath("//button[normalize-space()='Xác nhận hoàn tiền']");
    private final By dialogNotice = By.cssSelector("p[role='status']");
    private final By dialogCloseBtn = By.xpath("//button[normalize-space()='Đóng']");

    public AdminRefundDetailPage(WebDriver driver) {
        super(driver);
    }

    public AdminRefundDetailPage open(int eventId) {
        super.open(ConfigurationManager.getBaseUrl() + "/admin/refunds/" + eventId);
        return waitUntilLoaded();
    }

    public AdminRefundDetailPage waitUntilLoaded() {
        waitForVisibility(headingTitle);
        waitForVisibility(sectionHeading);
        waitInstant(Duration.ofSeconds(15), d -> !d.findElements(tableRows).isEmpty()
                || !d.findElements(emptyTransactionsMsg).isEmpty());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(headingTitle) && isDisplayed(sectionHeading);
    }

    public int getTransactionRowCount() {
        return findElementsInstant(tableRows).size();
    }

    public boolean isEmptyTransactionsDisplayed() {
        return !findElementsInstant(emptyTransactionsMsg).isEmpty()
                && findElementsInstant(emptyTransactionsMsg).get(0).isDisplayed();
    }

    public String getEmptyTransactionsText() {
        return getText(emptyTransactionsMsg).trim();
    }

    public void openTransactionDetail(int paymentId) {
        By detailBtn = By.xpath("//table/tbody/tr[.//small[contains(., 'Payment #" + paymentId + "')]]//button[normalize-space()='Chi tiết']");
        click(detailBtn);
        waitForVisibility(dialogTitle);
        waitInstant(Duration.ofSeconds(10), d -> !d.findElements(dialogCloseBtn).isEmpty());
    }

    public boolean isRefundActionButtonDisplayed() {
        return !findElementsInstant(dialogRefundBtn).isEmpty() && findElementsInstant(dialogRefundBtn).get(0).isDisplayed();
    }

    public void clickRefundAndConfirm() {
        click(dialogRefundBtn);
        waitForVisibility(dialogConfirmRefundBtn);
        click(dialogConfirmRefundBtn);
        waitInstant(Duration.ofSeconds(15), d -> !d.findElements(dialogNotice).isEmpty());
    }

    public String getDialogNoticeText() {
        return getText(dialogNotice).trim();
    }

    public String getTransactionStatusText(int paymentId) {
        By row = By.xpath("//table/tbody/tr[.//small[contains(., 'Payment #" + paymentId + "')]]");
        return getText(row).trim();
    }

    public void closeDialog() {
        click(dialogCloseBtn);
        waitInstant(Duration.ofSeconds(8), d -> d.findElements(dialogTitle).isEmpty());
    }
}
