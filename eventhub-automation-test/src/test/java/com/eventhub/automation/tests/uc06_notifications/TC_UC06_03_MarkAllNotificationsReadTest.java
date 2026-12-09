package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.NotificationsPage;
import com.eventhub.automation.utils.NotificationTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC06_03_MarkAllNotificationsReadTest extends NotificationTestSupport {

    @Test(description = "TC_UC06_03: Đánh dấu tất cả thông báo là đã đọc")
    public void testMarkAllNotificationsRead() {
        String email = ConfigurationManager.getCustomerEmail();
        requireSeedAccount(email, "CUSTOMER");

        long ts = System.currentTimeMillis();
        NotificationTestData.insertNotification(email, "Chưa đọc #1 - " + ts, "Nội dung 1", "SYSTEM", false);
        NotificationTestData.insertNotification(email, "Chưa đọc #2 - " + ts, "Nội dung 2", "SYSTEM", false);
        Assert.assertTrue(NotificationTestData.countUnread(email) >= 2, "Phải có ít nhất 2 thông báo chưa đọc");

        loginAs(email, ConfigurationManager.getCustomerPassword(), "/customer");
        NotificationsPage page = openNotificationsViaBell("/customer/thong-bao");
        Assert.assertTrue(page.isMarkAllReadButtonEnabled(), "Nút 'Đánh dấu tất cả đã đọc' phải đang bật");

        page.clickMarkAllRead();

        // Chờ toàn bộ chuyển sang đã đọc, badge biến mất, nút bị vô hiệu hóa
        explicitWait().until(d -> !page.hasUnreadNotification() && !page.isMarkAllReadButtonEnabled());
        waitForBellBadgeCount(page, 0);
        Assert.assertEquals(NotificationTestData.countUnread(email), 0,
                "Số thông báo chưa đọc trong CSDL phải bằng 0 sau khi đánh dấu tất cả");
    }
}

