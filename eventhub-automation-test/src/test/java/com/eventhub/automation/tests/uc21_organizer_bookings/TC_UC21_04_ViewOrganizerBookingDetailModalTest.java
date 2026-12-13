package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.pages.OrganizerBookingsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Locale;

public class TC_UC21_04_ViewOrganizerBookingDetailModalTest extends OrganizerBookingsTestSupport {

    @Test(description = "TC_UC21_04: Mở modal chi tiết booking hiển thị đủ thông tin khách hàng, sự kiện, loại vé và đóng modal")
    public void testViewOrganizerBookingDetailModal() {
        loginAsOrganizer();
        OrganizerBookingsPage page = new OrganizerBookingsPage(getDriver()).open();
        Assert.assertTrue(page.getBookingRowCount() > 0, "Phải có ít nhất 1 đơn đặt vé để xem chi tiết");

        // Mở modal chi tiết của đơn đầu tiên
        page.clickFirstBookingDetail();
        Assert.assertTrue(page.isDetailModalDisplayed(), "Modal 'Chi tiết Đơn đặt vé' phải hiển thị");

        String modalText = page.getDetailModalText();
        String normalizedModalText = modalText.toLowerCase(Locale.ROOT);
        Assert.assertTrue(normalizedModalText.contains("chi tiết đơn đặt vé"),
                "Phải có tiêu đề 'Chi tiết Đơn đặt vé'");
        Assert.assertTrue(normalizedModalText.contains("thông tin khách hàng") && normalizedModalText.contains("email:"),
                "Phải hiển thị đầy đủ thông tin khách hàng");
        Assert.assertTrue(normalizedModalText.contains("thông tin sự kiện") && normalizedModalText.contains("tổng tiền đơn:"),
                "Phải hiển thị đầy đủ thông tin sự kiện và tổng tiền đơn");
        Assert.assertTrue(normalizedModalText.contains("loại vé đã đặt"),
                "Phải hiển thị bảng danh sách loại vé đã đặt");

        // Đóng modal
        page.closeDetailModal();
        Assert.assertFalse(page.isDetailModalDisplayed(), "Modal chi tiết phải đóng lại sau khi nhấn nút Đóng");
    }
}

