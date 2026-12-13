package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class TC_UC17_07_Step3InvalidTicketSaleTimeValidationTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_07: Chặn lưu loại vé khi thời gian kết thúc bán vé trước thời gian bắt đầu bán vé")
    public void testStep3InvalidTicketSaleTimeValidation() {
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        completeStep1ToCategoryStep(page, "Sự kiện sai thời gian bán vé UC17", "300");
        page.selectFirstCategory();
        page.clickNextStep3();
        page.waitForTicketsStep();

        // Mở hộp thoại thêm loại vé và nhập saleEnd < saleStart
        page.openTicketEditor();
        page.fillTicketEditor(
                "Vé Sai Thời Gian",
                "150000",
                "100",
                futureDateTime(10, 18), // Bắt đầu bán sau
                futureDateTime(5, 18),  // Kết thúc bán trước
                "Kiểm tra ràng buộc thời gian bán vé",
                true);
        page.clickSaveTicket();

        List<String> errors = page.getDialogErrorMessages();
        Assert.assertFalse(errors.isEmpty(),
                "Hộp thoại thiết lập loại vé phải hiển thị lỗi khi thời gian kết thúc bán vé trước bắt đầu");
        Assert.assertEquals(page.getTicketTypeCount(), 0,
                "Không được lưu loại vé có thời gian mở bán không hợp lệ");
    }
}

