package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.BookingHistoryPage;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC12_07_BookingDetailNavigateBackToEventTest extends BaseTest {

    @Test(description = "TC_UC12_07: Điều hướng từ trang chi tiết booking sang trang chi tiết sự kiện và quay lại lịch sử")
    public void testBookingDetailNavigateBackToEvent() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        BookingHistoryPage historyPage = new BookingHistoryPage(getDriver()).open();
        historyPage.clickFirstBookingDetail();

        BookingDetailPage detailPage = new BookingDetailPage(getDriver()).waitUntilLoaded();

        // 1. Nhấn 'Lịch sử booking' quay lại danh sách
        detailPage.clickBackToHistory();
        historyPage.waitUntilLoaded();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/booking-cua-toi"),
                "Nhấn 'Lịch sử booking' phải quay lại trang /customer/booking-cua-toi");

        // 2. Mở lại chi tiết và nhấn 'Xem sự kiện'
        historyPage.clickFirstBookingDetail();
        detailPage.waitUntilLoaded();
        detailPage.clickBackToEvent();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/events/"),
                "Nhấn 'Xem sự kiện' phải điều hướng sang trang chi tiết sự kiện (/customer/events/{id})");
    }
}

