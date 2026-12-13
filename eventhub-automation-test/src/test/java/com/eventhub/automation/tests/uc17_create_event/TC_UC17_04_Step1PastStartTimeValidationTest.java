package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC17_04_Step1PastStartTimeValidationTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_04: Chặn chuyển bước khi thời gian bắt đầu sự kiện ở quá khứ")
    public void testStep1PastStartTimeValidation() {
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        page.enterBasicInfo(
                "Sự kiện ngày quá khứ",
                "Kiểm tra ràng buộc thời gian bắt đầu phải ở tương lai.",
                "Hà Nội",
                "200",
                "45 Lý Thường Kiệt, Hoàn Kiếm",
                pastDateTime(3, 18),
                futureDateTime(10, 21));
        page.uploadRequiredEventImages();
        page.clickNextStep();

        Assert.assertFalse(page.isAtCategoryStep(),
                "Không được chuyển sang Bước 2 khi thời gian bắt đầu ở quá khứ");
        Assert.assertTrue(page.isErrorBannerDisplayed(),
                "Phải hiển thị thông báo lỗi khi thời gian bắt đầu không ở tương lai");
    }
}

