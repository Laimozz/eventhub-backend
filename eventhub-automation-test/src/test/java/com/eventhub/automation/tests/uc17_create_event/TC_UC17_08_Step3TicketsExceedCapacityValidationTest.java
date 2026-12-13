package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC17_08_Step3TicketsExceedCapacityValidationTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_08: Cảnh báo và chặn gửi duyệt khi tổng số lượng vé vượt quá sức chứa địa điểm")
    public void testStep3TicketsExceedCapacityValidation() {
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        // Sức chứa địa điểm chỉ là 50 người
        completeStep1ToCategoryStep(page, "Sự kiện vượt sức chứa UC17", "50");
        page.selectFirstCategory();
        page.clickNextStep3();
        page.waitForTicketsStep();

        // Thêm loại vé có số lượng 80 (> 50)
        page.addTicketType(
                "Vé Vượt Sức Chứa",
                "100000",
                "80",
                futureDateTime(1, 9),
                futureDateTime(15, 18),
                "Số lượng vé lớn hơn sức chứa địa điểm");

        Assert.assertTrue(page.isCapacityExceededWarningDisplayed(),
                "Phải hiển thị cảnh báo 'Tổng số vé vượt sức chứa'");

        page.clickSubmitForApproval();
        Assert.assertTrue(page.isErrorBannerDisplayed(),
                "Không được cho phép gửi duyệt khi tổng số vé vượt sức chứa");
        Assert.assertTrue(page.getErrorBannerText().contains("vượt quá sức chứa"),
                "Banner lỗi phải thông báo tổng số lượng vé không được vượt quá sức chứa địa điểm");
    }
}

