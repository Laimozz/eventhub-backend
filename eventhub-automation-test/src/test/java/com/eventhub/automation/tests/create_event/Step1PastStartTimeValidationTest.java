package com.eventhub.automation.tests.create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class Step1PastStartTimeValidationTest extends CreateEventTestSupport {

    @Test(description = "Chặn chuyển bước khi thời gian bắt đầu sự kiện nằm trong quá khứ")
    public void testStep1PastStartTimeValidation() {
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        page.enterBasicInfo(
                "Sự kiện bắt đầu ở quá khứ",
                "Kiểm tra ràng buộc thời gian bắt đầu sự kiện phải ở tương lai.",
                "Hồ Chí Minh",
                "200",
                "123 Lê Lợi, Quận 1",
                pastDateTime(2, 18),   // Thời gian bắt đầu nằm trong quá khứ
                futureDateTime(5, 22)  // Thời gian kết thúc ở tương lai
        );
        page.uploadRequiredEventImages();
        page.clickNextStep();

        Assert.assertFalse(page.isAtCategoryStep(),
                "Không được chuyển sang Bước 2 khi thời gian bắt đầu nằm trong quá khứ");
        Assert.assertTrue(page.isErrorBannerDisplayed(),
                "Phải hiển thị banner lỗi thông tin thời gian không hợp lệ");
        Assert.assertTrue(page.getFieldErrorCount() >= 1,
                "Phải hiển thị thông báo lỗi tại trường thời gian bắt đầu");
    }
}

