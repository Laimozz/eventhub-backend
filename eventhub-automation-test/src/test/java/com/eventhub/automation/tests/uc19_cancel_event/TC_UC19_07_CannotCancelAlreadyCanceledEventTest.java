package com.eventhub.automation.tests.uc19_cancel_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC19_07_CannotCancelAlreadyCanceledEventTest extends CancelEventTestSupport {

    @Test(description = "TC_UC19_07: Không cho phép hủy lại sự kiện đã ở trạng thái 'Đã hủy' (CANCELED)")
    public void testCannotCancelAlreadyCanceledEvent() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int canceledEventId = seedOrganizerEvent(organizerEmail, "Sự kiện Đã Hủy Trước Đó UC19", "CANCELED");

        loginAsOrganizer();

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(canceledEventId);
        Assert.assertEquals(detailPage.getStatusBadgeText(), "Đã hủy",
                "Sự kiện phải có nhãn trạng thái 'Đã hủy'");
        Assert.assertTrue(detailPage.isCancellationBoxDisplayed(),
                "Trang chi tiết sự kiện đã hủy phải hiển thị khung thông tin hủy");
        Assert.assertFalse(detailPage.isCancelButtonDisplayed(),
                "Sự kiện đã hủy không được hiển thị nút 'Hủy sự kiện'");
    }
}

