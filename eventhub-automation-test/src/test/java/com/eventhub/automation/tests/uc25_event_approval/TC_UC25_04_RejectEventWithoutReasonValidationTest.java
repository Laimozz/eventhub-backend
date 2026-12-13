package com.eventhub.automation.tests.uc25_event_approval;

import com.eventhub.automation.pages.AdminEventReviewPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC25_04_RejectEventWithoutReasonValidationTest extends EventApprovalTestSupport {

    @Test(description = "TC_UC25_04: Admin từ chối sự kiện nhưng không nhập lý do, hệ thống yêu cầu nhập lý do và giữ nguyên trạng thái")
    public void testRejectEventWithoutReasonValidation() {
        int eventId = preparePendingApprovalEvent();

        loginAsAdmin();
        AdminEventReviewPage detailPage = new AdminEventReviewPage(getDriver()).open(eventId);

        detailPage.clickReject();
        detailPage.enterRejectReason("   ");
        detailPage.clickConfirmReject();

        Assert.assertTrue(detailPage.waitForErrorAlert(),
                "Phải hiển thị thông báo lỗi yêu cầu nhập lý do từ chối");
        Assert.assertTrue(detailPage.getErrorAlertText().contains("Vui lòng nhập lý do từ chối"),
                "Thông báo lỗi phải là 'Vui lòng nhập lý do từ chối.', thực tế: " + detailPage.getErrorAlertText());
        Assert.assertTrue(detailPage.isRejectDialogDisplayed(),
                "Hộp thoại từ chối vẫn giữ mở để Admin nhập lý do");
        Assert.assertEquals(getEventStatus(eventId), "PENDING_APPROVAL",
                "Trạng thái sự kiện trong CSDL phải giữ nguyên PENDING_APPROVAL");
    }
}

