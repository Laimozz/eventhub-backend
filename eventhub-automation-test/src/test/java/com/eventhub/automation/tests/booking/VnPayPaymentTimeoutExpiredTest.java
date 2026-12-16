package com.eventhub.automation.tests.booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.PaymentResultPage;
import com.eventhub.automation.utils.BookingTestData;
import com.eventhub.automation.utils.VnPaySimulator;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class VnPayPaymentTimeoutExpiredTest extends BookingTestSupport {

    @Test(description = "Hết thời gian thanh toán bên cổng VNPay (mã lỗi 11) -> đơn hết hạn và hoàn trả vé về kho")
    public void testVnPayPaymentTimeoutExpired() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        BookingTestData.requireRemaining(standardId, 1, STANDARD);
        int remainingBeforeBooking = BookingTestData.getRemainingQuantity(standardId);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));
        int bookingId = checkoutPage.getBookingId();
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), remainingBeforeBooking - 1,
                "Kho vé phải tạm giảm 1 khi đang giữ chỗ");

        // Bước 1: Khách đồng ý điều khoản và chuyển sang trang thanh toán VNPay
        VnPaySimulator vnPay = startVnPayPayment(checkoutPage);

        // Bước 2: Mô phỏng khách để quá hạn thanh toán trên cổng VNPay (hết 5 phút giữ vé & VNPay trả mã 11 - hết hạn chờ thanh toán)
        BookingTestData.expireHold(bookingId);
        PaymentResultPage resultPage = completeVnPay(vnPay,
                VnPaySimulator.RESPONSE_PAYMENT_EXPIRED, VnPaySimulator.TRANSACTION_FAILED);

        // Bước 3: Trang kết quả báo chưa hoàn tất, không hiện nút xem vé và không cho thử lại khi đã hết hạn
        resultPage.waitForTitle("Thanh toán chưa hoàn tất");
        Assert.assertFalse(resultPage.isViewTicketsLinkDisplayed(),
                "Không được hiển thị nút xem vé khi giao dịch VNPay hết hạn");
        Assert.assertFalse(resultPage.isRetryPaymentLinkDisplayed(),
                "Không được hiển thị nút thử thanh toán lại khi đơn đã chuyển sang EXPIRED");

        // Bước 4: CSDL chuyển booking sang EXPIRED, không phát hành vé và hoàn trả đúng 1 vé về kho
        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "EXPIRED",
                "Đơn đặt vé phải chuyển sang EXPIRED khi hết thời gian thanh toán bên VNPay");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 0,
                "Không được phát hành vé điện tử khi thanh toán VNPay hết hạn");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), remainingBeforeBooking,
                "Vé đang giữ phải được hoàn trả lại kho ban đầu");
    }
}

