package com.eventhub.automation.tests.create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class Step3NoTicketTypesValidationTest extends CreateEventTestSupport {

    @Test(description = "Chặn gửi duyệt khi chưa thêm loại vé nào ở Bước 3")
    public void testStep3NoTicketTypesValidation() {
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        completeStep1ToCategoryStep(page, "Sự kiện chưa có loại vé UC17", "200");
        page.selectFirstCategory();
        page.clickNextStep3();
        page.waitForTicketsStep();

        // Không thêm loại vé nào, nhấn thẳng "Gửi Admin xét duyệt"
        page.clickSubmitForApproval();

        Assert.assertTrue(page.isErrorBannerDisplayed(),
                "Phải hiển thị thông báo lỗi khi chưa thêm loại vé nào");
        Assert.assertTrue(page.getErrorBannerText().contains("ít nhất một loại vé"),
                "Thông báo lỗi phải yêu cầu thêm ít nhất một loại vé trước khi gửi duyệt, thực tế: "
                        + page.getErrorBannerText());
    }
}

