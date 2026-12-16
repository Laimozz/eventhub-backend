package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Doanh thu & Rút tiền của Ban tổ chức (/organizer/wallet - OrganizerWalletPage.tsx).
 */
public class OrganizerWalletPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(., 'Doanh thu') and contains(., 'Quản lý số dư')]");
    private final By loadingRow = By.xpath("//td[contains(., 'Đang tải lịch sử rút tiền')]");
    private final By metricCards = By.cssSelector("div[class*='metricCard']");
    private final By toastSuccess = By.cssSelector("div[class*='toastSuccess']");

    // 4 Metric Card Amounts (matched by label)
    private final By pendingBalanceAmount = By.xpath("//div[contains(@class,'metricCard')][.//span[normalize-space()='Số dư chờ xác nhận']]//div[contains(@class,'cardAmount')]");
    private final By availableBalanceAmount = By.xpath("//div[contains(@class,'metricCard')][.//span[normalize-space()='Số dư khả dụng']]//div[contains(@class,'cardAmount')]");
    private final By withdrawalPendingAmount = By.xpath("//div[contains(@class,'metricCard')][.//span[normalize-space()='Số dư đang chờ rút']]//div[contains(@class,'cardAmount')]");
    private final By totalWithdrawnAmount = By.xpath("//div[contains(@class,'metricCard')][.//span[normalize-space()='Tổng tiền đã rút']]//div[contains(@class,'cardAmount')]");

    // Withdrawal History Table & Filter Tabs
    private final By historyRows = By.xpath("//div[contains(@class,'sectionCard')][.//h3[normalize-space()='Lịch sử yêu cầu rút tiền']]//table/tbody/tr[count(td) = 6]");
    private final By emptyHistoryCell = By.xpath("//div[contains(@class,'sectionCard')][.//h3[normalize-space()='Lịch sử yêu cầu rút tiền']]//td[contains(., 'Chưa có yêu cầu rút tiền') or contains(., 'Không tìm thấy yêu cầu')]");

    // Create Withdrawal Modal (Step 1: INPUT, Step 2: CONFIRM)
    private final By btnCreateWithdrawal = By.cssSelector("button[class*='btnCreateWithdrawal']");
    private final By modalBox = By.cssSelector("div[class*='modalBox']");
    private final By modalTitle = By.cssSelector("div[class*='modalBox'] h3[class*='modalTitle']");
    private final By modalCloseBtn = By.cssSelector("div[class*='modalBox'] div[class*='modalHeader'] button");
    private final By modalErrorBox = By.cssSelector("div[class*='modalBox'] div[class*='errorBox']");
    private final By amountInput = By.cssSelector("div[class*='modalBox'] input[type='number']");
    private final By bankSelect = By.cssSelector("div[class*='modalBox'] select");
    private final By accountNumberInput = By.cssSelector("div[class*='modalBox'] input[placeholder*='0071001234567']");
    private final By btnModalSubmit = By.cssSelector("div[class*='modalBox'] button[class*='btnModalSubmit']");
    private final By btnModalCancel = By.cssSelector("div[class*='modalBox'] button[class*='btnModalCancel']");

    public OrganizerWalletPage(WebDriver driver) {
        super(driver);
    }

    public OrganizerWalletPage open() {
        open(ConfigurationManager.getBaseUrl() + "/organizer/wallet");
        return waitUntilLoaded();
    }

    public OrganizerWalletPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(loadingRow).isEmpty()
                && d.findElements(metricCards).size() >= 4);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getMetricCardCount() {
        return findElementsInstant(metricCards).size();
    }

    public String getPendingBalanceText() {
        return getText(pendingBalanceAmount);
    }

    public String getAvailableBalanceText() {
        return getText(availableBalanceAmount);
    }

    public String getWithdrawalPendingBalanceText() {
        return getText(withdrawalPendingAmount);
    }

    public String getTotalWithdrawnText() {
        return getText(totalWithdrawnAmount);
    }

    public int getHistoryRowCount() {
        return findElementsInstant(historyRows).size();
    }

    public boolean isHistoryEmptyDisplayed() {
        return !findElementsInstant(emptyHistoryCell).isEmpty() && findElementsInstant(emptyHistoryCell).get(0).isDisplayed();
    }

    public String getHistoryTableText() {
        By historyCard = By.xpath("//div[contains(@class,'sectionCard')][.//h3[normalize-space()='Lịch sử yêu cầu rút tiền']]");
        return getText(historyCard);
    }

    public void filterHistoryByStatusLabel(String label) {
        By tab = By.xpath("//div[contains(@class,'tabsFilter')]//button[.//span[normalize-space()='" + label + "']]");
        click(tab);
        waitInstant(Duration.ofSeconds(10), d -> d.findElements(loadingRow).isEmpty());
    }

    public void openCreateWithdrawalModal() {
        click(btnCreateWithdrawal);
        waitForVisibility(amountInput);
    }

    public boolean isModalOpen() {
        return !findElementsInstant(modalBox).isEmpty() && findElementsInstant(modalBox).get(0).isDisplayed();
    }

    public String getModalTitle() {
        return getText(modalTitle);
    }

    public String getModalText() {
        return getText(modalBox);
    }

    public void enterAmount(String amount) {
        WebElement el = waitForVisibility(amountInput);
        highlightElement(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.clear();
        if (amount != null && !amount.isEmpty()) {
            el.sendKeys(amount);
        }
    }

    public void selectBank(String bankValue) {
        WebElement el = waitForVisibility(bankSelect);
        highlightElement(el);
        new Select(el).selectByValue(bankValue);
    }

    public void enterAccountNumber(String accountNumber) {
        WebElement el = waitForVisibility(accountNumberInput);
        highlightElement(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.clear();
        if (accountNumber != null && !accountNumber.isEmpty()) {
            el.sendKeys(accountNumber);
        }
    }

    public void fillWithdrawalForm(String amount, String bankValue, String accountNumber) {
        enterAmount(amount);
        if (bankValue != null && !bankValue.isEmpty()) {
            selectBank(bankValue);
        }
        enterAccountNumber(accountNumber);
    }

    public void clickProceedToConfirm() {
        click(btnModalSubmit);
    }

    public void waitForConfirmStep() {
        waitInstant(Duration.ofSeconds(15), d -> {
            List<WebElement> titles = d.findElements(modalTitle);
            return !titles.isEmpty() && titles.get(0).getText().contains("Xác nhận thông tin rút tiền");
        });
    }

    public void clickConfirmSubmit() {
        click(btnModalSubmit);
    }

    public void clickModalCancelOrBack() {
        click(btnModalCancel);
    }

    public void clickModalCloseX() {
        click(modalCloseBtn);
        waitInstant(Duration.ofSeconds(10), d -> d.findElements(modalBox).isEmpty());
    }

    public void waitUntilModalClosed() {
        waitInstant(Duration.ofSeconds(15), d -> d.findElements(modalBox).isEmpty());
    }

    public boolean isModalErrorDisplayed() {
        return !findElementsInstant(modalErrorBox).isEmpty() && findElementsInstant(modalErrorBox).get(0).isDisplayed();
    }

    public String getModalErrorText() {
        return waitForVisibility(modalErrorBox).getText().trim();
    }

    public boolean waitForModalError() {
        return Boolean.TRUE.equals(waitInstant(Duration.ofSeconds(8), d -> !d.findElements(modalErrorBox).isEmpty()));
    }

    public boolean isAmountInputValid() {
        WebElement el = waitForVisibility(amountInput);
        Object valid = ((JavascriptExecutor) driver).executeScript("return arguments[0].validity.valid;", el);
        return Boolean.TRUE.equals(valid);
    }

    public boolean isAccountNumberInputValid() {
        WebElement el = waitForVisibility(accountNumberInput);
        Object valid = ((JavascriptExecutor) driver).executeScript("return arguments[0].validity.valid;", el);
        return Boolean.TRUE.equals(valid);
    }

    public boolean waitForSuccessToast() {
        return Boolean.TRUE.equals(waitInstant(Duration.ofSeconds(10), d -> !d.findElements(toastSuccess).isEmpty()));
    }

    public String getSuccessToastText() {
        return getText(toastSuccess);
    }
}
