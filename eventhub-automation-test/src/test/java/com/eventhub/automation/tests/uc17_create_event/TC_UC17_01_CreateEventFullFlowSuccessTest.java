package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC17_01_CreateEventFullFlowSuccessTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_01: Ban tổ chức tạo sự kiện mới thành công qua đủ 3 bước và gửi Admin xét duyệt")
    public void testCreateEventFullFlowSuccess() {
        String eventName = "Đêm nhạc Auto UC17 " + System.currentTimeMillis();
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        // Bước 1: Thông tin sự kiện + ảnh bìa/thumbnail -> Bước 2
        completeStep1ToCategoryStep(page, eventName, "500");
        Assert.assertTrue(page.isAtCategoryStep(), "Phải chuyển sang Bước 2 - Danh mục & Khách mời");

        // Bước 2: Chọn danh mục, thêm 1 khách mời -> Bước 3
        page.selectFirstCategory();
        page.addGuest("Nghệ sĩ Kiểm Thử", "Ca sĩ chính", "Khách mời đặc biệt của chương trình.");
        Assert.assertEquals(page.getGuestCount(), 1, "Phải hiển thị 1 khách mời vừa thêm");
        page.clickNextStep3();
        page.waitForTicketsStep();
        Assert.assertTrue(page.isAtTicketsStep(), "Phải chuyển sang Bước 3 - Loại vé & Gửi duyệt");

        // Bước 3: Thêm 2 loại vé hợp lệ -> Gửi duyệt
        String saleStart = futureDateTime(1, 9);
        String saleEnd = futureDateTime(18, 20);
        page.addTicketType("Vé Tiêu chuẩn", "250000", "200", saleStart, saleEnd, "Khu vực tiêu chuẩn");
        page.addTicketType("Vé VIP", "500000", "100", saleStart, saleEnd, "Khu vực gần sân khấu");
        Assert.assertEquals(page.getTicketTypeCount(), 2, "Phải hiển thị đủ 2 loại vé vừa cấu hình");

        page.clickSubmitForApproval();
        page.waitForSuccessScreen();

        String successText = page.getSuccessBodyText();
        Assert.assertTrue(successText.contains(eventName), "Màn hình thành công phải hiển thị tên sự kiện vừa tạo");
        Assert.assertTrue(successText.contains("Chờ duyệt"), "Sự kiện mới tạo phải có trạng thái 'Chờ duyệt'");

        int createdEventId = page.extractCreatedEventId();
        Assert.assertEquals(queryEventStatus(createdEventId), "PENDING_APPROVAL",
                "Sự kiện mới lưu trong CSDL phải có status = 'PENDING_APPROVAL'");
        Assert.assertEquals(countTicketTypesOfEvent(createdEventId), 2,
                "Bảng ticket_types phải lưu đủ 2 loại vé của sự kiện vừa tạo");
    }
}

