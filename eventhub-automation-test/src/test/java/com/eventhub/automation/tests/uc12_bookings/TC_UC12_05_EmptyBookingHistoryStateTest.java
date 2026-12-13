package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.pages.BookingHistoryPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC12_05_EmptyBookingHistoryStateTest extends BaseTest {

    @Test(description = "TC_UC12_05: Hiển thị trạng thái danh sách trống khi người dùng chưa có booking nào")
    public void testEmptyBookingHistoryState() {
        String uniqueEmail = "auto_empty_booking_" + System.currentTimeMillis() + "@eventhub.test";
        String password = "EventHub@123";

        // 1. Tạo tài khoản khách hàng mới chưa có booking nào và đăng nhập
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("CUSTOMER", "Khách Hàng Mới UC12", uniqueEmail, "0909123456", password, password);
        new LoginPage(getDriver()).open().login(uniqueEmail, password);

        // 2. Mở trang Booking của tôi
        BookingHistoryPage historyPage = new BookingHistoryPage(getDriver()).open();

        // 3. Xác nhận hiển thị trạng thái trống và nút Khám phá sự kiện
        Assert.assertTrue(historyPage.getTotalSummaryText().contains("0 booking"),
                "Tổng số booking của tài khoản mới phải là 0 booking");
        Assert.assertEquals(historyPage.getBookingCount(), 0,
                "Không được hiển thị thẻ booking nào khi tài khoản chưa đặt vé");
        Assert.assertTrue(historyPage.isEmptyStateDisplayed(),
                "Phải hiển thị thông báo 'Bạn chưa có booking nào'");
        Assert.assertFalse(historyPage.isPaginationDisplayed(),
                "Không hiển thị thanh phân trang khi danh sách trống");
        Assert.assertTrue(historyPage.isExploreEventsLinkDisplayed(),
                "Phải hiển thị nút 'Khám phá sự kiện'");

        // 4. Nhấp 'Khám phá sự kiện' điều hướng sang /customer/explore
        historyPage.clickExploreEvents();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/explore"),
                "Nhấn 'Khám phá sự kiện' phải chuyển sang trang /customer/explore");
    }
}

