package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.MyTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC13_06_NavigateToBookingDetailFromTicketCardTest extends BaseTest {

    @Test(description = "TC_UC13_06: Điều hướng từ thẻ vé điện tử sang trang Chi tiết booking tương ứng")
    public void testNavigateToBookingDetailFromTicketCard() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).open();
        Assert.assertTrue(ticketsPage.getTicketCardsCount() > 0, "Phải có ít nhất 1 vé điện tử để kiểm thử");

        ticketsPage.clickFirstBookingDetailLink();

        BookingDetailPage detailPage = new BookingDetailPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/bookings/"),
                "Nhấn 'Chi tiết booking' trên thẻ vé phải chuyển sang /customer/bookings/{id}");
        Assert.assertTrue(detailPage.getBookingTitle().contains("Chi tiết booking EH-"),
                "Trang chi tiết booking phải hiển thị đúng mã đơn hàng EH-xxxxxx");
    }
}

