package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.driver.DriverManager;
import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.VIP;

public class TC_UC11_10_ConcurrentLastTicketPurchaseTest extends BookingTestSupport {

    @Test(description = "TC_UC11_10: Hai khách hàng cùng mua vé cuối cùng (Concurrency)")
    public void testConcurrentLastTicketPurchase() {
        String userA = ConfigurationManager.getCustomerEmail();
        String userB = ConfigurationManager.getSecondCustomerEmail();
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int vipId = BookingTestData.findTicketTypeId(eventId, VIP);
        BookingTestData.setRemainingQuantity(vipId, 1);
        int userBBookingsBefore = BookingTestData.countBookingsOfUser(userB);

        // Bước 1: User B (trình duyệt chính) mở trang và chọn vé VIP cuối cùng, chưa tiếp tục
        loginAs(getDriver(), userB, ConfigurationManager.getCustomerPassword());
        SelectTicketsPage pageB = new SelectTicketsPage(getDriver()).open(eventId);
        Assert.assertEquals(pageB.getAvailabilityBadge(VIP), "Còn 1 vé", "User B thấy vé VIP còn 1");
        selectTickets(pageB, tickets(VIP, 1));

        // Bước 2: User A ở trình duyệt khác giữ vé trước
        WebDriver browserA = DriverManager.createDriver();
        try {
            loginAs(browserA, userA, ConfigurationManager.getCustomerPassword());
            SelectTicketsPage pageA = new SelectTicketsPage(browserA).open(eventId);
            selectTickets(pageA, tickets(VIP, 1));
            pageA.clickContinue();
            BookingCheckoutPage checkoutA = new BookingCheckoutPage(browserA).waitUntilLoaded();
            Assert.assertEquals(BookingTestData.getBookingStatus(checkoutA.getBookingId()), "PENDING",
                    "User A phải giữ vé thành công");
        } finally {
            browserA.quit();
        }

        // Bước 3: User B nhấn Tiếp tục trên trang đã mở từ trước
        pageB.clickContinue();
        Assert.assertEquals(pageB.waitForSubmitError(), "Số vé còn lại không đủ. Vui lòng chọn lại số lượng.",
                "Thông báo lỗi cho User B");
        pageB.waitForAvailabilityBadge(VIP, "Đã hết vé");
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/book"), "User B phải ở lại trang chọn vé");

        Assert.assertEquals(BookingTestData.countBookingsOfUser(userB), userBBookingsBefore, "User B không có booking mới");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(vipId), 0, "Kho vé VIP còn 0, không bị âm (không overselling)");
    }
}
