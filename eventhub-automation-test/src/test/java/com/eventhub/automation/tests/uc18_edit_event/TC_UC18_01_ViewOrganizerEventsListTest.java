package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_01_ViewOrganizerEventsListTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_01: Ban tổ chức xem danh sách 'Sự kiện của tôi' và kiểm tra thông tin hiển thị trên thẻ sự kiện")
    public void testViewOrganizerEventsList() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int expectedTotal = countOrganizerEvents(organizerEmail);
        Assert.assertTrue(expectedTotal > 0, "Organizer kiểm thử phải có ít nhất 1 sự kiện trong CSDL");

        loginAsOrganizer();
        OrganizerEventsPage eventsPage = new OrganizerEventsPage(getDriver()).open();

        Assert.assertTrue(eventsPage.isLoaded(), "Trang 'Sự kiện của tôi' phải tải thành công");
        Assert.assertTrue(eventsPage.isStatusFilterSelected("Tất cả"), "Mặc định chọn tab lọc 'Tất cả'");
        Assert.assertEquals(eventsPage.getEventCardsCount(), Math.min(9, expectedTotal),
                "Số thẻ sự kiện trang 1 phải khớp CSDL (tối đa 9 thẻ/trang)");

        String firstCard = eventsPage.getFirstEventCardText();
        Assert.assertTrue(firstCard.contains("#"), "Thẻ sự kiện phải hiển thị mã sự kiện (#id)");
        Assert.assertTrue(firstCard.contains("Xem chi tiết"), "Thẻ sự kiện phải có nút 'Xem chi tiết'");
    }
}

