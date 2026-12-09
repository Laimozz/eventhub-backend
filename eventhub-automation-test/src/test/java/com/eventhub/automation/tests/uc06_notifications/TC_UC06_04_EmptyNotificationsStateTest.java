package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.pages.NotificationsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC06_04_EmptyNotificationsStateTest extends NotificationTestSupport {

    @Test(description = "TC_UC06_04: Hiển thị trạng thái trống khi người dùng chưa có thông báo nào")
    public void testEmptyNotificationsState() {
        String password = "EventHub@123";
        String freshEmail = registerFreshCustomer(password);

        loginAs(freshEmail, password, "/customer");
        NotificationsPage page = openNotificationsViaBell("/customer/thong-bao");

        Assert.assertFalse(page.isBellBadgeDisplayed(), "Tài khoản chưa có thông báo không được hiện badge số chưa đọc");
        Assert.assertTrue(page.isEmptyStateDisplayed(), "Phải hiển thị nội dung 'Chưa có thông báo.'");
        Assert.assertEquals(page.getNotificationsCount(), 0, "Không có thẻ thông báo nào được hiển thị");
        Assert.assertEquals(page.getFooterCountText(), "0 thông báo", "Chân trang phải hiển thị '0 thông báo'");
        Assert.assertFalse(page.isMarkAllReadButtonEnabled(), "Nút 'Đánh dấu tất cả đã đọc' phải bị vô hiệu hóa");
    }
}

