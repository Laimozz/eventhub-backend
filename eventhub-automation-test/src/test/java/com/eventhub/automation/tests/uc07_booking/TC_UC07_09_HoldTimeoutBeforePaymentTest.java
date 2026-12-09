package com.eventhub.automation.tests.uc07_booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class TC_UC07_09_HoldTimeoutBeforePaymentTest extends BookingTestSupport {

    // Job hết hạn chạy mỗi 30 giây (app.booking.expiry-delay) và trang tự cập nhật mỗi 5 giây.
    private static final Duration EXPIRY_WAIT = Duration.ofSeconds(90);

    @Test(description = "TC_UC07_09: Hết thời gian giữ chỗ trước khi thanh toán")
    public void testHoldTimeoutBeforePayment() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        BookingTestData.requireRemaining(standardId, 1, STANDARD);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));
        int bookingId = checkoutPage.getBookingId();
        int remainingWhileHeld = BookingTestData.getRemainingQuantity(standardId);
        int holdSeconds = checkoutPage.getHoldSecondsLeft();
        Assert.assertTrue(holdSeconds > 0 && holdSeconds <= 300, "Thời gian giữ vé ban đầu tối đa 5 phút, thực tế: " + holdSeconds + "s");

        // Bước 2: mô phỏng đã chờ quá 5 phút
        BookingTestData.expireHold(bookingId);
        getDriver().navigate().refresh();
        checkoutPage.waitUntilLoaded();
        // Đồng hồ chỉ hiển thị khi booking còn PENDING; job hết hạn có thể đã chạy ngay sau khi tải lại.
        if (checkoutPage.isHoldNoticeDisplayed()) {
            checkoutPage.waitForHoldTimer("00:00");
            Assert.assertTrue(checkoutPage.getHoldNoticeText().contains("Đã hết thời gian thanh toán"),
                    "Thông báo hết thời gian thanh toán");
        }

        // Bước 3: thử thanh toán
        checkoutPage.setConfirmChecked(true);
        Assert.assertFalse(checkoutPage.isPayButtonEnabled(),
                "Nút 'Thanh toán qua VNPay' phải bị vô hiệu hóa khi đã hết thời gian giữ vé");

        // Bước 4: booking hết hạn, vé được hoàn trả kho
        Assert.assertTrue(checkoutPage.waitForExpired(EXPIRY_WAIT),
                "Booking phải chuyển sang Hết hạn và hiển thị nút 'Chọn vé lại' trong " + EXPIRY_WAIT.toSeconds() + " giây");
        Assert.assertTrue(checkoutPage.isExpiredBadgeDisplayed(), "Phải hiển thị trạng thái 'Hết hạn'");
        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "EXPIRED", "Trạng thái booking trong CSDL");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), remainingWhileHeld + 1,
                "Vé đã giữ phải được hoàn trả vào kho");
    }
}
