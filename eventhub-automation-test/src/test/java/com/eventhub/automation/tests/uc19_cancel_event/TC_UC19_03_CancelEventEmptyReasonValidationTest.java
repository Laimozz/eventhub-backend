package com.eventhub.automation.tests.uc19_cancel_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC19_03_CancelEventEmptyReasonValidationTest extends CancelEventTestSupport {

    @Test(description = "TC_UC19_03: Chặn xác nhận hủy khi bỏ trống lý do hoặc chỉ nhập khoảng trắng")
    public void testCancelEventEmptyReasonValidation() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int eventId = seedOrganizerEvent(organizerEmail, "Sự kiện Thiếu Lý Do Hủy UC19", "APPROVED");

        loginAsOrganizer();

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(eventId);
        detailPage.clickCancelEvent();

        // 1. Để trống hoàn toàn -> nhấn Xác nhận hủy
        detailPage.clickConfirmCancel();
        Assert.assertTrue(detailPage.isCancelDialogErrorDisplayed(),
                "Phải hiển thị thông báo lỗi khi bỏ trống lý do hủy");
        Assert.assertTrue(detailPage.getCancelDialogErrorText().contains("Vui lòng nhập lý do hủy"),
                "Thông báo lỗi phải yêu cầu nhập lý do hủy, thực tế: " + detailPage.getCancelDialogErrorText());

        // 2. Nhập toàn khoảng trắng -> nhấn Xác nhận hủy
        detailPage.enterCancelReason("     ");
        detailPage.clickConfirmCancel();
        Assert.assertTrue(detailPage.isCancelDialogErrorDisplayed(),
                "Phải hiển thị thông báo lỗi khi lý do hủy chỉ chứa khoảng trắng");

        // Sự kiện không bị hủy trong CSDL
        Assert.assertEquals(queryEventStatus(eventId), "APPROVED",
                "Sự kiện không được bị hủy khi chưa nhập lý do hợp lệ");
    }
}

