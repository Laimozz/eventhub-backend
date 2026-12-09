package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.List;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;

public class TC_UC11_04_MaxTicketsSelectionLimitTest extends BookingTestSupport {

    private static final int MAX_TICKETS_PER_BOOKING = 100;

    @Test(description = "TC_UC11_04: Giới hạn tối đa 100 vé cho một đơn hàng")
    public void testMaxTicketsSelectionLimit() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        if (BookingTestData.getTotalRemaining(eventId) <= MAX_TICKETS_PER_BOOKING) {
            throw new SkipException("Tiền điều kiện chưa thỏa: tổng số vé còn lại phải lớn hơn 100.");
        }

        loginAsCustomer();
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        List<String> types = selectPage.getTicketTypeNames();

        // Chọn lần lượt các loại vé cho tới khi tổng đạt 100
        int selected = 0;
        for (String type : types) {
            if (selected >= MAX_TICKETS_PER_BOOKING) {
                break;
            }
            selected += selectPage.increaseQuickly(type, MAX_TICKETS_PER_BOOKING - selected);
        }
        Assert.assertEquals(selected, MAX_TICKETS_PER_BOOKING, "Phải chọn được đủ 100 vé");
        Assert.assertEquals(selectPage.getContinueButtonText(), "Tiếp tục (100 vé)", "Nhãn nút Tiếp tục");
        Assert.assertTrue(selectPage.isContinueEnabled(), "Đơn 100 vé vẫn hợp lệ, nút Tiếp tục phải được bật");

        // Thử chọn vé thứ 101 ở mọi loại vé
        for (String type : types) {
            Assert.assertFalse(selectPage.isIncreaseEnabled(type),
                    "Nút '+' của vé " + type + " phải bị vô hiệu hóa khi đơn đã đủ 100 vé");
        }
        int total = types.stream().mapToInt(selectPage::getQuantity).sum();
        Assert.assertEquals(total, MAX_TICKETS_PER_BOOKING, "Tổng số vé không được vượt quá 100");
    }
}
