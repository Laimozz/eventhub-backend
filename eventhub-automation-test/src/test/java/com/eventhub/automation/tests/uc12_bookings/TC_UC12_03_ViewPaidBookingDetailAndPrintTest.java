package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.BookingHistoryPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class TC_UC12_03_ViewPaidBookingDetailAndPrintTest extends BaseTest {

    @Test(description = "TC_UC12_03: Xem chi tiết booking đã thanh toán (PAID) đầy đủ thông tin và nhấn nút 'In thông tin'")
    public void testViewPaidBookingDetailAndPrint() {
        String email = ConfigurationManager.getCustomerEmail();
        int paidBookingId = BookingTestData.findLatestBookingIdByEmailAndStatus(email, "PAID");
        String expectedCode = String.format("EH-%06d", paidBookingId);

        new LoginPage(getDriver()).open().login(email, ConfigurationManager.getCustomerPassword());

        BookingHistoryPage historyPage = new BookingHistoryPage(getDriver()).open();
        historyPage.clickBookingDetailById(paidBookingId);

        BookingDetailPage detailPage = new BookingDetailPage(getDriver()).waitUntilLoaded();

        // 1. Mã booking, ngày đặt và trạng thái
        Assert.assertTrue(detailPage.getBookingTitle().contains(expectedCode),
                "Tiêu đề phải hiển thị mã booking " + expectedCode);
        Assert.assertTrue(detailPage.getBookingDateText().contains("Ngày đặt:"),
                "Phải hiển thị ngày đặt booking");
        Assert.assertEquals(detailPage.getBookingStatusText(), "Đã thanh toán",
                "Trạng thái booking PAID phải hiển thị 'Đã thanh toán'");

        // 2. Thông tin sự kiện và bảng chi tiết vé (4 cột: LOẠI VÉ, SỐ LƯỢNG, ĐƠN GIÁ, THÀNH TIỀN)
        Assert.assertTrue(detailPage.isEventSummaryDisplayed(), "Phải hiển thị thẻ thông tin sự kiện");
        List<String> headers = detailPage.getTicketTableHeaders();
        Assert.assertEquals(headers, List.of("LOẠI VÉ", "SỐ LƯỢNG", "ĐƠN GIÁ", "THÀNH TIỀN"),
                "Bảng chi tiết vé phải có đủ 4 cột chuẩn");
        Assert.assertTrue(detailPage.getTicketRowCount() > 0, "Bảng chi tiết vé phải có ít nhất 1 dòng loại vé");
        Assert.assertFalse(detailPage.getTotalAmount().isEmpty(), "Tổng thanh toán phải hiển thị");

        // 3. Thông tin thanh toán (đơn PAID bắt buộc phải có thông tin giao dịch thanh toán)
        Assert.assertTrue(detailPage.isPaymentSectionDisplayed(), "Phải hiển thị khu vực 'Thông tin thanh toán'");
        String paymentText = detailPage.getPaymentSectionText();
        Assert.assertTrue(paymentText.contains("Phương thức")
                        && paymentText.contains("Trạng thái")
                        && paymentText.contains("Số tiền"),
                "Booking đã thanh toán (PAID) phải hiển thị đầy đủ Phương thức, Trạng thái và Số tiền thanh toán, thực tế: "
                        + paymentText);

        // 4. Nút 'In thông tin' kích hoạt window.print()
        Assert.assertTrue(detailPage.isPrintButtonDisplayed(), "Phải hiển thị nút 'In thông tin'");
        Assert.assertTrue(detailPage.clickPrintAndVerifyTriggered(),
                "Nhấn nút 'In thông tin' phải kích hoạt lệnh in trang (window.print)");
    }
}

