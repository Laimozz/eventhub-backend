package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.utils.BookingTestData;
import com.eventhub.automation.utils.VnPaySimulator;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class TC_UC11_13_LateVnPaySuccessAfterExpiryReviewTest extends BookingTestSupport {

    @Test(description = "TC_UC11_13: VNPay báo thanh toán thành công sau khi hết hạn giữ vé -> chuyển Chờ đối soát (PAYMENT_REVIEW)")
    public void testLateVnPaySuccessMovesToPaymentReview() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        BookingTestData.requireRemaining(standardId, 1, STANDARD);
        int remainingBefore = BookingTestData.getRemainingQuantity(standardId);

        loginAsCustomer();

        // Bước 1-2: Giữ 1 vé Tiêu chuẩn và khởi tạo thanh toán VNPay (nhận paymentUrl thật từ backend)
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));
        int bookingId = checkoutPage.getBookingId();
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), remainingBefore - 1,
                "Kho vé phải tạm trừ 1 khi giữ chỗ");

        VnPaySimulator vnPay = startVnPayPayment(checkoutPage);

        // Bước 3: Mô phỏng thời gian giữ vé đã hết (lùi expired_at về quá khứ trước khi IPN tới)
        BookingTestData.expireHold(bookingId);

        // Bước 4: VNPay gửi IPN báo thanh toán thành công trễ (ResponseCode=00, TransactionStatus=00)
        String callback = vnPay.signedResultQuery(
                VnPaySimulator.RESPONSE_SUCCESS, VnPaySimulator.TRANSACTION_SUCCESS);
        String ipnResponse = vnPay.sendIpn(callback);

        Assert.assertTrue(ipnResponse.replace(" ", "").contains("\"RspCode\":\"00\""),
                "Backend vẫn phải xác nhận IPN hợp lệ (RspCode=00), thực tế: " + ipnResponse);
        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PAYMENT_REVIEW",
                "Booking thanh toán thành công sau khi hết hạn giữ vé phải chuyển sang PAYMENT_REVIEW (chờ đối soát)");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 0,
                "Không được phát hành vé điện tử khi thanh toán trễ sau khi hết hạn giữ chỗ");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), remainingBefore,
                "Kho vé Tiêu chuẩn phải được hoàn trả về đúng số lượng ban đầu");
    }
}

