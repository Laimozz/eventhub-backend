package com.eventhub.automation.tests.uc07_booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.PaymentResultPage;
import com.eventhub.automation.utils.BookingTestData;
import com.eventhub.automation.utils.VnPaySimulator;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class TC_UC07_08_CancelPaymentVNPayFlowTest extends BookingTestSupport {

    @Test(description = "TC_UC07_08: Hủy thanh toán tại cổng VNPay")
    public void testCancelPaymentVNPayFlow() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        BookingTestData.requireRemaining(standardId, 1, STANDARD);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));
        int bookingId = checkoutPage.getBookingId();
        int remainingWhileHeld = BookingTestData.getRemainingQuantity(standardId);

        // Bước 1-2: khách nhấn "Hủy thanh toán" trên VNPay (ResponseCode 24)
        VnPaySimulator vnPay = startVnPayPayment(checkoutPage);
        PaymentResultPage resultPage = completeVnPay(vnPay,
                VnPaySimulator.RESPONSE_CUSTOMER_CANCELED, VnPaySimulator.TRANSACTION_FAILED);

        resultPage.waitForTitle("Thanh toán chưa hoàn tất");
        Assert.assertTrue(resultPage.getMessage().startsWith("Giao dịch đã bị hủy hoặc chưa thành công"),
                "Thông điệp khi hủy thanh toán");
        Assert.assertTrue(resultPage.isRetryPaymentLinkDisplayed(), "Phải có nút 'Thử thanh toán lại'");
        Assert.assertFalse(resultPage.isViewTicketsLinkDisplayed(), "Không được hiển thị nút xem vé khi chưa thanh toán");

        // Bước 3: booking vẫn chờ thanh toán, vé vẫn được giữ
        resultPage.clickBookingDetail();
        BookingDetailPage detailPage = new BookingDetailPage(getDriver()).waitUntilLoaded();
        Assert.assertEquals(detailPage.getBookingStatusText(), "Chờ thanh toán", "Trạng thái booking sau khi hủy thanh toán");
        Assert.assertTrue(detailPage.isContinuePaymentLinkDisplayed(), "Phải có nút 'Tiếp tục thanh toán'");

        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PENDING", "Booking trong CSDL vẫn PENDING");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 0, "Không được phát hành vé");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), remainingWhileHeld,
                "Vé tiếp tục được giữ cho tới khi hết thời gian giữ vé");
    }
}
