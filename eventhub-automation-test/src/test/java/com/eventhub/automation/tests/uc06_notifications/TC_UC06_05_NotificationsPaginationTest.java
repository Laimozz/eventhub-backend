package com.eventhub.automation.tests.uc06_notifications;

import com.eventhub.automation.pages.NotificationsPage;
import com.eventhub.automation.utils.NotificationTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC06_05_NotificationsPaginationTest extends NotificationTestSupport {

    @Test(description = "TC_UC06_05: Phân trang danh sách thông báo bằng nút 'Trước' và 'Sau'")
    public void testNotificationsPagination() {
        String password = "EventHub@123";
        String freshEmail = registerFreshCustomer(password);

        // Tạo 22 thông báo (pageSize = 20 -> Trang 1 có 20 mục, Trang 2 có 2 mục)
        for (int i = 1; i <= 22; i++) {
            NotificationTestData.insertNotification(
                    freshEmail, "Thông báo phân trang #" + i, "Nội dung thông báo số " + i, "SYSTEM", i % 2 == 0);
        }

        loginAs(freshEmail, password, "/customer");
        NotificationsPage page = openNotificationsViaBell("/customer/thong-bao");

        // Trang 1: 20 thông báo, Trước disabled, Sau enabled
        Assert.assertEquals(page.getFooterCountText(), "22 thông báo", "Tổng số thông báo phải là 22");
        Assert.assertEquals(page.getNotificationsCount(), 20, "Trang 1 phải hiển thị đúng 20 thông báo");
        Assert.assertFalse(page.isPrevPageEnabled(), "Trang 1 nút 'Trước' phải bị vô hiệu hóa");
        Assert.assertTrue(page.isNextPageEnabled(), "Trang 1 nút 'Sau' phải được bật");

        // Chuyển sang Trang 2: 2 thông báo, Trước enabled, Sau disabled
        page.clickNextPage();
        explicitWait().until(d -> page.getNotificationsCount() == 2);
        Assert.assertEquals(page.getNotificationsCount(), 2, "Trang 2 phải hiển thị 2 thông báo còn lại");
        Assert.assertTrue(page.isPrevPageEnabled(), "Trang 2 nút 'Trước' phải được bật");
        Assert.assertFalse(page.isNextPageEnabled(), "Trang 2 nút 'Sau' phải bị vô hiệu hóa");

        // Quay lại Trang 1
        page.clickPrevPage();
        explicitWait().until(d -> page.getNotificationsCount() == 20);
        Assert.assertEquals(page.getNotificationsCount(), 20, "Quay về Trang 1 phải hiển thị lại 20 thông báo");
    }
}

