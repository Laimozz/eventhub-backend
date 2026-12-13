package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object cho tab Quản trị Đội ngũ Soát vé của sự kiện (/organizer/events/:eventId?tab=staffs - EventStaffSection.tsx).
 */
public class EventStaffSectionPage extends BasePage {

    private final By sectionTitle = By.xpath("//h2[normalize-space()='Quản trị Đội ngũ Soát vé']");
    private final By loadingRow = By.xpath("//td[contains(., 'Đang đồng bộ danh sách nhân viên soát vé')]");
    private final By staffRows = By.cssSelector("table tbody tr[class*='tableRow']");
    private final By emptyTableMessage = By.xpath("//table//tbody//td[@colspan='6']");
    private final By searchInput = By.cssSelector("input[placeholder='Tìm tên nhân viên, email...']");
    private final By noticeBox = By.cssSelector("div[class*='noticeBox']");
    private final By btnAddStaff = By.xpath("//button[contains(., 'Phân công nhân viên mới')]");

    // Modal Phân công nhân viên mới
    private final By modalTitle = By.xpath("//h3[normalize-space()='Phân công nhân viên mới']");
    private final By modalEmailInput = By.cssSelector("input[type='email'][placeholder*='staff@gmail.com']");
    private final By btnConfirmAssign = By.xpath("//button[@type='submit' and contains(., 'Xác nhận phân công')]");
    private final By btnCancelAssign = By.xpath("//button[normalize-space()='Hủy bỏ']");
    private final By modalAlert = By.cssSelector("div[class*='modalAlert']");

    public EventStaffSectionPage(WebDriver driver) {
        super(driver);
    }

    public EventStaffSectionPage openForEvent(int eventId) {
        open(ConfigurationManager.getBaseUrl() + "/organizer/events/" + eventId + "?tab=staffs");
        return waitUntilLoaded();
    }

    public EventStaffSectionPage waitUntilLoaded() {
        waitForVisibility(sectionTitle);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingRow).isEmpty());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(sectionTitle);
    }

    public boolean isAddStaffButtonDisplayed() {
        return isDisplayed(btnAddStaff);
    }

    public int getStaffRowCount() {
        return findElementsInstant(staffRows).size();
    }

    public boolean hasStaffWithEmail(String email) {
        By row = By.xpath("//table//tbody//tr[contains(@class, 'tableRow')][.//span[normalize-space()='" + email + "']]");
        return !findElementsInstant(row).isEmpty();
    }

    public String getStatusTextForEmail(String email) {
        By statusCell = By.xpath("//table//tbody//tr[contains(@class, 'tableRow')][.//span[normalize-space()='"
                + email + "']]//td[5]");
        return getText(statusCell);
    }

    public boolean hasLockOrUnlockButtonForEmail(String email) {
        By btn = By.xpath("//table//tbody//tr[contains(@class, 'tableRow')][.//span[normalize-space()='"
                + email + "']]//button[@title='Khóa quyền soát vé của nhân viên này' or @title='Mở khóa quyền soát vé']");
        return !findElementsInstant(btn).isEmpty();
    }

    public boolean hasDeleteButtonForEmail(String email) {
        By btn = By.xpath("//table//tbody//tr[contains(@class, 'tableRow')][.//span[normalize-space()='"
                + email + "']]//button[@title='Gỡ nhân viên khỏi sự kiện']");
        return !findElementsInstant(btn).isEmpty();
    }

    public void clickLockForEmail(String email) {
        By btn = By.xpath("//table//tbody//tr[contains(@class, 'tableRow')][.//span[normalize-space()='"
                + email + "']]//button[@title='Khóa quyền soát vé của nhân viên này']");
        click(btn);
        waitInstant(Duration.ofSeconds(10), d -> "Đã khóa".equals(getStatusTextForEmail(email)));
    }

    public void clickUnlockForEmail(String email) {
        By btn = By.xpath("//table//tbody//tr[contains(@class, 'tableRow')][.//span[normalize-space()='"
                + email + "']]//button[@title='Mở khóa quyền soát vé']");
        click(btn);
        waitInstant(Duration.ofSeconds(10), d -> "Đang hoạt động".equals(getStatusTextForEmail(email)));
    }

    public void clickDeleteAndConfirmForEmail(String email) {
        By btn = By.xpath("//table//tbody//tr[contains(@class, 'tableRow')][.//span[normalize-space()='"
                + email + "']]//button[@title='Gỡ nhân viên khỏi sự kiện']");
        click(btn);
        driver.switchTo().alert().accept();
        waitInstant(Duration.ofSeconds(10), d -> !hasStaffWithEmail(email));
    }

    public void openAddStaffModal() {
        click(btnAddStaff);
        waitForVisibility(modalTitle);
    }

    public void enterStaffEmail(String email) {
        type(modalEmailInput, email);
    }

    public void clickConfirmAssign() {
        click(btnConfirmAssign);
    }

    public void clickCancelAssign() {
        click(btnCancelAssign);
        waitForInvisibility(modalTitle);
    }

    public void assignStaffAndWaitSuccess(String email) {
        openAddStaffModal();
        enterStaffEmail(email);
        clickConfirmAssign();
        waitForInvisibility(modalTitle);
        waitInstant(Duration.ofSeconds(10), d -> hasStaffWithEmail(email));
    }

    public boolean isModalOpen() {
        return isDisplayed(modalTitle);
    }

    public String waitForModalError() {
        return getText(modalAlert);
    }

    public boolean isNoticeDisplayed() {
        return isDisplayed(noticeBox);
    }

    public String getNoticeText() {
        return getText(noticeBox);
    }

    public void searchStaff(String query) {
        type(searchInput, query);
    }

    public String getEmptyTableMessage() {
        return getText(emptyTableMessage);
    }
}

