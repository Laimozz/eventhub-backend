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

    /** Đọc nội dung thông báo giữ vé ngay lập tức (không chờ nếu đơn đã tự chuyển sang Hết hạn). */
    public String getHoldNoticeTextIfDisplayed() {
        try {
            var elements = findElementsInstant(holdNotice);
            if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                return elements.get(0).getText().trim();
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    /** Thời gian giữ vé còn lại, tính bằng giây, đọc từ đồng hồ mm:ss. */
    public int getHoldSecondsLeft() {
        String[] parts = getText(holdTimer).split(":");
        return Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim());
    }

    public void waitForHoldTimer(String expected) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(holdTimer, expected));
    }

    /** Chờ tự nhiên đến khi đồng hồ đếm ngược chạm 00:00 hoặc đơn chuyển sang trạng thái Hết hạn. */
    public void waitForHoldTimerOrExpired(Duration timeout) {
        new WebDriverWait(driver, timeout, Duration.ofMillis(250)).until(d -> {
            if (!findElementsInstant(selectAgainLink).isEmpty()) {
                return true;
            }
            var timers = findElementsInstant(holdTimer);
            return !timers.isEmpty() && timers.get(0).getText().contains("00:00");
        });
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
        return isDisplayed(vnPayProvider) && findElementsInstant(paymentMethodChoices).isEmpty();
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
     * Nhấn "Thanh toán qua VNPay", bắt lại URL thanh toán (chứa vnp_TxnRef, vnp_Amount...) từ
     * phản hồi thật của POST /api/bookings/{id}/payments/vnpay và chặn trình duyệt rời sang
     * tên miền ngoài sandbox.vnpayment.vn để không bao giờ bị kẹt/treo ở cổng sandbox.
     */
    public String payAndWaitForVnPayRedirect() {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        js.executeScript("""
                window.__capturedVnPayUrl = null;
                if (!window.__origXhrOpen) {
                    window.__origXhrOpen = XMLHttpRequest.prototype.open;
                    window.__origXhrSend = XMLHttpRequest.prototype.send;
                }
                XMLHttpRequest.prototype.open = function(method, url) {
                    this.__ehUrl = url;
                    return window.__origXhrOpen.apply(this, arguments);
                };
                XMLHttpRequest.prototype.send = function() {
                    if (this.__ehUrl && this.__ehUrl.indexOf('/payments/vnpay') !== -1) {
                        this.addEventListener('readystatechange', function() {
                            if (this.readyState === 4 && this.status >= 200 && this.status < 300) {
                                try {
                                    var parsed = JSON.parse(this.responseText);
                                    if (parsed && parsed.paymentUrl) {
                                        window.__capturedVnPayUrl = parsed.paymentUrl;
                                        var safeBody = JSON.stringify(Object.assign({}, parsed, { paymentUrl: '' }));
                                        Object.defineProperty(this, 'responseText', { configurable: true, value: safeBody });
                                        Object.defineProperty(this, 'response', { configurable: true, value: safeBody });
                                    }
                                } catch (e) {}
                            }
                        });
                    }
                    return window.__origXhrSend.apply(this, arguments);
                };
                """);

        clickPay();

        try {
            return new WebDriverWait(driver, Duration.ofSeconds(20), Duration.ofMillis(100))
                    .until(d -> {
                        Object captured = ((org.openqa.selenium.JavascriptExecutor) d)
                                .executeScript("return window.__capturedVnPayUrl;");
                        if (captured instanceof String url && url.contains("vnp_TxnRef=")) {
                            return url;
                        }
                        String currentUrl = d.getCurrentUrl();
                        if (currentUrl.contains("vnp_TxnRef=")) {
                            return currentUrl;
                        }
                        return null;
                    });
        } finally {
            try {
                js.executeScript("""
                        if (window.__origXhrOpen) {
                            XMLHttpRequest.prototype.open = window.__origXhrOpen;
                            XMLHttpRequest.prototype.send = window.__origXhrSend;
                        }
                        """);
            } catch (Exception ignored) {
            }
        }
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
