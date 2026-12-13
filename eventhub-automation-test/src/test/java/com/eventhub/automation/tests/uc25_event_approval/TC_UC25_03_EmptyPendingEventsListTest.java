package com.eventhub.automation.tests.uc25_event_approval;

import com.eventhub.automation.pages.AdminPendingEventsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC25_03_EmptyPendingEventsListTest extends EventApprovalTestSupport {

    @Test(description = "TC_UC25_03: Không có sự kiện nào đang chờ duyệt, hệ thống hiển thị danh sách trống")
    public void testEmptyPendingEventsList() {
        clearAllPendingApprovalEvents();

        loginAsAdmin();
        AdminPendingEventsPage page = new AdminPendingEventsPage(getDriver()).open();
        Assert.assertTrue(page.isLoaded(), "Trang Sự kiện chờ phê duyệt phải tải thành công");
        Assert.assertEquals(page.getPendingEventsCount(), 0,
                "Bảng danh sách sự kiện chờ duyệt phải có 0 dòng");
        Assert.assertTrue(page.hasEmptyMessage(),
                "Phải hiển thị thông báo trạng thái trống khi không có sự kiện chờ duyệt");
        Assert.assertTrue(page.getEmptyMessageText().contains("Không có sự kiện chờ duyệt"),
                "Nội dung trạng thái trống phải nêu 'Không có sự kiện chờ duyệt', thực tế: " + page.getEmptyMessageText());
    }
}

