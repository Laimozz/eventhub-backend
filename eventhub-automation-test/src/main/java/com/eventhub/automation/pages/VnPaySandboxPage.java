package com.eventhub.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Trang cổng thanh toán thật VNPay Sandbox (https://sandbox.vnpayment.vn/paymentv2/...).
 * Hỗ trợ mở cổng VNPay, chọn phương thức "Ứng dụng thanh toán hỗ trợ VNPAYQR"
 * và chờ hiển thị màn hình mã QR trước khi giả lập callback thành công.
 */
public class VnPaySandboxPage extends BasePage {

    private static final By QR_METHOD_OPTION = By.xpath(
            "//*[contains(normalize-space(), 'App Ngân hàng và Ví điện tử') or contains(normalize-space(), 'Ứng dụng thanh toán hỗ trợ')]"
                    + "[not(.//*[contains(normalize-space(), 'App Ngân hàng và Ví điện tử') or contains(normalize-space(), 'Ứng dụng thanh toán hỗ trợ')])]");

    private static final By QR_SCREEN_INDICATOR = By.xpath(
            "//canvas | //img[contains(translate(@src,'QR','qr'),'qr') or contains(translate(@alt,'QR','qr'),'qr')]"
                    + " | //*[contains(@id,'qrcode') or contains(@class,'qrcode') or contains(@class,'qr-code')]"
                    + " | //*[contains(normalize-space(), 'Quét mã qua ứng dụng') or contains(normalize-space(), 'Quét mã để thanh toán')]");

    public VnPaySandboxPage(WebDriver driver) {
        super(driver);
    }

    /** Chờ trình duyệt tải xong trang cổng thanh toán VNPay Sandbox. */
    public VnPaySandboxPage waitUntilLoaded() {
        new WebDriverWait(driver, Duration.ofSeconds(25), Duration.ofMillis(250)).until(d -> {
            String url = d.getCurrentUrl();
            Object ready = ((JavascriptExecutor) d).executeScript("return document.readyState");
            return url.contains("vnpayment.vn") && "complete".equals(ready);
        });
        delay();
        return this;
    }

    /**
     * Chọn phương thức thanh toán qua mã QR (VNPAYQR) trên cổng VNPay Sandbox
     * và chờ màn hình mã QR hiển thị rõ ràng.
     */
    public VnPaySandboxPage openQrPaymentScreen() {
        waitUntilLoaded();

        // Nếu VNPay mở thẳng trang QR rồi thì không cần click chọn phương thức nữa
        if (isQrScreenVisible()) {
            delay();
            return this;
        }

        // Tìm và click mục "Ứng dụng thanh toán hỗ trợ VNPAYQR"
        WebElement qrOption = new WebDriverWait(driver, Duration.ofSeconds(15), Duration.ofMillis(250))
                .until(d -> {
                    List<WebElement> candidates = d.findElements(QR_METHOD_OPTION);
                    for (WebElement el : candidates) {
                        if (el.isDisplayed()) {
                            return el;
                        }
                    }
                    return null;
                });

        highlightElement(qrOption);
        try {
            qrOption.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", qrOption);
        }
        delay();

        // Một số phiên bản giao diện VNPay Sandbox có thêm nút chọn mục con/xác nhận trong accordion VNPAYQR
        clickSubQrActionIfPresent();

        // Chờ hiển thị mã QR trên trang VNPay Sandbox
        new WebDriverWait(driver, Duration.ofSeconds(20), Duration.ofMillis(250))
                .until(d -> isQrScreenVisible());
        delay();
        return this;
    }

    private void clickSubQrActionIfPresent() {
        By subTrigger = By.xpath(
                "//div[contains(@class,'collapse') and contains(@class,'show')]//a[normalize-space()!='']"
                        + " | //div[contains(@class,'collapse') and contains(@class,'show')]//button[normalize-space()!='']"
                        + " | //*[@id='VNPAYQR']//a | //*[@id='VNPAYQR']//button");
        try {
            List<WebElement> buttons = findElementsInstant(subTrigger);
            for (WebElement btn : buttons) {
                if (btn.isDisplayed()) {
                    highlightElement(btn);
                    btn.click();
                    delay();
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isQrScreenVisible() {
        try {
            String url = driver.getCurrentUrl().toLowerCase();
            // Trang chọn phương thức (PaymentMethod) chưa phải màn hình quét mã QR
            if (!url.contains("vnpayment.vn") || url.contains("paymentmethod")) {
                return false;
            }
            List<WebElement> qrs = findElementsInstant(QR_SCREEN_INDICATOR);
            for (WebElement el : qrs) {
                if (el.isDisplayed()) {
                    String tag = el.getTagName().toLowerCase();
                    if ("canvas".equals(tag) || "img".equals(tag)) {
                        if (el.getSize().getWidth() >= 120 && el.getSize().getHeight() >= 120) {
                            return true;
                        }
                    } else {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }
}

