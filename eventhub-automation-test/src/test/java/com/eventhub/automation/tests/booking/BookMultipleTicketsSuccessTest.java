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
import static com.eventhub.automation.utils.BookingTestData.EARLY_BIRD;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;
import static com.eventhub.automation.utils.BookingTestData.VIP;

public class BookMultipleTicketsSuccessTest extends BookingTestSupport {

    @Test(description = "Chọn nhiều loại vé cùng lúc và thanh toán thành công qua VNPay")
    public void testBookMultipleTicketsSuccess() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        int vipId = BookingTestData.findTicketTypeId(eventId, VIP);
        int earlyId = BookingTestData.findTicketTypeId(eventId, EARLY_BIRD);
        BookingTestData.requireRemaining(standardId, 2, STANDARD);
        BookingTestData.requireRemaining(vipId, 1, VIP);
        BookingTestData.requireRemaining(earlyId, 1, EARLY_BIRD);

        int standardBefore = BookingTestData.getRemainingQuantity(standardId);
        int vipBefore = BookingTestData.getRemainingQuantity(vipId);
        int earlyBefore = BookingTestData.getRemainingQuantity(earlyId);

        loginAsCustomer();

        // Bước 1: Chọn kết hợp 3 loại vé: 2 Tiêu chuẩn (700k) + 1 VIP (700k) + 1 Early Bird (280k) = 1.680.000 ₫
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        selectTickets(selectPage, tickets(STANDARD, 2, VIP, 1, EARLY_BIRD, 1));

        Assert.assertEquals(selectPage.getSummaryRowAmount(STANDARD), 700_000L, "Thành tiền 2 vé Tiêu chuẩn");
        Assert.assertEquals(selectPage.getSummaryRowAmount(VIP), 700_000L, "Thành tiền 1 vé VIP");
        Assert.assertEquals(selectPage.getSummaryRowAmount(EARLY_BIRD), 280_000L, "Thành tiền 1 vé Early Bird");
        Assert.assertEquals(selectPage.getTotalAmount(), 1_680_000L, "Tổng tiền tạm tính 4 vé phải là 1.680.000 ₫");
        Assert.assertTrue(selectPage.getContinueButtonText().contains("4 vé"), "Nút Tiếp tục phải hiển thị 4 vé");

        // Bước 2: Sang trang xác nhận và hoàn tất thanh toán VNPay
        selectPage.clickContinue();
        BookingCheckoutPage checkoutPage = new BookingCheckoutPage(getDriver()).waitUntilLoaded();
        int bookingId = checkoutPage.getBookingId();
        Assert.assertEquals(checkoutPage.getTotalAmount(), 1_680_000L, "Tổng thanh toán tại checkout");

        VnPaySimulator vnPay = startVnPayPayment(checkoutPage);
        Assert.assertEquals(vnPay.getAmount(), "168000000", "Số tiền gửi sang VNPay (1.680.000 x 100)");
        PaymentResultPage resultPage = completeVnPay(vnPay,
                VnPaySimulator.RESPONSE_SUCCESS, VnPaySimulator.TRANSACTION_SUCCESS);
        resultPage.waitForTitle("Thanh toán thành công!");

        // Bước 3: Kiểm chứng phát hành đủ 4 vé điện tử có 4 mã QR riêng và trừ đúng tồn kho từng loại
        resultPage.clickViewTickets();
        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).waitUntilLoaded();
        Assert.assertEquals(ticketsPage.getTicketCardsCount(), 4, "Phải hiển thị đủ 4 vé điện tử");
        Assert.assertEquals(ticketsPage.getScannableQrCount(), 4, "Phải hiển thị đủ 4 mã QR có thể quét");

        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PAID", "Trạng thái booking phải là PAID");
        Assert.assertEquals(BookingTestData.getBookingTotalAmount(bookingId), 1_680_000L, "Tổng tiền lưu trong CSDL");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 4, "Phải phát hành đủ 4 vé");
        Assert.assertEquals(BookingTestData.countDistinctQrTokens(bookingId), 4, "Mỗi vé phải có 1 mã QR riêng biệt");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), standardBefore - 2, "Kho Tiêu chuẩn giảm 2");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(vipId), vipBefore - 1, "Kho VIP giảm 1");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(earlyId), earlyBefore - 1, "Kho Early Bird giảm 1");
    }
}
