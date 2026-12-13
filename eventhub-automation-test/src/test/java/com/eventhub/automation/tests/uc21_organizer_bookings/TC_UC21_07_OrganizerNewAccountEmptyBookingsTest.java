package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerBookingsPage;
import com.eventhub.automation.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC21_07_OrganizerNewAccountEmptyBookingsTest extends OrganizerBookingsTestSupport {

    @Test(description = "TC_UC21_07: Hiển thị danh sách trống khi Ban tổ chức mới chưa có đơn đặt vé nào")
    public void testOrganizerNewAccountEmptyBookings() {
        String uniqueEmail = "auto_empty_org_bk_" + System.currentTimeMillis() + "@eventhub.test";
        String password = "EventHub@123";

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("ORGANIZER", "Ban Tổ Chức Chưa Có Đơn UC21", uniqueEmail, "0909444555", password, password);
        new LoginPage(getDriver()).open().login(uniqueEmail, password);

        OrganizerBookingsPage page = new OrganizerBookingsPage(getDriver()).open();

        Assert.assertTrue(page.getTotalFoundText().contains("0"),
                "Tổng số đơn đặt vé của tài khoản mới phải là 0");
        Assert.assertEquals(page.getBookingRowCount(), 0, "Không được hiển thị dòng booking nào");
        Assert.assertTrue(page.isEmptyStateDisplayed(),
                "Phải hiển thị thông báo 'Không có đơn đặt vé nào phù hợp với bộ lọc hiện tại'");
    }
}

