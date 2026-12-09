package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.MyTicketsPage;
import com.eventhub.automation.pages.PaymentResultPage;
import com.eventhub.automation.utils.BookingTestData;
import com.eventhub.automation.utils.VnPaySimulator;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

/**
 * Tự động kiểm tra phần phát hành vé điện tử/QR. Nội dung email xác nhận phải kiểm tra thủ công
 * trong hộp thư, vì bộ test không được truy cập hộp thư thật.
 */
public class TC_UC11_11_TicketsIssuedWithQrAfterPaymentTest extends BookingTestSupport {

    @Test(description = "TC_UC11_11: Phát hành vé điện tử kèm QR và email xác nhận sau khi thanh toán thành công")
    public void testTicketsIssuedWithQrAfterPayment() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        BookingTestData.requireRemaining(BookingTestData.findTicketTypeId(eventId, STANDARD), 2, STANDARD);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 2));
        int bookingId = checkoutPage.getBookingId();

        // Bước 1: hoàn tất thanh toán
        PaymentResultPage resultPage = completeVnPay(startVnPayPayment(checkoutPage),
                VnPaySimulator.RESPONSE_SUCCESS, VnPaySimulator.TRANSACTION_SUCCESS);
        resultPage.waitForTitle("Thanh toán thành công!");

        // Bước 2: mở vé điện tử của booking
        resultPage.clickViewTickets();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/customer/bookings/" + bookingId + "/tickets"));
        int qrCodes = new MyTicketsPage(getDriver()).waitForScannableQrCodes(2);

        Assert.assertEquals(qrCodes, 2, "Trang vé điện tử phải hiển thị 2 mã QR có thể quét");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 2, "Số vé được phát hành trong CSDL");
        Assert.assertEquals(BookingTestData.countDistinctQrTokens(bookingId), 2, "Mỗi vé phải có qr_token riêng");
        // Bước 3 (thủ công): kiểm tra email 'EventHub | Thanh toán thành công cho đơn #<bookingId>'.
    }
}
