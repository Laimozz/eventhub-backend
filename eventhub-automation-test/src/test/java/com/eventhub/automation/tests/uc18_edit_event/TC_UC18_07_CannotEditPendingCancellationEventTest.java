package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CreateEventPage;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_07_CannotEditPendingCancellationEventTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_07: Không cho phép chỉnh sửa sự kiện đang chờ duyệt hủy (PENDING_CANCELLATION)")
    public void testCannotEditPendingCancellationEvent() {
        int pendingCancelEventId = findEventIdByStatus(ConfigurationManager.getOrganizerEmail(), "PENDING_CANCELLATION");

        loginAsOrganizer();

        // 1. Trên trang chi tiết không hiển thị nút chỉnh sửa
        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(pendingCancelEventId);
        Assert.assertFalse(detailPage.isEditButtonDisplayed(),
                "Sự kiện đang ở trạng thái Chờ hủy không được hiển thị nút chỉnh sửa");

        // 2. Truy cập trực tiếp URL chỉnh sửa -> từ chối chỉnh sửa
        CreateEventPage editPage = new CreateEventPage(getDriver()).openEditByEventId(pendingCancelEventId);
        Assert.assertTrue(editPage.isCannotEditMessageDisplayed(),
                "Truy cập trực tiếp trang chỉnh sửa sự kiện PENDING_CANCELLATION phải hiển thị 'Sự kiện không thể chỉnh sửa'");
    }
}

