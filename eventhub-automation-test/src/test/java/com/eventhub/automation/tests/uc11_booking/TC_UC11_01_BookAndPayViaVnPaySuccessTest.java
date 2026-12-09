package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.PaymentResultPage;
import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import com.eventhub.automation.utils.VnPaySimulator;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;
import static com.eventhub.automation.utils.BookingTestData.VIP;

public class TC_UC11_01_BookAndPayViaVnPaySuccessTest extends BookingTestSupport {

    private static final long EXPECTED_TOTAL = 2 * 350_000L + 700_000L;

    @Test(description = "TC_UC11_01: Đặt vé và thanh toán thành công qua VNPay với dữ liệu hợp lệ")
    public void testBookAndPayViaVnPaySuccess() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        int vipId = BookingTestData.findTicketTypeId(eventId, VIP);
        BookingTestData.requireRemaining(standardId, 2, STANDARD);
        BookingTestData.requireRemaining(vipId, 1, VIP);
        int standardBefore = BookingTestData.getRemainingQuantity(standardId);
        int vipBefore = BookingTestData.getRemainingQuantity(vipId);

        loginAsCustomer();

        // Bước 1-3: chọn 2 vé Tiêu chuẩn + 1 vé VIP, kiểm tra tạm tính rồi tiếp tục
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        selectTickets(selectPage, tickets(STANDARD, 2, VIP, 1));
        Assert.assertEquals(selectPage.getTotalAmount(), EXPECTED_TOTAL, "Tổng tiền tạm tính");
        Assert.assertEquals(selectPage.getContinueButtonText(), "Tiếp tục (3 vé)", "Nhãn nút Tiếp tục");
        selectPage.clickContinue();

        // Bước 4: trang Xác nhận & thanh toán
        BookingCheckoutPage checkoutPage = new BookingCheckoutPage(getDriver()).waitUntilLoaded();
        int bookingId = checkoutPage.getBookingId();
        Assert.assertEquals(checkoutPage.getBookingCode(), String.format("EH-%06d", bookingId), "Mã booking hiển thị");
        Assert.assertTrue(checkoutPage.isHoldNoticeDisplayed(), "Phải hiển thị đồng hồ giữ vé");
        Assert.assertEquals(checkoutPage.getTotalAmount(), EXPECTED_TOTAL, "Tổng thanh toán tại checkout");
        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PENDING", "Booking vừa giữ vé phải ở trạng thái PENDING");

        // Bước 5-6: chuyển sang VNPay, VNPay xác nhận thanh toán thành công
        VnPaySimulator vnPay = startVnPayPayment(checkoutPage);
        Assert.assertEquals(vnPay.getAmount(), String.valueOf(EXPECTED_TOTAL * 100),
                "vnp_Amount gửi sang VNPay phải bằng tổng tiền × 100");
        PaymentResultPage resultPage = completeVnPay(vnPay,
                VnPaySimulator.RESPONSE_SUCCESS, VnPaySimulator.TRANSACTION_SUCCESS);

        resultPage.waitForTitle("Thanh toán thành công!");
        Assert.assertTrue(resultPage.isViewTicketsLinkDisplayed(), "Phải có nút 'Xem vé điện tử / QR'");
        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PAID", "Trạng thái booking sau thanh toán");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 3, "Số vé điện tử được phát hành");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), standardBefore - 2, "Kho vé Tiêu chuẩn giảm 2");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(vipId), vipBefore - 1, "Kho vé VIP giảm 1");
    }
}
