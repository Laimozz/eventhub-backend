package com.eventhub.automation.tests.uc19_cancel_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC19_02_CancelEventDialogDismissKeepEventTest extends CancelEventTestSupport {

    @Test(description = "TC_UC19_02: Chọn 'Giữ sự kiện' đóng hộp thoại và giữ nguyên trạng thái sự kiện")
    public void testCancelEventDialogDismissKeepEvent() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int eventId = seedOrganizerEvent(organizerEmail, "Sự kiện Giữ Lại UC19", "APPROVED");

        loginAsOrganizer();

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(eventId);
        detailPage.clickCancelEvent();
        Assert.assertTrue(detailPage.isCancelDialogDisplayed(), "Hộp thoại xác nhận hủy phải mở");

        detailPage.enterCancelReason("Lý do thử nghiệm không xác nhận hủy");
        detailPage.clickKeepEvent();

        Assert.assertFalse(detailPage.isCancelDialogDisplayed(),
                "Nhấn 'Giữ sự kiện' phải đóng hộp thoại xác nhận hủy");
        Assert.assertEquals(detailPage.getStatusBadgeText(), "Đã duyệt",
                "Trạng thái sự kiện trên UI phải giữ nguyên 'Đã duyệt'");
        Assert.assertEquals(queryEventStatus(eventId), "APPROVED",
                "Trạng thái sự kiện trong CSDL phải giữ nguyên APPROVED");
    }
}

