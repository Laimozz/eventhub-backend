package com.eventhub.automation.tests.uc12_bookings;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingDetailPage;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC12_06_BookingDetailUnauthorizedAccessTest extends BaseTest {

    @Test(description = "TC_UC12_06: Từ chối truy cập khi xem chi tiết booking không thuộc tài khoản của người dùng")
    public void testBookingDetailUnauthorizedAccess() {
        // Lấy 1 booking hợp lệ thuộc tài khoản khác (demo20.customer2@example.test)
        int otherCustomerBookingId = BookingTestData.findLatestBookingIdByEmailAndStatus(
                "demo20.customer2@example.test", "PAID");

        // Đăng nhập bằng demo20.customer1@example.test
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        // Cố truy cập trực tiếp URL chi tiết booking của người khác
        BookingDetailPage detailPage = new BookingDetailPage(getDriver()).openById(otherCustomerBookingId);
        String alertText = detailPage.waitForErrorState();

        Assert.assertFalse(detailPage.isLoaded(),
                "Không được hiển thị nội dung chi tiết booking của tài khoản khác");
        Assert.assertTrue(alertText.contains("Chưa thể tải thông tin")
                        || alertText.contains("không có quyền truy cập")
                        || alertText.contains("Không tìm thấy"),
                "Phải hiển thị thông báo từ chối truy cập, thực tế: " + alertText);
    }
}

