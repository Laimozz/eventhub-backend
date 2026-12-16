package com.eventhub.automation.tests.booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.PaymentResultPage;
import com.eventhub.automation.utils.BookingTestData;
import com.eventhub.automation.utils.VnPaySimulator;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class RetryVnPayPaymentAfterCancelSuccessTest extends BookingTestSupport {

    @Test(description = "Hủy thanh toán VNPay lần đầu rồi bấm Thử thanh toán lại thành công trong thời gian giữ vé")
    public void testRetryVnPayPaymentAfterCancelSuccess() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        BookingTestData.requireRemaining(standardId, 1, STANDARD);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));
        int bookingId = checkoutPage.getBookingId();

        // Lần 1: Khách hủy thanh toán trên cổng VNPay (mã 24)
        VnPaySimulator firstAttempt = startVnPayPayment(checkoutPage);
        PaymentResultPage cancelResult = completeVnPay(firstAttempt,
                VnPaySimulator.RESPONSE_CUSTOMER_CANCELED, VnPaySimulator.TRANSACTION_FAILED);
        cancelResult.waitForTitle("Thanh toán chưa hoàn tất");
        Assert.assertTrue(cancelResult.isRetryPaymentLinkDisplayed(),
                "Phải hiển thị nút 'Thử thanh toán lại' khi vẫn còn hạn giữ vé");
        Assert.assertFalse(cancelResult.isViewTicketsLinkDisplayed(),
                "Chưa thanh toán thì không được hiển thị nút xem vé");
        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PENDING",
                "Đơn vẫn giữ PENDING sau khi hủy giao dịch lần đầu");

        // Lần 2: Bấm 'Thử thanh toán lại' -> mở lại đúng đơn cũ và thanh toán thành công
        cancelResult.clickRetryPayment();
        BookingCheckoutPage retryCheckout = new BookingCheckoutPage(getDriver()).waitUntilLoaded();
        Assert.assertEquals(retryCheckout.getBookingId(), bookingId,
                "Thử thanh toán lại phải mở đúng mã booking đang giữ vé");

        VnPaySimulator secondAttempt = startVnPayPayment(retryCheckout);
        PaymentResultPage successResult = completeVnPay(secondAttempt,
                VnPaySimulator.RESPONSE_SUCCESS, VnPaySimulator.TRANSACTION_SUCCESS);
        successResult.waitForTitle("Thanh toán thành công!");
        Assert.assertTrue(successResult.isViewTicketsLinkDisplayed(),
                "Sau khi thanh toán lại thành công phải hiển thị nút xem vé");

        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PAID", "Đơn phải chuyển sang PAID");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 1, "Phải phát hành đúng 1 vé điện tử");
    }
}

