package com.eventhub.automation.tests.uc19_cancel_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import com.eventhub.automation.pages.OrganizerEventsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC19_01_CancelEventSuccessFromDetailPageTest extends CancelEventTestSupport {

    @Test(description = "TC_UC19_01: Ban tổ chức hủy sự kiện thành công từ trang chi tiết sự kiện và ngừng bán vé")
    public void testCancelEventSuccessFromDetailPage() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String eventName = "Sự kiện Kiểm Thử Hủy UC19 " + (System.currentTimeMillis() % 10000);
        int eventId = seedOrganizerEvent(organizerEmail, eventName, "APPROVED");
        String cancelReason = "Thay đổi lịch trình tổ chức đột xuất, không thể diễn ra đúng kế hoạch.";

        loginAsOrganizer();

        // Bước 1-2: Vào "Sự kiện của tôi" -> mở chi tiết sự kiện cần hủy
        OrganizerEventsPage eventsPage = new OrganizerEventsPage(getDriver()).open();
        eventsPage.clickViewDetailByEventId(eventId);

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(detailPage.isCancelButtonDisplayed(), "Sự kiện APPROVED phải hiển thị nút 'Hủy sự kiện'");

        // Bước 3-5: Nhấn "Hủy sự kiện", nhập lý do và nhấn "Xác nhận hủy"
        detailPage.clickCancelEvent();
        Assert.assertTrue(detailPage.isCancelDialogDisplayed(), "Hộp thoại 'Xác nhận hủy sự kiện' phải hiển thị");
        detailPage.enterCancelReason(cancelReason);
        detailPage.clickConfirmCancel();
        detailPage.waitForCancelCompleted();

        // Bước 6: Kiểm tra UI và CSDL
        Assert.assertEquals(detailPage.getStatusBadgeText(), "Đã hủy",
                "Trạng thái sự kiện trên UI phải chuyển sang 'Đã hủy'");
        Assert.assertFalse(detailPage.isCancelButtonDisplayed(),
                "Sau khi hủy không được hiển thị nút 'Hủy sự kiện' nữa");
        Assert.assertTrue(detailPage.getCancellationBoxText().contains(cancelReason),
                "Khung thông tin hủy phải hiển thị đúng lý do hủy đã nhập");

        Assert.assertEquals(queryEventStatus(eventId), "CANCELED",
                "Sự kiện trong bảng events phải chuyển sang trạng thái CANCELED");
        Assert.assertEquals(queryCancelReason(eventId), cancelReason,
                "Cột cancel_reason trong bảng events phải lưu đúng lý do hủy");
        Assert.assertEquals(countActiveTicketTypes(eventId), 0,
                "Toàn bộ loại vé của sự kiện đã hủy phải chuyển sang ngừng bán (không còn ACTIVE)");
    }
}

