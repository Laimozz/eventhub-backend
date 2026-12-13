package com.eventhub.automation.tests.uc19_cancel_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC19_05_CancelEventConfirmationModalDetailsTest extends CancelEventTestSupport {

    @Test(description = "TC_UC19_05: Kiểm tra đầy đủ thông tin và cảnh báo trên hộp thoại 'Xác nhận hủy sự kiện'")
    public void testCancelEventConfirmationModalDetails() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String eventName = "Sự kiện Kiểm Tra Hộp Thoại Hủy UC19";
        int eventId = seedOrganizerEvent(organizerEmail, eventName, "APPROVED");

        loginAsOrganizer();

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(eventId);
        detailPage.clickCancelEvent();

        Assert.assertTrue(detailPage.isCancelDialogDisplayed(), "Hộp thoại xác nhận hủy sự kiện phải hiển thị");
        String dialogText = detailPage.getCancelDialogText();
        Assert.assertTrue(dialogText.contains("Xác nhận hủy sự kiện"), "Phải có tiêu đề 'Xác nhận hủy sự kiện'");
        Assert.assertTrue(dialogText.contains(eventName), "Phải hiển thị đúng tên sự kiện đang thao tác hủy");
        Assert.assertTrue(dialogText.contains("dừng bán vé") && dialogText.contains("hoàn tiền"),
                "Phải hiển thị lưu ý về dừng bán vé và quy trình hoàn tiền");
        Assert.assertTrue(dialogText.contains("Giữ sự kiện") && dialogText.contains("Xác nhận hủy"),
                "Phải có đủ 2 nút hành động 'Giữ sự kiện' và 'Xác nhận hủy'");
    }
}

