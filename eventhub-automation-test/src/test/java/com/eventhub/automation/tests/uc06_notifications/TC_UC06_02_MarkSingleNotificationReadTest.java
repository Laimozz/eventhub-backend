package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.NotificationsPage;
import com.eventhub.automation.utils.NotificationTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC06_02_MarkSingleNotificationReadTest extends NotificationTestSupport {

    @Test(description = "TC_UC06_02: Đánh dấu một thông báo chưa đọc thành đã đọc và cập nhật số chưa đọc")
    public void testMarkSingleNotificationRead() {
        String email = ConfigurationManager.getCustomerEmail();
        requireSeedAccount(email, "CUSTOMER");

        String targetTitle = "Thông báo cần đánh dấu đã đọc " + System.currentTimeMillis();
        int notificationId = NotificationTestData.insertNotification(
                email, targetTitle, "Nhấn Đánh dấu đã đọc để kiểm chứng cập nhật trạng thái.", "BOOKING", false);
        int unreadBefore = NotificationTestData.countUnread(email);

        loginAs(email, ConfigurationManager.getCustomerPassword(), "/customer");
        NotificationsPage page = openNotificationsViaBell("/customer/thong-bao");
        waitForBellBadgeCount(page, unreadBefore);

        // Nhấn nút 'Đánh dấu đã đọc' trên thông báo vừa tạo
        page.clickMarkReadForTitle(targetTitle);

        // Chờ trạng thái chuyển sang Đã đọc và badge giảm 1
        explicitWait().until(d -> "Đã đọc".equals(page.getStatusLabelOfTitle(targetTitle)));
        Assert.assertFalse(page.isCardUnread(targetTitle), "Thông báo không còn class unread sau khi đánh dấu đã đọc");
        Assert.assertFalse(page.hasMarkReadButtonForTitle(targetTitle), "Nút 'Đánh dấu đã đọc' phải biến mất");

        waitForBellBadgeCount(page, unreadBefore - 1);
        Assert.assertTrue(NotificationTestData.isNotificationRead(notificationId),
                "Cột is_read trong bảng notifications phải cập nhật thành true");
        Assert.assertEquals(NotificationTestData.countUnread(email), unreadBefore - 1,
                "Tổng số thông báo chưa đọc trong CSDL phải giảm đi 1");
    }
}

