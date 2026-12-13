package com.eventhub.automation.tests.uc19_cancel_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC19_04_CancelEventReasonMaxLengthLimitTest extends CancelEventTestSupport {

    @Test(description = "TC_UC19_04: Kiểm tra giới hạn tối đa 255 ký tự cho ô nhập Lý do hủy sự kiện")
    public void testCancelEventReasonMaxLengthLimit() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int eventId = seedOrganizerEvent(organizerEmail, "Sự kiện Giới Hạn Lý Do UC19", "APPROVED");

        loginAsOrganizer();

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(eventId);
        detailPage.clickCancelEvent();

        // Nhập chuỗi dài 300 ký tự -> ô nhập phải tự giới hạn tối đa 255 ký tự
        String overLimitText = "A".repeat(300);
        detailPage.enterCancelReason(overLimitText);

        Assert.assertEquals(detailPage.getCancelReasonValue().length(), 255,
                "Ô nhập Lý do hủy phải giới hạn tối đa 255 ký tự (maxLength = 255)");
    }
}

