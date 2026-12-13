package com.eventhub.automation.tests.uc25_event_approval;

import com.eventhub.automation.pages.AdminEventReviewPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Locale;

public class TC_UC25_06_StaleEventVersionConflictRejectedTest extends EventApprovalTestSupport {

    @Test(description = "TC_UC25_06: Hồ sơ sự kiện bị Ban tổ chức sửa đổi trong lúc Admin đang xem, hệ thống từ chối thao tác và yêu cầu tải lại hồ sơ")
    public void testStaleEventVersionConflictRejected() {
        int eventId = preparePendingApprovalEvent();

        loginAsAdmin();
        AdminEventReviewPage detailPage = new AdminEventReviewPage(getDriver()).open(eventId);
        Assert.assertTrue(detailPage.isLoaded(), "Trang chi tiết thẩm định sự kiện phải tải thành công");

        // Giả lập Ban tổ chức chỉnh sửa hồ sơ sự kiện làm tăng version trong CSDL trong lúc Admin đang xem
        bumpEventVersion(eventId);

        // Admin tiến hành duyệt trên phiên bản hồ sơ cũ
        detailPage.clickApprove();
        detailPage.clickConfirmApprove();

        Assert.assertTrue(detailPage.waitForErrorAlert(),
                "Hệ thống phải từ chối thao tác và hiển thị cảnh báo xung đột phiên bản (HTTP 409)");
        String alertText = detailPage.getErrorAlertText().toLowerCase(Locale.ROOT);
        Assert.assertTrue(alertText.contains("thay đổi") || alertText.contains("tải lại"),
                "Thông báo lỗi phải yêu cầu tải lại hồ sơ do nội dung đã thay đổi, thực tế: " + alertText);
        Assert.assertTrue(detailPage.isReloadProfileButtonDisplayed(),
                "Giao diện phải hiển thị nút 'Tải lại hồ sơ' sau khi phát hiện xung đột phiên bản");
        Assert.assertEquals(getEventStatus(eventId), "PENDING_APPROVAL",
                "Sự kiện không được chuyển trạng thái khi xảy ra xung đột phiên bản");
    }
}

