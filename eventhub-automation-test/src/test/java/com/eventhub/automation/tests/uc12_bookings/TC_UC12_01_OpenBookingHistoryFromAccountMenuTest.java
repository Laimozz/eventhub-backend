package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingHistoryPage;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC12_01_OpenBookingHistoryFromAccountMenuTest extends BaseTest {

    @Test(description = "TC_UC12_01: Mở 'Booking của tôi' từ menu Tài khoản và kiểm tra thông tin danh sách lịch sử booking")
    public void testOpenBookingHistoryFromAccountMenu() {
        String email = ConfigurationManager.getCustomerEmail();
        int expectedTotal = BookingTestData.countBookingsByEmail(email);
        Assert.assertTrue(expectedTotal > 0, "Tài khoản kiểm thử phải có ít nhất 1 booking trong CSDL");

        new LoginPage(getDriver()).open().login(email, ConfigurationManager.getCustomerPassword());

        // Bước 1-2: Mở menu Tài khoản và xác nhận đầy đủ các mục điều hướng
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        header.openAccountMenu();
        Assert.assertTrue(header.isMyBookingsItemDisplayed(), "Menu Tài khoản phải có mục 'Booking của tôi'");
        Assert.assertTrue(header.isMyTicketsItemDisplayed(), "Menu Tài khoản phải có mục 'Vé của tôi'");
        Assert.assertTrue(header.isChangePasswordItemDisplayed(), "Menu Tài khoản phải có mục 'Đổi mật khẩu'");
        Assert.assertTrue(header.isLogoutItemDisplayed(), "Menu Tài khoản phải có mục 'Đăng xuất'");

        // Bước 3: Chọn "Booking của tôi"
        header.clickMyBookingsMenuItem();
        BookingHistoryPage historyPage = new BookingHistoryPage(getDriver()).waitUntilLoaded();

        // Bước 4: Kiểm tra URL, tổng số booking và thông tin hiển thị trên thẻ booking
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/booking-cua-toi"),
                "Phải điều hướng đến trang /customer/booking-cua-toi");
        Assert.assertTrue(historyPage.getTotalSummaryText().contains(expectedTotal + " booking"),
                "Tổng số booking phải khớp với CSDL (" + expectedTotal + ")");
        Assert.assertTrue(historyPage.getBookingCount() > 0,
                "Danh sách lịch sử phải hiển thị ít nhất 1 thẻ booking");

        String firstCard = historyPage.getFirstBookingCardText();
        Assert.assertTrue(firstCard.contains("EH-"), "Thẻ booking phải hiển thị mã booking dạng EH-xxxxxx");
        Assert.assertTrue(firstCard.contains("Ngày đặt:"), "Thẻ booking phải hiển thị ngày đặt");
        Assert.assertTrue(firstCard.contains("Tổng tiền booking"), "Thẻ booking phải hiển thị tổng tiền");
        Assert.assertTrue(firstCard.contains("Xem chi tiết booking"), "Thẻ booking phải có nút 'Xem chi tiết booking'");
    }
}

