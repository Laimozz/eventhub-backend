package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC12_04_ViewExpiredBookingDetailTest extends BaseTest {

    @Test(description = "TC_UC12_04: Xem chi tiết booking đã hết hạn (EXPIRED) không hiển thị nút xem vé QR hay tiếp tục thanh toán")
    public void testViewExpiredBookingDetail() {
        String email = ConfigurationManager.getCustomerEmail();
        int expiredBookingId = BookingTestData.findLatestBookingIdByEmailAndStatus(email, "EXPIRED");
        String expectedCode = String.format("EH-%06d", expiredBookingId);

        new LoginPage(getDriver()).open().login(email, ConfigurationManager.getCustomerPassword());

        BookingDetailPage detailPage = new BookingDetailPage(getDriver())
                .openById(expiredBookingId)
                .waitUntilLoaded();

        Assert.assertTrue(detailPage.getBookingTitle().contains(expectedCode),
                "Tiêu đề phải hiển thị mã booking " + expectedCode);
        Assert.assertEquals(detailPage.getBookingStatusText(), "Hết hạn",
                "Trạng thái booking EXPIRED phải hiển thị 'Hết hạn'");
        Assert.assertFalse(detailPage.isQrButtonAvailable(),
                "Booking đã hết hạn không được hiển thị nút 'Xem vé điện tử / QR'");
        Assert.assertFalse(detailPage.isContinuePaymentLinkDisplayed(),
                "Booking đã hết hạn không được hiển thị nút 'Tiếp tục thanh toán'");
        Assert.assertTrue(detailPage.isEventSummaryDisplayed(), "Vẫn phải hiển thị thông tin sự kiện");
        Assert.assertTrue(detailPage.getTicketRowCount() > 0, "Vẫn phải hiển thị bảng chi tiết vé đã chọn");
        Assert.assertTrue(detailPage.isPaymentSectionDisplayed(), "Vẫn phải hiển thị khu vực thông tin thanh toán");
    }
}

