package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object cho trang Chi tiết thẩm định sự kiện của Admin (/admin/events/pending/{id} - EventReviewDetailPage.tsx).
 */
public class AdminEventReviewPage extends BasePage {

    private final By eventName = By.tagName("h1");
    private final By eventInfoHeading = By.xpath("//h2[normalize-space()='Thông tin sự kiện']");
    private final By ticketTypesHeading = By.xpath("//h2[contains(., 'Loại vé')]");
    private final By guestsHeading = By.xpath("//h2[normalize-space()='Khách mời']");
    private final By btnApprove = By.xpath("//button[normalize-space()='Duyệt sự kiện']");
    private final By btnReject = By.xpath("//button[normalize-space()='Từ chối']");

    // Dialog controls
    private final By approveDialogTitle = By.xpath("//h2[normalize-space()='Xác nhận duyệt sự kiện']");
    private final By rejectDialogTitle = By.xpath("//h2[normalize-space()='Từ chối sự kiện']");
    private final By rejectReasonTextarea = By.cssSelector("textarea[name='reason']");
    private final By btnConfirmApprove = By.xpath("//button[normalize-space()='Xác nhận duyệt']");
    private final By btnConfirmReject = By.xpath("//button[normalize-space()='Xác nhận từ chối']");
    private final By btnCancelDialog = By.xpath("//button[normalize-space()='Hủy bỏ']");
    private final By errorAlert = By.cssSelector("p[role='alert']");
    private final By btnReloadProfile = By.xpath("//button[normalize-space()='Tải lại hồ sơ']");
    private final By ticketRows = By.cssSelector("table tbody tr");

    public AdminEventReviewPage(WebDriver driver) {
        super(driver);
    }

    public AdminEventReviewPage open(int eventId) {
        super.open(ConfigurationManager.getBaseUrl() + "/admin/events/pending/" + eventId);
        return waitUntilLoaded();
    }

    public AdminEventReviewPage waitUntilLoaded() {
        waitForVisibility(eventName);
        waitForVisibility(btnApprove);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(eventName) && isDisplayed(btnApprove) && isDisplayed(btnReject);
    }

    public boolean hasFullReviewSections() {
        return isDisplayed(eventInfoHeading) && isDisplayed(ticketTypesHeading) && isDisplayed(guestsHeading);
    }

    public int getTicketTypesCount() {
        return findElementsInstant(ticketRows).size();
    }

    public void clickApprove() {
        click(btnApprove);
        waitForVisibility(approveDialogTitle);
    }

    public boolean isConfirmApproveDialogDisplayed() {
        return !findElementsInstant(approveDialogTitle).isEmpty() && findElementsInstant(approveDialogTitle).get(0).isDisplayed();
    }

    public void clickConfirmApprove() {
        click(btnConfirmApprove);
    }

    public void clickReject() {
        click(btnReject);
        waitForVisibility(rejectReasonTextarea);
    }

    public boolean isRejectDialogDisplayed() {
        return !findElementsInstant(rejectDialogTitle).isEmpty() && findElementsInstant(rejectDialogTitle).get(0).isDisplayed();
    }

    public void enterRejectReason(String reason) {
        type(rejectReasonTextarea, reason);
    }

    public void clickConfirmReject() {
        click(btnConfirmReject);
    }

    public void clickCancelDialog() {
        click(btnCancelDialog);
        waitInstant(Duration.ofSeconds(8), d -> d.findElements(approveDialogTitle).isEmpty()
                && d.findElements(rejectDialogTitle).isEmpty());
    }

    public boolean waitForErrorAlert() {
        return Boolean.TRUE.equals(waitInstant(Duration.ofSeconds(10), d -> !d.findElements(errorAlert).isEmpty()));
    }

    public String getErrorAlertText() {
        return waitForVisibility(errorAlert).getText().trim();
    }

    public boolean isReloadProfileButtonDisplayed() {
        return !findElementsInstant(btnReloadProfile).isEmpty() && findElementsInstant(btnReloadProfile).get(0).isDisplayed();
    }
}
