package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.pages.CreateEventPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC17_09_SaveDraftAndPreviewModalTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_09: Lưu bản nháp và mở hộp thoại Xem trước sự kiện hiển thị đúng thông tin đã nhập")
    public void testSaveDraftAndPreviewModal() {
        String eventName = "Hội thảo Công nghệ Demo UC17";
        CreateEventPage page = loginAsOrganizerAndOpenCreateEvent();

        page.enterBasicInfo(
                eventName,
                "Mô tả chi tiết chương trình hội thảo công nghệ.",
                "Đà Nẵng",
                "250",
                "78 Bạch Đằng, Hải Châu",
                futureDateTime(15, 8),
                futureDateTime(15, 17));

        // 1. Lưu bản nháp
        page.clickSaveDraft();
        Assert.assertTrue(page.isDraftNoticeDisplayed(), "Phải hiển thị thông báo đã lưu bản nháp");
        Assert.assertTrue(page.getDraftNoticeText().contains("Đã lưu thông tin bản nháp"),
                "Thông báo lưu bản nháp phải hiển thị rõ ràng");

        // 2. Mở hộp thoại Xem trước
        page.clickPreview();
        Assert.assertTrue(page.isPreviewModalDisplayed(), "Hộp thoại Xem trước sự kiện phải hiển thị");
        String previewText = page.getPreviewDialogText();
        Assert.assertTrue(previewText.contains(eventName), "Xem trước phải hiển thị đúng tên sự kiện vừa nhập");
        Assert.assertTrue(previewText.contains("Đà Nẵng"), "Xem trước phải hiển thị đúng thành phố vừa nhập");

        page.closeDialog();
        Assert.assertFalse(page.isPreviewModalDisplayed(), "Hộp thoại Xem trước phải đóng sau khi nhấn nút Đóng");
    }
}

