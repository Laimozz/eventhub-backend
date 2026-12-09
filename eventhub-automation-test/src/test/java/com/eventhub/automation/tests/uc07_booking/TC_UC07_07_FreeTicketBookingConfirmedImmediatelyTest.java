package com.eventhub.automation.tests.uc07_booking;

import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.eventhub.automation.utils.BookingTestData.FREE_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class TC_UC07_07_FreeTicketBookingConfirmedImmediatelyTest extends BookingTestSupport {

    private static final Pattern FREE_SUCCESS_URL = Pattern.compile("/customer/bookings/(\\d+)\\?success=1");

    @Test(description = "TC_UC07_07: Đặt vé miễn phí (0 ₫) được xác nhận ngay, không chuyển sang VNPay")
    public void testFreeTicketBookingConfirmedImmediately() {
        int eventId = BookingTestData.findBookableEventId(FREE_EVENT);
        BookingTestData.requireRemaining(BookingTestData.findTicketTypeId(eventId, STANDARD), 1, STANDARD);

        loginAsCustomer();
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        selectTickets(selectPage, tickets(STANDARD, 1));
        Assert.assertEquals(selectPage.getTotalAmount(), 0L, "Tổng tiền tạm tính của vé miễn phí");
        selectPage.clickContinue();

        new WebDriverWait(getDriver(), Duration.ofSeconds(15))
                .until(ExpectedConditions.urlMatches(FREE_SUCCESS_URL.pattern()));
        String url = getDriver().getCurrentUrl();
        Assert.assertFalse(url.contains("/checkout") || url.contains("vnpayment"), "Không được qua checkout hoặc VNPay: " + url);
        Matcher matcher = FREE_SUCCESS_URL.matcher(url);
        Assert.assertTrue(matcher.find());
        int bookingId = Integer.parseInt(matcher.group(1));

        BookingDetailPage detailPage = new BookingDetailPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(detailPage.isFreeBookingSuccessDisplayed(), "Phải hiển thị 'Đặt vé thành công!'");
        Assert.assertTrue(detailPage.getFreeBookingSuccessMessage().startsWith("Vé miễn phí của bạn đã được phát hành"),
                "Thông điệp xác nhận vé miễn phí");
        Assert.assertEquals(detailPage.getBookingStatusText(), "Đã thanh toán", "Trạng thái booking");
        Assert.assertTrue(detailPage.isQrButtonAvailable(), "Phải có nút 'Xem vé điện tử / QR'");

        Assert.assertEquals(BookingTestData.getBookingStatus(bookingId), "PAID", "Trạng thái booking trong CSDL");
        Assert.assertEquals(BookingTestData.getBookingTotalAmount(bookingId), 0L, "Tổng tiền booking");
        Assert.assertEquals(BookingTestData.countIssuedTickets(bookingId), 1, "Số vé được phát hành");
    }
}
