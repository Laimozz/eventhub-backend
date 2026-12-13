package com.eventhub.automation.tests.uc25_event_approval;

import com.eventhub.automation.pages.AdminEventReviewPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC25_05_CancelApproveConfirmDialogKeepsPendingTest extends EventApprovalTestSupport {

    @Test(description = "TC_UC25_05: Admin chọn Hủy bỏ ở hộp thoại xác nhận duyệt, hệ thống đóng hộp thoại và giữ nguyên trạng thái sự kiện")
    public void testCancelApproveConfirmDialogKeepsPending() {
        int eventId = preparePendingApprovalEvent();

        loginAsAdmin();
        AdminEventReviewPage detailPage = new AdminEventReviewPage(getDriver()).open(eventId);

        detailPage.clickApprove();
        Assert.assertTrue(detailPage.isConfirmApproveDialogDisplayed(),
                "Hộp thoại xác nhận duyệt phải hiển thị");

        detailPage.clickCancelDialog();
        Assert.assertFalse(detailPage.isConfirmApproveDialogDisplayed(),
                "Hộp thoại xác nhận duyệt phải đóng lại sau khi nhấn 'Hủy bỏ'");
        Assert.assertEquals(getEventStatus(eventId), "PENDING_APPROVAL",
                "Trạng thái sự kiện phải giữ nguyên PENDING_APPROVAL sau khi hủy");
    }
}

