package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object cho trang Chi tiết sự kiện của Ban tổ chức (/organizer/events/:eventId).
 */
public class OrganizerEventDetailPage extends BasePage {

    private final By eventNameHeading = By.cssSelector("div[class*='heading'] h1");
    private final By statusBadge = By.cssSelector("div[class*='meta'] span[class*='badge']");
    private final By editEventButton = By.xpath("//a[contains(., 'Chỉnh sửa thông tin') or contains(., 'Chỉnh sửa và gửi duyệt lại')]");
    private final By cancelEventButton = By.xpath("//button[contains(., 'Hủy sự kiện')]");
    private final By noticeBanner = By.cssSelector("p[role='status']");
    private final By descriptionText = By.cssSelector("div[class*='eventDescription'] p");
    private final By cancellationBox = By.cssSelector("div[class*='cancellation']");

    // CancelEventDialog
    private final By cancelDialog = By.cssSelector("dialog[open]");
    private final By cancelDialogTitle = By.xpath("//dialog[@open]//h2[normalize-space()='Xác nhận hủy sự kiện']");
    private final By cancelReasonTextarea = By.id("cancel-reason");
    private final By cancelDialogError = By.cssSelector("dialog[open] p[role='alert']");
    private final By btnKeepEvent = By.xpath("//dialog[@open]//button[normalize-space()='Giữ sự kiện']");
    private final By btnConfirmCancel = By.xpath("//dialog[@open]//button[contains(., 'Xác nhận hủy')]");

    public OrganizerEventDetailPage(WebDriver driver) {
        super(driver);
    }

    public OrganizerEventDetailPage openById(int eventId) {
        open(ConfigurationManager.getBaseUrl() + "/organizer/events/" + eventId);
        return waitUntilLoaded();
    }

    public OrganizerEventDetailPage waitUntilLoaded() {
        waitForVisibility(eventNameHeading);
        waitForVisibility(statusBadge);
        return this;
    }

    public String getEventName() {
        return getText(eventNameHeading);
    }

    public String getStatusBadgeText() {
        return getText(statusBadge);
    }

    public String getDescriptionText() {
        return isDisplayed(descriptionText) ? getText(descriptionText) : "";
    }

    public boolean isEditButtonDisplayed() {
        return isDisplayed(editEventButton);
    }

    public void clickEditEvent() {
        click(editEventButton);
    }

    public boolean isCancelButtonDisplayed() {
        return isDisplayed(cancelEventButton);
    }

    public void clickCancelEvent() {
        click(cancelEventButton);
        waitForVisibility(cancelDialogTitle);
    }

    public boolean isCancelDialogDisplayed() {
        return isDisplayed(cancelDialog);
    }

    public String getCancelDialogText() {
        return getText(cancelDialog);
    }

    public void enterCancelReason(String reason) {
        type(cancelReasonTextarea, reason);
    }

    public String getCancelReasonValue() {
        String val = waitForVisibility(cancelReasonTextarea).getAttribute("value");
        return val == null ? "" : val;
    }

    public void clickKeepEvent() {
        click(btnKeepEvent);
        waitForInvisibility(cancelDialog);
    }

    public void clickConfirmCancel() {
        click(btnConfirmCancel);
    }

    public void waitForCancelCompleted() {
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(cancelDialog).isEmpty()
                && !d.findElements(cancellationBox).isEmpty());
    }

    public boolean isCancelDialogErrorDisplayed() {
        return isDisplayed(cancelDialogError);
    }

    public String getCancelDialogErrorText() {
        return getText(cancelDialogError);
    }

    public boolean isCancellationBoxDisplayed() {
        return isDisplayed(cancellationBox);
    }

    public String getCancellationBoxText() {
        return getText(cancellationBox);
    }

    public boolean isNoticeDisplayed() {
        return isDisplayed(noticeBanner);
    }

    public String getNoticeText() {
        return getText(noticeBanner);
    }
}
