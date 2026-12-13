package com.eventhub.automation.tests.uc25_event_approval;

import com.eventhub.automation.pages.AdminEventReviewPage;
import com.eventhub.automation.pages.AdminPendingEventsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC25_01_ApprovePendingEventSuccessTest extends EventApprovalTestSupport {

    @Test(description = "TC_UC25_01: Admin xem danh sách sự kiện chờ duyệt, xem hồ sơ chi tiết và duyệt sự kiện thành công")
    public void testApprovePendingEventSuccess() {
        int eventId = preparePendingApprovalEvent();
        int notifBefore = countNotificationsForEventOrganizer(eventId, "EVENT_APPROVED");

        loginAsAdmin();
        AdminPendingEventsPage listPage = new AdminPendingEventsPage(getDriver()).open();
        Assert.assertTrue(listPage.isLoaded(), "Trang Sự kiện chờ phê duyệt phải tải thành công");
        Assert.assertTrue(listPage.getPendingEventsCount() > 0, "Phải hiển thị ít nhất 1 sự kiện chờ duyệt");

        // Mở chi tiết sự kiện chờ duyệt
        listPage.openEventReviewById(eventId);
        AdminEventReviewPage detailPage = new AdminEventReviewPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(detailPage.hasFullReviewSections(),
                "Hồ sơ chi tiết phải hiển thị Thông tin sự kiện, Loại vé và Khách mời");
        Assert.assertTrue(detailPage.getTicketTypesCount() > 0,
                "Hồ sơ chi tiết phải hiển thị danh sách loại vé");

        // Duyệt sự kiện và xác nhận
        detailPage.clickApprove();
        Assert.assertTrue(detailPage.isConfirmApproveDialogDisplayed(),
                "Phải hiển thị hộp thoại xác nhận duyệt sự kiện");
        detailPage.clickConfirmApprove();

        // Quay lại danh sách chờ duyệt kèm thông báo thành công
        AdminPendingEventsPage afterList = new AdminPendingEventsPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(afterList.waitForNotice(),
                "Phải hiển thị thông báo đã duyệt sự kiện sau khi xác nhận");
        Assert.assertTrue(afterList.getNoticeText().contains("Đã duyệt sự kiện"),
                "Thông báo phải xác nhận đã duyệt sự kiện, thực tế: " + afterList.getNoticeText());

        // Đối chiếu CSDL: trạng thái APPROVED và đã gửi thông báo cho Ban tổ chức
        Assert.assertEquals(getEventStatus(eventId), "APPROVED",
                "Sự kiện sau khi duyệt phải chuyển sang trạng thái APPROVED trong CSDL");
        Assert.assertEquals(countNotificationsForEventOrganizer(eventId, "EVENT_APPROVED"), notifBefore + 1,
                "Hệ thống phải gửi thông báo EVENT_APPROVED cho Ban tổ chức");
    }
}

