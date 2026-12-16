package com.eventhub.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Trang kết quả thanh toán VNPay - /customer/payment-result?vnp_... (PaymentResultPage.tsx). */
public class PaymentResultPage extends BasePage {

    private final By resultTitle = By.cssSelector("section[class*='successHero'] h1");
    private final By resultMessage = By.cssSelector("section[class*='successHero'] > p");
    private final By viewTicketsLink = By.xpath("//a[contains(., 'Xem vé điện tử / QR')]");
    private final By retryPaymentLink = By.xpath("//a[normalize-space()='Thử thanh toán lại']");
    private final By bookingDetailLink = By.xpath("//a[normalize-space()='Xem chi tiết booking']");

    public PaymentResultPage(WebDriver driver) {
        super(driver);
    }

    public PaymentResultPage openReturnUrl(String returnUrl) {
        open(returnUrl);
        return this;
    }

    /** Chờ tiêu đề kết quả cuối cùng (trang có thể hiển thị "Đang xác nhận thanh toán…" trong lúc chờ IPN). */
    public String waitForTitle(String expectedTitle) {
        new WebDriverWait(driver, Duration.ofSeconds(30), Duration.ofMillis(500))
                .until(ExpectedConditions.textToBePresentInElementLocated(resultTitle, expectedTitle));
        return getText(resultTitle);
    }

    public String getMessage() {
        return getText(resultMessage);
    }

    public boolean isViewTicketsLinkDisplayed() {
        return isDisplayed(viewTicketsLink);
    }

    public boolean isRetryPaymentLinkDisplayed() {
        return isDisplayed(retryPaymentLink);
    }

    public void clickViewTickets() {
        click(viewTicketsLink);
    }

    public void clickBookingDetail() {
        click(bookingDetailLink);
    }

    public void clickRetryPayment() {
        click(retryPaymentLink);
    }

    public String waitForErrorAlert() {
        By alert = By.cssSelector("[role='alert']");
        return new WebDriverWait(driver, Duration.ofSeconds(15), Duration.ofMillis(200))
                .until(ExpectedConditions.visibilityOfElementLocated(alert))
                .getText().trim();
    }
}
