package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.MyTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC13_02_ZoomAndCloseTicketQrModalTest extends BaseTest {

    @Test(description = "TC_UC13_02: Phóng to mã QR của vé còn hiệu lực và kiểm tra đầy đủ thông tin trong hộp thoại QR")
    public void testZoomAndCloseTicketQrModal() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).open();
        ticketsPage.filterValidTickets();

        Assert.assertTrue(ticketsPage.getTicketCardsCount() > 0,
                "Tài khoản kiểm thử phải có ít nhất 1 vé chưa sử dụng");
        Assert.assertTrue(ticketsPage.getScannableQrCount() > 0,
                "Vé còn hiệu lực phải hiển thị mã QR có thể quét");
        Assert.assertTrue(ticketsPage.getZoomQrButtonsCount() > 0,
                "Vé còn hiệu lực phải có nút 'Phóng to mã QR'");

        // Mở hộp thoại phóng to QR
        ticketsPage.clickZoomFirstQr();
        Assert.assertTrue(ticketsPage.isQrDialogDisplayed(), "Hộp thoại phóng to mã QR phải hiển thị");
        Assert.assertEquals(ticketsPage.getQrDialogTitle(), "QR vé điện tử",
                "Tiêu đề hộp thoại phải là 'QR vé điện tử'");
        Assert.assertTrue(ticketsPage.isZoomedQrSvgDisplayed(),
                "Phải hiển thị mã QR SVG phóng to bên trong hộp thoại");
        String dialogText = ticketsPage.getQrDialogText();
        Assert.assertTrue(dialogText.contains("Xuất trình mã QR của bạn tại cổng soát vé"),
                "Hộp thoại phải hiển thị hướng dẫn xuất trình và bảo mật mã QR");

        // Đóng hộp thoại QR
        ticketsPage.closeQrDialog();
        Assert.assertFalse(ticketsPage.isQrDialogDisplayed(),
                "Hộp thoại phóng to mã QR phải đóng lại sau khi nhấn 'Đóng mã QR'");
    }
}

