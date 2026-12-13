package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerBookingsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC21_05_OrganizerBookingsPaginationTest extends OrganizerBookingsTestSupport {

    @Test(description = "TC_UC21_05: Kiểm tra phân trang danh sách đơn đặt vé (Trước / Sau)")
    public void testOrganizerBookingsPagination() {
        int totalBookings = countBookingsForOrganizer(ConfigurationManager.getOrganizerEmail());
        Assert.assertTrue(totalBookings > 10,
                "Organizer kiểm thử phải có nhiều hơn 10 đơn đặt vé để xuất hiện phân trang, thực tế: " + totalBookings);

        loginAsOrganizer();
        OrganizerBookingsPage page = new OrganizerBookingsPage(getDriver()).open();

        // Trang 1
        Assert.assertTrue(page.isPaginationDisplayed(), "Thanh phân trang phải hiển thị khi có nhiều hơn 1 trang");
        Assert.assertTrue(page.getPaginationText().contains("Trang 1 /"),
                "Ban đầu phải ở Trang 1, thực tế: " + page.getPaginationText());
        Assert.assertEquals(page.getBookingRowCount(), 10, "Trang 1 phải hiển thị đúng 10 đơn đặt vé");
        Assert.assertFalse(page.isPrevPageEnabled(), "Nút 'Trước' phải bị vô hiệu hóa ở trang 1");
        Assert.assertTrue(page.isNextPageEnabled(), "Nút 'Sau' phải được bật ở trang 1");

        // Sang Trang 2
        page.clickNextPage();
        Assert.assertTrue(page.getPaginationText().contains("Trang 2 /"),
                "Phải chuyển sang Trang 2, thực tế: " + page.getPaginationText());
        Assert.assertTrue(page.getBookingRowCount() > 0, "Trang 2 phải hiển thị các đơn đặt vé tiếp theo");
        Assert.assertTrue(page.isPrevPageEnabled(), "Nút 'Trước' phải được bật ở trang 2");

        // Quay lại Trang 1
        page.clickPrevPage();
        Assert.assertTrue(page.getPaginationText().contains("Trang 1 /"),
                "Phải quay về Trang 1 thành công");
    }
}

