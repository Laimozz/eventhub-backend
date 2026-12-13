package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.MyTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC13_07_UsedTicketHidesQrCodeTest extends BaseTest {

    @Test(description = "TC_UC13_07: Vé đã sử dụng (USED) ẩn mã QR và không hiển thị nút 'Phóng to mã QR'")
    public void testUsedTicketHidesQrCode() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).open();
        ticketsPage.filterUsedTickets();

        // Phải có ít nhất 1 vé ở trạng thái 'Đã check-in' để thực sự kiểm chứng việc ẩn mã QR
        Assert.assertTrue(ticketsPage.getTicketCardsCount() > 0,
                "Tài khoản kiểm thử phải có ít nhất 1 vé đã check-in (USED) để kiểm chứng ẩn mã QR");
        Assert.assertEquals(ticketsPage.getScannableQrCount(), 0,
                "Vé ở trạng thái 'Đã check-in' không được hiển thị mã QR");
        Assert.assertEquals(ticketsPage.getZoomQrButtonsCount(), 0,
                "Vé ở trạng thái 'Đã check-in' không được hiển thị nút 'Phóng to mã QR'");

        for (String cardText : ticketsPage.getAllTicketCardTexts()) {
            Assert.assertTrue(cardText.contains("Vé đã được sử dụng"),
                    "Thẻ vé đã sử dụng phải hiển thị thông báo 'Vé đã được sử dụng'");
        }
    }
}

