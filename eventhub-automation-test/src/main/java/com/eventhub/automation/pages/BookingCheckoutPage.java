package com.eventhub.automation.pages;

import com.eventhub.automation.utils.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Màn hình "Xác nhận & thanh toán" - /customer/bookings/{bookingId}/checkout (BookingCheckoutPage.tsx). */
public class BookingCheckoutPage extends BasePage {

    private static final Pattern CHECKOUT_URL = Pattern.compile("/customer/bookings/(\\d+)/checkout");

    private final By pageTitle = By.xpath("//h1[contains(normalize-space(), 'Xác nhận & thanh toán')]");
    private final By holdNotice = By.cssSelector("div[class*='holdNotice'][role='status']");
    private final By holdTimer = By.cssSelector("div[class*='holdNotice'] span[class*='timer']");
    private final By fullNameInput = By.xpath("//label[contains(., 'Họ và tên')]/input");
    private final By phoneInput = By.xpath("//label[contains(., 'Số điện thoại')]/input");
    private final By emailInput = By.xpath("//label[contains(., 'Email tài khoản')]/input");
    private final By vnPayProvider = By.xpath("//strong[normalize-space()='Cổng thanh toán VNPay Sandbox']");
    private final By paymentMethodChoices = By.cssSelector("input[type='radio'], select");
    private final By confirmCheckbox = By.cssSelector("label[class*='check'] input[type='checkbox']");
    private final By bookingCode = By.xpath("//div[contains(@class, 'row')][small[normalize-space()='MÃ BOOKING']]/strong");
    private final By totalAmount = By.xpath("//div[contains(@class, 'total')][span[normalize-space()='Tổng thanh toán']]/strong");
    private final By payButton = By.xpath("//button[contains(., 'Thanh toán qua VNPay') or contains(., 'Đang chuyển đến VNPay')]");
    private final By selectAgainLink = By.xpath("//a[normalize-space()='Chọn vé lại']");
    private final By expiredBadge = By.xpath("//span[contains(@class, 'badge')][normalize-space()='Hết hạn']");

    public BookingCheckoutPage(WebDriver driver) {
        super(driver);
    }

    public BookingCheckoutPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlMatches(CHECKOUT_URL.pattern()));
        waitForVisibility(pageTitle);
        waitForVisibility(totalAmount);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }

    public int getBookingId() {
        Matcher matcher = CHECKOUT_URL.matcher(driver.getCurrentUrl());
        if (!matcher.find()) {
            throw new IllegalStateException("Không ở trang checkout: " + driver.getCurrentUrl());
        }
        return Integer.parseInt(matcher.group(1));
    }

    public String getBookingCode() {
        return getText(bookingCode);
    }

    public long getTotalAmount() {
        return Money.parse(getText(totalAmount));
    }

    public boolean isHoldNoticeDisplayed() {
        return isDisplayed(holdNotice);
    }

    public String getHoldNoticeText() {
        return getText(holdNotice);
    }

    /** Thời gian giữ vé còn lại, tính bằng giây, đọc từ đồng hồ mm:ss. */
    public int getHoldSecondsLeft() {
        String[] parts = getText(holdTimer).split(":");
        return Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim());
    }

    public void waitForHoldTimer(String expected) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(holdTimer, expected));
    }

    public WebElement getFullNameInput() {
        return waitForVisibility(fullNameInput);
    }

    public WebElement getPhoneInput() {
        return waitForVisibility(phoneInput);
    }

    public WebElement getEmailInput() {
        return waitForVisibility(emailInput);
    }

    public boolean isVnPayTheOnlyPaymentMethod() {
        return isDisplayed(vnPayProvider) && driver.findElements(paymentMethodChoices).isEmpty();
    }

    public boolean isConfirmChecked() {
        WebElement checkbox = waitForVisibility(confirmCheckbox);
        highlightElement(checkbox);
        return checkbox.isSelected();
    }

    public void setConfirmChecked(boolean checked) {
        WebElement checkbox = waitForVisibility(confirmCheckbox);
        highlightElement(checkbox);
        if (checkbox.isSelected() != checked) {
            checkbox.click();
            delay();
        }
    }

    public boolean isPayButtonEnabled() {
        WebElement button = waitForVisibility(payButton);
        highlightElement(button);
        return button.isEnabled();
    }

    public void clickPay() {
        click(payButton);
    }

    /**
     * Nhấn "Thanh toán qua VNPay" và chờ trình duyệt chuyển sang cổng VNPay.
     * Trả về URL thanh toán (chứa các tham số vnp_*) do backend tạo.
     */
    public String payAndWaitForVnPayRedirect() {
        clickPay();
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(d -> d.getCurrentUrl().contains("vnp_TxnRef="));
        return driver.getCurrentUrl();
    }

    /** Chờ booking chuyển sang "Hết hạn" (trang tự cập nhật trạng thái 5 giây một lần). */
    public boolean waitForExpired(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout, Duration.ofSeconds(1))
                    .until(ExpectedConditions.visibilityOfElementLocated(selectAgainLink));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public boolean isSelectAgainLinkDisplayed() {
        return isDisplayed(selectAgainLink);
    }

    public boolean isExpiredBadgeDisplayed() {
        return isDisplayed(expiredBadge);
    }
}
