package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CreateEventPage;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import com.eventhub.automation.pages.OrganizerEventsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_04_EditEventFullFlowSuccessTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_04: Chỉnh sửa sự kiện thành công qua 3 bước và chuyển sự kiện về trạng thái 'Chờ duyệt'")
    public void testEditEventFullFlowSuccess() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int targetEventId = findEditableFutureEventId(organizerEmail);
        backupEvent(targetEventId);

        String updatedName = "Sự kiện Đã Cập Nhật UC18 " + (System.currentTimeMillis() % 10000);
        String updatedDesc = "Mô tả đã được Ban tổ chức cập nhật mới và gửi Admin xét duyệt lại.";

        loginAsOrganizer();

        // 1. Từ danh sách -> mở chi tiết sự kiện -> chọn "Chỉnh sửa thông tin"
        OrganizerEventsPage eventsPage = new OrganizerEventsPage(getDriver()).open();
        eventsPage.clickViewDetailByEventId(targetEventId);

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(detailPage.isEditButtonDisplayed(),
                "Sự kiện hợp lệ trước thời gian bắt đầu phải hiển thị nút chỉnh sửa");
        detailPage.clickEditEvent();

        // 2. Bước 1: sửa Tên và Mô tả -> Bước 2 -> Bước 3 -> Lưu và gửi duyệt lại
        CreateEventPage editPage = new CreateEventPage(getDriver()).waitForEditModeLoaded();
        editPage.enterName(updatedName);
        editPage.enterDescription(updatedDesc);
        editPage.clickNextStep();
        editPage.waitForCategoryStep();

        editPage.clickNextStep3();
        editPage.waitForTicketsStep();

        editPage.clickSubmitForApproval();

        // 3. Quay về trang chi tiết sự kiện kèm thông báo thành công và trạng thái Chờ duyệt
        detailPage.waitUntilLoaded();
        Assert.assertTrue(detailPage.isNoticeDisplayed(), "Phải hiển thị thông báo cập nhật thành công");
        Assert.assertTrue(detailPage.getNoticeText().contains("gửi sự kiện cho Admin duyệt lại"),
                "Thông báo phải xác nhận đã gửi duyệt lại, thực tế: " + detailPage.getNoticeText());
        Assert.assertEquals(detailPage.getEventName(), updatedName,
                "Tên sự kiện mới phải hiển thị trên trang chi tiết");
        Assert.assertEquals(detailPage.getStatusBadgeText(), "Chờ duyệt",
                "Trạng thái hiển thị phải chuyển về 'Chờ duyệt'");

        // 4. Đối chiếu CSDL
        Assert.assertEquals(queryEventName(targetEventId), updatedName, "Tên sự kiện trong CSDL phải được cập nhật");
        Assert.assertEquals(queryEventStatus(targetEventId), "PENDING_APPROVAL",
                "Sự kiện sau khi chỉnh sửa phải chuyển sang PENDING_APPROVAL trong CSDL");
    }
}

