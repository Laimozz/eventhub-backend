package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.MyTicketsPage;
import com.eventhub.automation.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC13_04_EmptyTicketsStateTest extends BaseTest {

    @Test(description = "TC_UC13_04: Hiển thị trạng thái danh sách trống khi người dùng chưa có vé nào")
    public void testEmptyTicketsState() {
        String uniqueEmail = "auto_empty_tickets_" + System.currentTimeMillis() + "@eventhub.test";
        String password = "EventHub@123";

        // 1. Tạo tài khoản Customer mới chưa mua vé nào và đăng nhập
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("CUSTOMER", "Khách Hàng Chưa Có Vé UC13", uniqueEmail, "0909555666", password, password);
        new LoginPage(getDriver()).open().login(uniqueEmail, password);

        // 2. Mở trang Vé của tôi
        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).open();

        // 3. Xác nhận trạng thái trống và nút Khám phá sự kiện
        Assert.assertEquals(ticketsPage.getTicketCardsCount(), 0,
                "Tài khoản mới không được có thẻ vé nào");
        Assert.assertTrue(ticketsPage.isEmptyMessageDisplayed(),
                "Phải hiển thị thông báo 'Chưa có vé trong mục này'");
        Assert.assertTrue(ticketsPage.isExploreEventsLinkDisplayed(),
                "Phải hiển thị nút 'Khám phá sự kiện'");

        ticketsPage.clickExploreEvents();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/explore"),
                "Nhấn 'Khám phá sự kiện' phải chuyển hướng sang /customer/explore");
    }
}

