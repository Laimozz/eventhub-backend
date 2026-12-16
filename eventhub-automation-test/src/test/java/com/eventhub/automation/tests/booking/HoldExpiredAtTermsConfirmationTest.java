package com.eventhub.automation.tests.booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class HoldExpiredAtTermsConfirmationTest extends BookingTestSupport {

    // Job hết hạn chạy theo app.booking.expiry-delay (5s khi test nhanh / 30s mặc định) và trang tự cập nhật mỗi 5s.
    private static final Duration EXPIRY_WAIT = Duration.ofSeconds(90);

    @Test(description = "Hết thời gian chờ giữ vé ở đoạn đồng ý điều khoản trước khi sang VNPay")
    public void testHoldExpiredAtTermsConfirmation() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int standardId = BookingTestData.findTicketTypeId(eventId, STANDARD);
        BookingTestData.requireRemaining(standardId, 1, STANDARD);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));
        int bookingId = checkoutPage.getBookingId();
        int remainingWhileHeld = BookingTestData.getRemainingQuantity(standardId);
        int holdSeconds = checkoutPage.getHoldSecondsLeft();
        Assert.assertTrue(holdSeconds > 0 && holdSeconds <= 300,
                "Thời gian giữ vé ban đầu phải hợp lệ (tối đa 5 phút), thực tế: " + holdSeconds + "s");

        // Bước 1: Dừng ở màn hình đồng ý điều khoản chờ hết thời gian giữ vé.
        // Nếu hệ thống đang cấu hình giữ vé ngắn (<= 30s, ví dụ 10s), test chờ đếm ngược thật 100% trên giao diện.
        // Nếu hệ thống giữ vé 5 phút (mặc định), mới tua nhanh hạn giữ vé trong DB để không phải chờ 5 phút.
        if (holdSeconds <= 30) {
            checkoutPage.waitForHoldTimerOrExpired(Duration.ofSeconds(holdSeconds + 15L));
        } else {
            BookingTestData.expireHold(bookingId);
            getDriver().navigate().refresh();
            checkoutPage.waitUntilLoaded();
            checkoutPage.waitForHoldTimerOrExpired(Duration.ofSeconds(15));
        }

        // Bước 2: Nếu kịp bắt khoảnh khắc vừa chạm 00:00 (chưa kịp chuyển sang Hết hạn), kiểm tra thông báo hết giờ.
        // Luôn thử tích đồng ý điều khoản và xác nhận nút 'Thanh toán qua VNPay' vẫn bị khóa.
        String holdNoticeText = checkoutPage.getHoldNoticeTextIfDisplayed();
        if (!holdNoticeText.isEmpty()) {
            Assert.assertTrue(holdNoticeText.contains("Đã hết thời gian thanh toán"),
                    "Phải hiển thị thông báo đã hết thời gian thanh toán, thực tế: " + holdNoticeText);
        }
        checkoutPage.setConfirmChecked(true);
        Assert.assertFalse(checkoutPage.isPayButtonEnabled(),
                "Nút 'Thanh toán qua VNPay' phải bị khóa khi đã hết hạn giữ vé dù đã tích điều khoản");

        // Bước 3: Đơn tự chuyển sang Hết hạn, không phát hành vé và hoàn trả 1 vé về kho
        Assert.assertTrue(checkoutPage.waitForExpired(EXPIRY_WAIT),
                "Đơn phải chuyển sang Hết hạn và hiện nút 'Chọn vé lại'");
        Assert.assertTrue(checkoutPage.isExpiredBadgeDisplayed(), "Phải hiển thị nhãn 'Hết hạn'");
        Assert.assertEquals(waitForDbStatus(bookingId, "EXPIRED", EXPIRY_WAIT), "EXPIRED",
                "Trạng thái đơn trong CSDL phải là EXPIRED");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 0,
                "Không được phát hành vé khi đơn hết hạn giữ chỗ");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(standardId), remainingWhileHeld + 1,
                "1 vé đã giữ phải được hoàn trả lại kho");
    }

    private String waitForDbStatus(int bookingId, String expectedStatus, Duration timeout) {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        String status = BookingTestData.getBookingStatus(bookingId);
        while (!expectedStatus.equals(status) && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            status = BookingTestData.getBookingStatus(bookingId);
        }
        return status;
    }
}
