package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.pages.OrganizerBookingsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC21_03_SearchBookingsAndEmptyFilterResultTest extends OrganizerBookingsTestSupport {

    @Test(description = "TC_UC21_03: Tìm kiếm booking và lọc khoảng ngày không khớp hiển thị danh sách trống")
    public void testSearchBookingsAndEmptyFilterResult() {
        loginAsOrganizer();
        OrganizerBookingsPage page = new OrganizerBookingsPage(getDriver()).open();

        // 1. Tìm kiếm với từ khóa không tồn tại -> danh sách trống (Ngoại lệ 2.2)
        page.searchKeyword("KhachHangKhongTonTai_UC21_XYZ");
        Assert.assertEquals(page.getBookingRowCount(), 0, "Từ khóa không khớp phải trả về 0 dòng booking");
        Assert.assertTrue(page.isEmptyStateDisplayed(),
                "Phải hiển thị thông báo 'Không có đơn đặt vé nào phù hợp với bộ lọc hiện tại'");

        // 2. Xóa bộ lọc rồi lọc theo khoảng ngày trong quá khứ xa không có booking
        page.clickResetFilters();
        page.setDateRange("2020-01-01", "2020-01-02");
        Assert.assertEquals(page.getBookingRowCount(), 0, "Khoảng ngày không có dữ liệu phải trả về 0 dòng");
        Assert.assertTrue(page.isEmptyStateDisplayed(),
                "Phải hiển thị danh sách trống khi khoảng ngày lọc không khớp đơn nào");
    }
}

