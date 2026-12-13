package com.eventhub.automation.tests.uc25_event_approval;

import com.eventhub.automation.pages.AdminEventReviewPage;
import com.eventhub.automation.pages.AdminPendingEventsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC25_02_RejectPendingEventWithReasonSuccessTest extends EventApprovalTestSupport {

    private static final String REJECT_REASON = "Thông tin địa điểm và hình ảnh sơ đồ chỗ ngồi chưa rõ ràng, vui lòng bổ sung.";

    @Test(description = "TC_UC25_02: Admin từ chối sự kiện có nhập lý do hợp lệ, chuyển trạng thái REJECTED và thông báo Ban tổ chức")
    public void testRejectPendingEventWithReasonSuccess() {
        int eventId = preparePendingApprovalEvent();
        int notifBefore = countNotificationsForEventOrganizer(eventId, "EVENT_REJECTED");

        loginAsAdmin();
        AdminEventReviewPage detailPage = new AdminEventReviewPage(getDriver()).open(eventId);
        Assert.assertTrue(detailPage.isLoaded(), "Trang chi tiết thẩm định sự kiện phải tải thành công");

        detailPage.clickReject();
        Assert.assertTrue(detailPage.isRejectDialogDisplayed(), "Hộp thoại từ chối sự kiện phải hiển thị");
        detailPage.enterRejectReason(REJECT_REASON);
        detailPage.clickConfirmReject();

        AdminPendingEventsPage afterList = new AdminPendingEventsPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(afterList.waitForNotice(),
                "Phải hiển thị thông báo đã từ chối sự kiện sau khi xác nhận");
        Assert.assertTrue(afterList.getNoticeText().contains("Đã từ chối sự kiện"),
                "Thông báo phải xác nhận đã từ chối sự kiện, thực tế: " + afterList.getNoticeText());

        Assert.assertEquals(getEventStatus(eventId), "REJECTED",
                "Sự kiện sau khi từ chối phải chuyển sang trạng thái REJECTED trong CSDL");
        Assert.assertEquals(getEventRejectReason(eventId), REJECT_REASON,
                "Lý do từ chối phải được lưu chính xác trong CSDL");
        Assert.assertEquals(countNotificationsForEventOrganizer(eventId, "EVENT_REJECTED"), notifBefore + 1,
                "Hệ thống phải gửi thông báo EVENT_REJECTED cho Ban tổ chức");
    }
}

