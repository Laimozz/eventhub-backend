package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC17_03_Step1InvalidTimeRangeValidationTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_03: Chặn chuyển bước khi thời gian bắt đầu sự kiện sau thời gian kết thúc")
    public void testStep1InvalidTimeRangeValidation() {
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        page.enterBasicInfo(
                "Sự kiện sai khoảng thời gian",
                "Kiểm tra ràng buộc thời gian bắt đầu phải trước thời gian kết thúc.",
                "Hồ Chí Minh",
                "300",
                "123 Lê Lợi, Quận 1",
                futureDateTime(25, 20), // Bắt đầu sau
                futureDateTime(24, 18)  // Kết thúc trước
        );
        page.uploadRequiredEventImages();
        page.clickNextStep();

        Assert.assertFalse(page.isAtCategoryStep(),
                "Không được chuyển sang Bước 2 khi thời gian bắt đầu sau thời gian kết thúc");
        Assert.assertTrue(page.isErrorBannerDisplayed(),
                "Phải hiển thị banner lỗi thông tin thời gian không hợp lệ");
        Assert.assertTrue(page.getFieldErrorCount() >= 1,
                "Phải hiển thị thông báo lỗi tại trường thời gian kết thúc");
    }
}

