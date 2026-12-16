package com.eventhub.automation.tests.booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.MyTicketsPage;
import com.eventhub.automation.pages.PaymentResultPage;
import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import com.eventhub.automation.utils.VnPaySimulator;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class BookSingleTicketSuccessTest extends BookingTestSupport {

    @Test(description = "Đặt vé và thanh toán thành công qua VNPay (1 vé)")
    public void testBookSingleTicketSuccess() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        BookingTestData.requireRemaining(standardId, 1, STANDARD);
        int standardBefore = BookingTestData.getRemainingQuantity(standardId);

        loginAsCustomer();

        // Bước 1: Mở trang chọn vé, chọn 1 vé Tiêu chuẩn (350.000 ₫)
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        selectTickets(selectPage, tickets(STANDARD, 1));
        Assert.assertEquals(selectPage.getTotalAmount(), 350_000L, "Tổng tiền tạm tính cho 1 vé Tiêu chuẩn");
        Assert.assertTrue(selectPage.getContinueButtonText().contains("1 vé"), "Nút Tiếp tục phải hiển thị 1 vé");

        // Bước 2: Giữ vé -> vào trang Xác nhận & thanh toán
        selectPage.clickContinue();
        BookingCheckoutPage checkoutPage = new BookingCheckoutPage(getDriver()).waitUntilLoaded();
        int bookingId = checkoutPage.getBookingId();
        Assert.assertEquals(checkoutPage.getTotalAmount(), 350_000L, "Tổng thanh toán tại checkout");
        Assert.assertTrue(checkoutPage.getHoldSecondsLeft() > 0 && checkoutPage.getHoldSecondsLeft() <= 300,
                "Đồng hồ giữ vé phải nằm trong khoảng 5 phút");
        Assert.assertFalse(checkoutPage.isPayButtonEnabled(),
                "Nút thanh toán phải bị khóa khi chưa tích đồng ý điều khoản");

        // Bước 3: Tích đồng ý điều khoản và hoàn tất thanh toán VNPay
        VnPaySimulator vnPay = startVnPayPayment(checkoutPage);
        Assert.assertEquals(vnPay.getAmount(), "35000000", "Số tiền gửi sang VNPay (đơn vị x100)");
        PaymentResultPage resultPage = completeVnPay(vnPay,
                VnPaySimulator.RESPONSE_SUCCESS, VnPaySimulator.TRANSACTION_SUCCESS);

        resultPage.waitForTitle("Thanh toán thành công!");
        Assert.assertTrue(resultPage.isViewTicketsLinkDisplayed(), "Phải có nút 'Xem vé điện tử / QR'");

        // Bước 4: Kiểm chứng vé điện tử, trạng thái đơn và tồn kho trong CSDL
        resultPage.clickViewTickets();
        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).waitUntilLoaded();
        Assert.assertEquals(ticketsPage.getTicketCardsCount(), 1, "Phải hiển thị đúng 1 vé điện tử");
        Assert.assertEquals(ticketsPage.getScannableQrCount(), 1, "Phải hiển thị đúng 1 mã QR có thể quét");

        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PAID", "Trạng thái đơn phải là PAID");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 1, "Phải phát hành đúng 1 vé");
        Assert.assertEquals(BookingTestData.countDistinctQrTokens(bookingId), 1, "Phải có 1 mã QR hợp lệ");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), standardBefore - 1,
                "Kho vé Tiêu chuẩn phải giảm đúng 1 vé");
    }
}
