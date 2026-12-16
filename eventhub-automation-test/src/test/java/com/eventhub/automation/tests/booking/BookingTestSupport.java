package com.eventhub.automation.tests.booking;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.PaymentResultPage;
import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.pages.VnPaySandboxPage;
import com.eventhub.automation.utils.VnPaySimulator;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.util.LinkedHashMap;
import java.util.Map;

/** Các bước dùng chung cho kịch bản UC11 - Đặt vé thanh toán. */
public abstract class BookingTestSupport extends BaseTest {

    protected void loginAsCustomer() {
        loginAs(getDriver(), ConfigurationManager.getCustomerEmail(), ConfigurationManager.getCustomerPassword());
    }

    protected static void loginAs(WebDriver driver, String email, String password) {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login(email, password);
        Assert.assertFalse(driver.getCurrentUrl().contains("/login"),
                "Đăng nhập thất bại với tài khoản " + email);
    }

    protected static Map<String, Integer> tickets(Object... typeAndQuantity) {
        Map<String, Integer> selection = new LinkedHashMap<>();
        for (int i = 0; i < typeAndQuantity.length; i += 2) {
            selection.put((String) typeAndQuantity[i], (Integer) typeAndQuantity[i + 1]);
        }
        return selection;
    }

    /** Chọn vé theo {@code selection} trên trang chọn vé đã mở, kiểm tra số lượng đã chọn đúng. */
    protected static void selectTickets(SelectTicketsPage page, Map<String, Integer> selection) {
        selection.forEach((type, quantity) -> {
            page.increase(type, quantity);
            Assert.assertEquals(page.getQuantity(type), quantity.intValue(), "Số lượng vé " + type + " đã chọn");
        });
    }

    /** Mở trang chọn vé, chọn vé, nhấn Tiếp tục và trả về trang checkout của booking vừa giữ vé. */
    protected BookingCheckoutPage holdTickets(int eventId, Map<String, Integer> selection) {
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        selectTickets(selectPage, selection);
        selectPage.clickContinue();
        return new BookingCheckoutPage(getDriver()).waitUntilLoaded();
    }

    /**
     * Tick xác nhận, nhấn "Thanh toán qua VNPay", điều hướng thật sang trang cổng VNPay Sandbox
     * và trả về bộ giả lập callback cho giao dịch vừa tạo.
     */
    protected VnPaySimulator startVnPayPayment(BookingCheckoutPage checkoutPage) {
        checkoutPage.setConfirmChecked(true);
        Assert.assertTrue(checkoutPage.isPayButtonEnabled(), "Nút 'Thanh toán qua VNPay' phải được bật sau khi tick xác nhận");
        String paymentUrl = checkoutPage.payAndWaitForVnPayRedirect();
        Assert.assertTrue(paymentUrl.startsWith("https://"), "URL cổng VNPay phải dùng HTTPS: " + paymentUrl);
        // Điều hướng thật sang cổng thanh toán VNPay Sandbox
        getDriver().get(paymentUrl);
        new VnPaySandboxPage(getDriver()).waitUntilLoaded();
        return VnPaySimulator.fromPaymentUrl(paymentUrl);
    }

    /**
     * Trên cổng VNPay Sandbox: nếu là luồng thanh toán thành công (mã 00) sẽ chọn mục VNPAYQR
     * mở tới đúng màn hình quét mã QR, sau đó mới gửi IPN + Return URL giả lập kết quả về EventHub.
     */
    protected PaymentResultPage completeVnPay(VnPaySimulator vnPay, String responseCode, String transactionStatus) {
        if (VnPaySimulator.RESPONSE_SUCCESS.equals(responseCode)
                && VnPaySimulator.TRANSACTION_SUCCESS.equals(transactionStatus)) {
            VnPaySandboxPage sandboxPage = new VnPaySandboxPage(getDriver()).openQrPaymentScreen();
            Assert.assertTrue(sandboxPage.isQrScreenVisible(),
                    "Phải mở được màn hình quét mã QR trên cổng VNPay Sandbox trước khi giả lập thanh toán thành công");
        }
        String callback = vnPay.signedResultQuery(responseCode, transactionStatus);
        String ipnResponse = vnPay.sendIpn(callback);
        Assert.assertTrue(ipnResponse.replace(" ", "").contains("\"RspCode\":\"00\""),
                "Backend phải ghi nhận IPN hợp lệ (RspCode=00), thực tế: " + ipnResponse);
        return new PaymentResultPage(getDriver()).openReturnUrl(vnPay.returnUrl(callback));
    }
}
