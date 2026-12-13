package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.pages.OrganizerEventsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_02_SearchAndFilterOrganizerEventsTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_02: Tìm kiếm, lọc sự kiện theo trạng thái và hiển thị danh sách trống khi không khớp")
    public void testSearchAndFilterOrganizerEvents() {
        loginAsOrganizer();
        OrganizerEventsPage eventsPage = new OrganizerEventsPage(getDriver()).open();
        int initialCount = eventsPage.getEventCardsCount();
        Assert.assertTrue(initialCount > 0, "Organizer phải có sự kiện để lọc");

        // 1. Lọc theo trạng thái "Đã duyệt"
        eventsPage.filterByStatusLabel("Đã duyệt");
        Assert.assertTrue(eventsPage.isStatusFilterSelected("Đã duyệt"), "Tab 'Đã duyệt' phải được chọn");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("status=APPROVED"),
                "URL phải cập nhật status=APPROVED");
        Assert.assertTrue(eventsPage.getEventCardsCount() > 0, "Phải có ít nhất 1 sự kiện ở trạng thái Đã duyệt");

        // 2. Tìm kiếm từ khóa không tồn tại -> Ngoại lệ 2.2 (danh sách trống)
        eventsPage.searchByName("SuKienKhongTonTai_UC18_XYZ");
        Assert.assertEquals(eventsPage.getEventCardsCount(), 0,
                "Từ khóa không khớp phải trả về 0 sự kiện");
        Assert.assertTrue(eventsPage.isEmptyNoMatchDisplayed(),
                "Phải hiển thị thông báo 'Không tìm thấy sự kiện phù hợp'");

        // 3. Nhấn "Bỏ bộ lọc" -> khôi phục toàn bộ danh sách
        eventsPage.clickClearFilters();
        Assert.assertTrue(eventsPage.isStatusFilterSelected("Tất cả"), "Sau khi bỏ bộ lọc phải quay về tab 'Tất cả'");
        Assert.assertEquals(eventsPage.getEventCardsCount(), initialCount,
                "Phải khôi phục lại đúng số lượng sự kiện ban đầu");
    }
}

