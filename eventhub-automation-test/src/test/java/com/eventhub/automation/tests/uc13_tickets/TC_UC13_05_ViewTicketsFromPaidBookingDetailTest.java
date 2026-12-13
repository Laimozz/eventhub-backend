package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.MyTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC13_05_ViewTicketsFromPaidBookingDetailTest extends BaseTest {

    @Test(description = "TC_UC13_05: Mở danh sách vé điện tử trực tiếp từ trang Chi tiết booking đã thanh toán (PAID)")
    public void testViewTicketsFromPaidBookingDetail() {
        String email = ConfigurationManager.getCustomerEmail();
        int paidBookingId = BookingTestData.findLatestBookingIdByEmailAndStatus(email, "PAID");
        int expectedTickets = BookingTestData.countIssuedTickets(paidBookingId);
        Assert.assertTrue(expectedTickets > 0,
                "Booking PAID #" + paidBookingId + " phải có ít nhất 1 vé đã phát hành trong CSDL");

        new LoginPage(getDriver()).open().login(email, ConfigurationManager.getCustomerPassword());

        BookingDetailPage detailPage = new BookingDetailPage(getDriver())
                .openById(paidBookingId)
                .waitUntilLoaded();

        Assert.assertTrue(detailPage.isQrButtonAvailable(),
                "Trang chi tiết booking PAID phải hiển thị nút 'Xem vé điện tử / QR'");
        detailPage.clickQrButton();

        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/bookings/" + paidBookingId + "/tickets"),
                "Phải điều hướng sang đúng đường dẫn /customer/bookings/" + paidBookingId + "/tickets");
        Assert.assertEquals(ticketsPage.getTicketCardsCount(), expectedTickets,
                "Số lượng thẻ vé hiển thị phải khớp số vé đã phát hành của booking #" + paidBookingId);
    }
}

