package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC17_02_Step1EmptyFieldsValidationTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_02: Chặn chuyển sang Bước 2 khi bỏ trống các trường bắt buộc ở Bước 1")
    public void testStep1EmptyFieldsValidation() {
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        // Không nhập gì, nhấn ngay "Tiếp tục: Bước 2"
        page.clickNextStep();

        Assert.assertFalse(page.isAtCategoryStep(),
                "Không được chuyển sang Bước 2 khi các trường bắt buộc ở Bước 1 đang bỏ trống");
        Assert.assertTrue(page.isErrorBannerDisplayed(),
                "Phải hiển thị thông báo lỗi tổng quát yêu cầu kiểm tra lại thông tin");
        Assert.assertTrue(page.getFieldErrorCount() >= 4,
                "Phải hiển thị thông báo lỗi tại các trường bắt buộc (Tên, Thành phố, Địa chỉ, Sức chứa, Thời gian, Ảnh)");
    }
}

