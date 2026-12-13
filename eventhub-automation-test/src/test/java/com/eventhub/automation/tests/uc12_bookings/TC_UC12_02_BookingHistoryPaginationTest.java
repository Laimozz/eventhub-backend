package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingHistoryPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC12_02_BookingHistoryPaginationTest extends BaseTest {

    @Test(description = "TC_UC12_02: Kiểm tra thanh phân trang ở cuối danh sách lịch sử booking")
    public void testBookingHistoryPagination() {
        String email = ConfigurationManager.getCustomerEmail();
        int totalBookings = BookingTestData.countBookingsByEmail(email);
        Assert.assertTrue(totalBookings > 10,
                "Tài khoản kiểm thử phải có hơn 10 booking để xuất hiện phân trang, thực tế: " + totalBookings);

        new LoginPage(getDriver()).open().login(email, ConfigurationManager.getCustomerPassword());
        BookingHistoryPage historyPage = new BookingHistoryPage(getDriver()).open();

        // Trang 1: hiển thị đủ 10 booking, nút Trang trước bị vô hiệu hóa, nút Trang sau bật
        Assert.assertTrue(historyPage.isPaginationDisplayed(), "Thanh phân trang phải hiển thị khi có nhiều hơn 1 trang");
        Assert.assertEquals(historyPage.getBookingCount(), 10, "Trang đầu tiên phải hiển thị 10 booking");
        Assert.assertTrue(historyPage.getPaginationText().startsWith("Trang 1 /"),
                "Nhãn phân trang phải bắt đầu bằng 'Trang 1 /', thực tế: " + historyPage.getPaginationText());
        Assert.assertFalse(historyPage.isPrevPageEnabled(), "Nút 'Trang trước' phải bị vô hiệu hóa ở trang 1");
        Assert.assertTrue(historyPage.isNextPageEnabled(), "Nút 'Trang sau' phải được bật ở trang 1");

        // Chuyển sang Trang 2
        historyPage.clickNextPage();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("page=1"),
                "URL phải cập nhật tham số ?page=1 khi sang trang 2");
        Assert.assertTrue(historyPage.getPaginationText().startsWith("Trang 2 /"),
                "Nhãn phân trang phải chuyển sang 'Trang 2 /'");
        Assert.assertEquals(historyPage.getBookingCount(), Math.min(10, totalBookings - 10),
                "Trang 2 phải hiển thị đúng số booking còn lại");
        Assert.assertTrue(historyPage.isPrevPageEnabled(), "Nút 'Trang trước' phải được bật ở trang 2");

        // Quay lại Trang 1
        historyPage.clickPrevPage();
        Assert.assertTrue(historyPage.getPaginationText().startsWith("Trang 1 /"),
                "Phải quay lại Trang 1 thành công");
        Assert.assertEquals(historyPage.getBookingCount(), 10, "Trang 1 phải hiển thị lại đủ 10 booking");
    }
}

