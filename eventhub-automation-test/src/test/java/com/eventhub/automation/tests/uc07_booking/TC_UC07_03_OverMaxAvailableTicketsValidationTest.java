package com.eventhub.automation.tests.uc07_booking;

import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.VIP;

public class TC_UC07_03_OverMaxAvailableTicketsValidationTest extends BookingTestSupport {

    @Test(description = "TC_UC07_03: Không thể chọn vượt quá số vé còn lại trong kho")
    public void testOverMaxAvailableTicketsValidation() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int vipId = BookingTestData.findTicketTypeId(eventId, VIP);
        BookingTestData.setRemainingQuantity(vipId, 2);
        Assert.assertEquals(BookingTestData.getRemainingQuantity(vipId), 2, "Tiền điều kiện: vé VIP còn 2");

        loginAsCustomer();
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        Assert.assertEquals(selectPage.getAvailabilityBadge(VIP), "Còn 2 vé", "Nhãn số vé còn lại của VIP");

        int clicks = selectPage.increase(VIP, 3);

        Assert.assertEquals(clicks, 2, "Chỉ nhấn '+' thành công 2 lần");
        Assert.assertEquals(selectPage.getQuantity(VIP), 2, "Số lượng VIP phải dừng ở 2");
        Assert.assertFalse(selectPage.isIncreaseEnabled(VIP), "Nút '+' của VIP phải bị vô hiệu hóa khi đạt số vé còn lại");
        Assert.assertEquals(selectPage.getTotalAmount(), 2 * 700_000L, "Tổng tiền tạm tính");
    }
}
