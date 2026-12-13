package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CreateEventPage;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_06_CannotEditCompletedEventTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_06: Không cho phép chỉnh sửa sự kiện đã kết thúc (COMPLETED) hoặc đã qua thời gian bắt đầu")
    public void testCannotEditCompletedEvent() {
        int completedEventId = findEventIdByStatus(ConfigurationManager.getOrganizerEmail(), "COMPLETED");

        loginAsOrganizer();

        // 1. Trên trang chi tiết không hiển thị nút chỉnh sửa
        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(completedEventId);
        Assert.assertEquals(detailPage.getStatusBadgeText(), "Đã kết thúc",
                "Sự kiện phải có nhãn trạng thái 'Đã kết thúc'");
        Assert.assertFalse(detailPage.isEditButtonDisplayed(),
                "Sự kiện đã kết thúc không được hiển thị nút 'Chỉnh sửa thông tin'");

        // 2. Truy cập trực tiếp URL chỉnh sửa -> hiển thị thông báo không thể chỉnh sửa
        CreateEventPage editPage = new CreateEventPage(getDriver()).openEditByEventId(completedEventId);
        Assert.assertTrue(editPage.isCannotEditMessageDisplayed(),
                "Truy cập trực tiếp trang chỉnh sửa sự kiện COMPLETED phải hiển thị 'Sự kiện không thể chỉnh sửa'");
    }
}

