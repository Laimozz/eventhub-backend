package com.eventhub.automation.tests.booking;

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

public class TwoUsersConcurrentLastTicketTest extends BookingTestSupport {

    @Test(description = "Hai khách hàng cùng đặt chiếc vé VIP cuối cùng -> chỉ 1 người giữ vé thành công")
    public void testTwoUsersConcurrentLastTicket() {
        String userA = ConfigurationManager.getCustomerEmail();
        String userB = ConfigurationManager.getSecondCustomerEmail();
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int vipId = BookingTestData.findTicketTypeId(eventId, VIP);
        BookingTestData.setRemainingQuantity(vipId, 1);
        int userBBookingsBefore = BookingTestData.countBookingsOfUser(userB);

        // Bước 1: Khách hàng B mở trang và chọn 1 vé VIP cuối cùng (chưa bấm Tiếp tục)
        loginAs(getDriver(), userB, ConfigurationManager.getCustomerPassword());
        SelectTicketsPage pageB = new SelectTicketsPage(getDriver()).open(eventId);
        Assert.assertEquals(pageB.getAvailabilityBadge(VIP), "Còn 1 vé", "Khách B thấy vé VIP còn 1");
        selectTickets(pageB, tickets(VIP, 1));

        // Bước 2: Khách hàng A trên trình duyệt thứ 2 cùng chọn vé VIP cuối và bấm Tiếp tục trước
        WebDriver browserA = DriverManager.createDriver();
        try {
            loginAs(browserA, userA, ConfigurationManager.getCustomerPassword());
            SelectTicketsPage pageA = new SelectTicketsPage(browserA).open(eventId);
            selectTickets(pageA, tickets(VIP, 1));
            pageA.clickContinue();
            BookingCheckoutPage checkoutA = new BookingCheckoutPage(browserA).waitUntilLoaded();
            Assert.assertEquals(BookingTestData.getBookingStatus(checkoutA.getBookingId()), "PENDING",
                    "Khách A phải giữ chiếc vé cuối cùng thành công");
        } finally {
            browserA.quit();
        }

        // Bước 3: Khách hàng B bấm Tiếp tục -> bị chặn hết vé, không tạo booking và kho không bị âm
        pageB.clickContinue();
        Assert.assertEquals(pageB.waitForSubmitError(), "Số vé còn lại không đủ. Vui lòng chọn lại số lượng.",
                "Thông báo lỗi hết vé cho Khách B");
        pageB.waitForAvailabilityBadge(VIP, "Đã hết vé");
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/book"), "Khách B phải ở lại trang chọn vé");

        Assert.assertEquals(BookingTestData.countBookingsOfUser(userB), userBBookingsBefore,
                "Khách B không được tạo thêm đơn đặt vé");
        Assert.assertEquals(BookingTestData.getRemainingQuantity(vipId), 0,
                "Kho vé VIP còn đúng 0, không bị bán vượt kho");
    }
}

