package com.eventhub.automation.tests.uc18_edit_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC18_05_EditEventEmptyRequiredFieldValidationTest extends EditEventTestSupport {

    @Test(description = "TC_UC18_05: Chặn tiếp tục khi xóa trống trường Tên sự kiện bắt buộc ở màn hình chỉnh sửa")
    public void testEditEventEmptyRequiredFieldValidation() {
        int targetEventId = findEditableFutureEventId(ConfigurationManager.getOrganizerEmail());

        loginAsOrganizer();

        CreateEventPage editPage = new CreateEventPage(getDriver())
                .openEditByEventId(targetEventId)
                .waitForEditModeLoaded();

        // Xóa trống Tên sự kiện rồi nhấn Tiếp tục: Bước 2
        editPage.clearName();
        editPage.clickNextStep();

        Assert.assertFalse(editPage.isAtCategoryStep(),
                "Không được chuyển sang Bước 2 khi Tên sự kiện đang bỏ trống");
        Assert.assertTrue(editPage.isErrorBannerDisplayed(),
                "Phải hiển thị banner lỗi yêu cầu kiểm tra lại thông tin");
        Assert.assertTrue(editPage.getFieldErrorCount() >= 1,
                "Phải hiển thị thông báo lỗi tại trường Tên sự kiện");
    }
}

