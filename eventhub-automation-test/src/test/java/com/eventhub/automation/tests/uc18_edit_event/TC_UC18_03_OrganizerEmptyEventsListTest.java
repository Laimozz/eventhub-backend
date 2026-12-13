package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerEventsPage;
import com.eventhub.automation.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_03_OrganizerEmptyEventsListTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_03: Hiển thị danh sách trống khi Ban tổ chức chưa tạo sự kiện nào")
    public void testOrganizerEmptyEventsList() {
        String uniqueEmail = "auto_empty_org_" + System.currentTimeMillis() + "@eventhub.test";
        String password = "EventHub@123";

        // Tạo tài khoản Organizer mới chưa có sự kiện nào (DatabaseCleaner tự dọn sau test)
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("ORGANIZER", "Ban Tổ Chức Mới UC18", uniqueEmail, "0909333444", password, password);
        new LoginPage(getDriver()).open().login(uniqueEmail, password);

        OrganizerEventsPage eventsPage = new OrganizerEventsPage(getDriver()).open();

        Assert.assertEquals(eventsPage.getEventCardsCount(), 0,
                "Organizer mới chưa tạo sự kiện không được hiển thị thẻ sự kiện nào");
        Assert.assertTrue(eventsPage.isEmptyNoEventsDisplayed(),
                "Phải hiển thị tiêu đề trạng thái trống 'Chưa có sự kiện nào'");
        Assert.assertTrue(eventsPage.isCreateNewEventLinkDisplayed(),
                "Phải hiển thị nút 'Tạo sự kiện mới' để Ban tổ chức khởi tạo sự kiện đầu tiên");
    }
}

