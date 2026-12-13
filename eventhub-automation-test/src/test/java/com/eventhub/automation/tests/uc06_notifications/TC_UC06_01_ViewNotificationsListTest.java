package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.NotificationsPage;
import com.eventhub.automation.utils.NotificationTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC06_01_ViewNotificationsListTest extends NotificationTestSupport {

    @Test(description = "TC_UC06_01: Mở trang Thông báo từ biểu tượng chuông, hiển thị đủ tiêu đề, nội dung, thời gian và phân biệt Chưa đọc / Đã đọc")
    public void testViewNotificationsList() {
        String email = ConfigurationManager.getCustomerEmail();
        requireSeedAccount(email, "CUSTOMER");

        long ts = System.currentTimeMillis();
        String unreadTitle = "Thông báo chưa đọc Auto " + ts;
        String unreadContent = "Nội dung thông báo chưa đọc mới nhất.";
        String readTitle = "Thông báo đã đọc Auto " + ts;
        String readContent = "Nội dung thông báo đã đọc.";
        NotificationTestData.insertNotification(email, readTitle, readContent, "SYSTEM", true);
        NotificationTestData.insertNotification(email, unreadTitle, unreadContent, "BOOKING", false);
        int expectedUnread = NotificationTestData.countUnread(email);

        // Bước 1: Đăng nhập và kiểm tra badge chuông hiển thị đúng số chưa đọc
        loginAs(email, ConfigurationManager.getCustomerPassword(), "/customer");
        NotificationsPage page = new NotificationsPage(getDriver());
        waitForBellBadgeCount(page, expectedUnread);

        // Bước 2: Nhấn chuông mở /customer/thong-bao và kiểm tra tiêu đề, nội dung, thời gian, trạng thái
        openNotificationsViaBell("/customer/thong-bao");
        Assert.assertTrue(page.getNotificationsCount() >= 2, "Phải hiển thị ít nhất 2 thông báo vừa tạo");

        Assert.assertTrue(page.isCardUnread(unreadTitle), "Thông báo chưa đọc phải có class unread nổi bật");
        Assert.assertEquals(page.getStatusLabelOfTitle(unreadTitle), "Chưa đọc", "Nhãn trạng thái chưa đọc");
        Assert.assertEquals(page.getContentOfTitle(unreadTitle), unreadContent, "Nội dung thông báo chưa đọc phải hiển thị chính xác");
        Assert.assertFalse(page.getTimeOfTitle(unreadTitle).isEmpty(), "Thời gian thông báo chưa đọc phải được hiển thị");
        Assert.assertTrue(page.hasMarkReadButtonForTitle(unreadTitle), "Thông báo chưa đọc phải có nút 'Đánh dấu đã đọc'");

        Assert.assertFalse(page.isCardUnread(readTitle), "Thông báo đã đọc không được có class unread");
        Assert.assertEquals(page.getStatusLabelOfTitle(readTitle), "Đã đọc", "Nhãn trạng thái đã đọc");
        Assert.assertEquals(page.getContentOfTitle(readTitle), readContent, "Nội dung thông báo đã đọc phải hiển thị chính xác");
        Assert.assertFalse(page.getTimeOfTitle(readTitle).isEmpty(), "Thời gian thông báo đã đọc phải được hiển thị");
        Assert.assertFalse(page.hasMarkReadButtonForTitle(readTitle), "Thông báo đã đọc không có nút 'Đánh dấu đã đọc'");
    }
}
