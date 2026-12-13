package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerBookingsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class TC_UC21_01_ViewOrganizerBookingsListAndKpiTest extends OrganizerBookingsTestSupport {

    @Test(description = "TC_UC21_01: Ban tổ chức mở 'Quản lý Booking', xem KPI tổng quan và danh sách đơn đặt vé khớp CSDL")
    public void testViewOrganizerBookingsListAndKpi() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int expectedTotal = countBookingsForOrganizer(organizerEmail);
        Assert.assertTrue(expectedTotal > 0, "Organizer kiểm thử phải có ít nhất 1 đơn đặt vé trong CSDL");

        loginAsOrganizer();
        OrganizerBookingsPage page = new OrganizerBookingsPage(getDriver()).open();

        Assert.assertTrue(page.isLoaded(), "Trang 'Quản lý Booking' phải tải thành công");
        Assert.assertEquals(page.getKpiCardCount(), 5,
                "Phải hiển thị đủ 5 thẻ KPI tổng quan (Tổng số đơn, Doanh thu, Đã thanh toán, Chờ thanh toán, Đã hủy/Hết hạn)");
        Assert.assertTrue(page.getTotalFoundText().contains(String.valueOf(expectedTotal)),
                "Tổng số đơn tìm thấy phải khớp CSDL (" + expectedTotal + "), thực tế: " + page.getTotalFoundText());

        Assert.assertEquals(
                page.getTableHeaderTexts(),
                List.of("Mã đơn", "Khách hàng", "Sự kiện", "Số vé", "Tổng tiền", "Trạng thái", "Ngày đặt", "Thao tác"),
                "Bảng quản lý booking phải có đủ 8 cột chuẩn");
        Assert.assertEquals(page.getBookingRowCount(), Math.min(10, expectedTotal),
                "Trang 1 phải hiển thị đúng số lượng booking (tối đa 10 đơn/trang)");
    }
}

