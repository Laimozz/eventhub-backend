package com.eventhub.automation.tests.organizer_bookings;

import com.eventhub.automation.pages.OrganizerBookingsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FilterBookingsByEventAndStatusTest extends OrganizerBookingsTestSupport {

    @Test(description = "Lọc danh sách booking theo Sự kiện, theo Trạng thái và đặt lại bộ lọc")
    public void testFilterBookingsByEventAndStatus() {
        loginAsOrganizer();
        OrganizerBookingsPage page = new OrganizerBookingsPage(getDriver()).open();
        String initialSummary = page.getTotalFoundText();

        // 1. Lọc theo trạng thái "Đã thanh toán"
        page.filterByStatusLabel("Đã thanh toán");
        Assert.assertTrue(page.isResetFilterButtonDisplayed(), "Phải hiển thị nút 'Xóa bộ lọc' khi đang lọc");
        Assert.assertTrue(page.getBookingRowCount() > 0, "Phải hiển thị các đơn ở trạng thái Đã thanh toán");

        // 2. Kết hợp lọc theo Sự kiện đầu tiên trong dropdown
        page.selectFirstEventOption();
        Assert.assertTrue(page.isResetFilterButtonDisplayed());

        // 3. Nhấn "Xóa bộ lọc" -> khôi phục tổng số đơn ban đầu
        page.clickResetFilters();
        Assert.assertEquals(page.getTotalFoundText(), initialSummary,
                "Sau khi xóa bộ lọc phải khôi phục lại tổng số đơn đặt vé ban đầu");
    }
}

