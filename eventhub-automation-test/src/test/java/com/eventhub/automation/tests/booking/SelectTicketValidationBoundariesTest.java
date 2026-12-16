package com.eventhub.automation.tests.booking;

import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.VIP;

public class SelectTicketValidationBoundariesTest extends BookingTestSupport {

    @Test(description = "Kiểm tra ràng buộc chọn vé: 0 vé không thể tiếp tục, không chọn quá số còn lại, chặn vé hết chỗ & sự kiện đã hủy")
    public void testSelectTicketValidationBoundaries() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int vipId = BookingTestData.findTicketTypeId(eventId, VIP);
        int canceledEventId = BookingTestData.findCanceledEventId();

        loginAsCustomer();

        // 1. Chưa chọn vé nào (0 vé) -> nút Tiếp tục bị khóa & hiện nhắc nhở
        BookingTestData.setRemainingQuantity(vipId, 2);
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        Assert.assertFalse(selectPage.isContinueEnabled(), "Chưa chọn vé thì nút Tiếp tục phải bị khóa");
        Assert.assertTrue(selectPage.isEmptySelectionMessageDisplayed(), "Phải hiển thị thông báo chưa chọn vé");
        Assert.assertEquals(selectPage.getTotalAmount(), 0L, "Tổng tiền ban đầu phải bằng 0");

        // 2. Không thể chọn vượt quá số vé còn lại (VIP còn 2 vé -> thử bấm '+' 3 lần chỉ dừng ở 2)
        Assert.assertEquals(selectPage.getAvailabilityBadge(VIP), "Còn 2 vé", "Phải hiển thị 'Còn 2 vé'");
        int clicked = selectPage.increase(VIP, 3);
        Assert.assertEquals(clicked, 2, "Chỉ được tăng tối đa đúng 2 lần theo tồn kho");
        Assert.assertEquals(selectPage.getQuantity(VIP), 2, "Số lượng VIP dừng ở 2");
        Assert.assertFalse(selectPage.isIncreaseEnabled(VIP), "Nút '+' phải bị khóa khi chạm số vé còn lại");

        // 3. Loại vé đã hết chỗ (remaining = 0) -> hiển thị 'Đã hết vé' và khóa nút '+'
        BookingTestData.setRemainingQuantity(vipId, 0);
        selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        Assert.assertEquals(selectPage.getAvailabilityBadge(VIP), "Đã hết vé", "Vé hết chỗ phải hiện 'Đã hết vé'");
        Assert.assertFalse(selectPage.isIncreaseEnabled(VIP), "Vé hết chỗ phải khóa nút '+'");

        // 4. Sự kiện đã hủy -> hiển thị lỗi, không mở bảng đặt vé
        SelectTicketsPage canceledPage = new SelectTicketsPage(getDriver()).openRaw(canceledEventId);
        Assert.assertFalse(canceledPage.waitForLoadError().isBlank(),
                "Mở trang chọn vé của sự kiện đã hủy phải hiển thị thông báo lỗi");
    }
}

