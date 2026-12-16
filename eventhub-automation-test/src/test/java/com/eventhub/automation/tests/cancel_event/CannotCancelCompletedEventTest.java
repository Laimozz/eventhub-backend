package com.eventhub.automation.tests.cancel_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CannotCancelCompletedEventTest extends CancelEventTestSupport {

    @Test(description = "Không cho phép hủy sự kiện đã kết thúc (COMPLETED)")
    public void testCannotCancelCompletedEvent() {
        int completedEventId = findCompletedEventId(ConfigurationManager.getOrganizerEmail());

        loginAsOrganizer();

        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).openById(completedEventId);
        Assert.assertEquals(detailPage.getStatusBadgeText(), "Đã kết thúc",
                "Sự kiện phải có nhãn trạng thái 'Đã kết thúc'");
        Assert.assertFalse(detailPage.isCancelButtonDisplayed(),
                "Sự kiện đã kết thúc không được hiển thị nút 'Hủy sự kiện'");
    }
}

