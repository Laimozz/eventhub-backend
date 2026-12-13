package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CreateEventPage;
import com.eventhub.automation.pages.OrganizerEventDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_08_CancelEditEventConfirmationDialogTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_08: Hủy bỏ thay đổi trên màn hình chỉnh sửa sự kiện không làm thay đổi dữ liệu gốc")
    public void testCancelEditEventConfirmationDialog() {
        int targetEventId = findEditableFutureEventId(ConfigurationManager.getOrganizerEmail());
        String originalName = queryEventName(targetEventId);

        loginAsOrganizer();

        CreateEventPage editPage = new CreateEventPage(getDriver())
                .openEditByEventId(targetEventId)
                .waitForEditModeLoaded();

        // Nhập thay đổi tạm rồi nhấn "Hủy bỏ thay đổi"
        editPage.enterName("Tên Tạm Không Lưu UC18");
        editPage.clickCancelChanges();
        editPage.confirmDiscardEdit();

        // Quay lại trang chi tiết sự kiện với tên gốc không đổi
        OrganizerEventDetailPage detailPage = new OrganizerEventDetailPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/organizer/events/" + targetEventId),
                "Phải quay lại trang chi tiết sự kiện #" + targetEventId);
        Assert.assertEquals(detailPage.getEventName(), originalName,
                "Tên sự kiện gốc phải được giữ nguyên khi chọn bỏ thay đổi");
        Assert.assertEquals(queryEventName(targetEventId), originalName,
                "Dữ liệu trong CSDL không được thay đổi khi hủy chỉnh sửa");
    }
}

