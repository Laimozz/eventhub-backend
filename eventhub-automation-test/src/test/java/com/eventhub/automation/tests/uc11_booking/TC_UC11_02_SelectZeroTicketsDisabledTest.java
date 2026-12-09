package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;

public class TC_UC11_02_SelectZeroTicketsDisabledTest extends BookingTestSupport {

    @Test(description = "TC_UC11_02: Không thể tiếp tục khi chưa chọn loại vé nào")
    public void testSelectZeroTicketsDisabled() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        int bookingsBefore = BookingTestData.countBookingsOfUser(ConfigurationManager.getCustomerEmail());

        loginAsCustomer();
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);

        for (String type : selectPage.getTicketTypeNames()) {
            Assert.assertEquals(selectPage.getQuantity(type), 0, "Số lượng mặc định của vé " + type);
        }
        Assert.assertEquals(selectPage.getContinueButtonText(), "Tiếp tục (0 vé)", "Nhãn nút Tiếp tục");
        Assert.assertFalse(selectPage.isContinueEnabled(), "Nút Tiếp tục phải bị vô hiệu hóa khi chưa chọn vé");
        Assert.assertTrue(selectPage.isEmptySelectionMessageDisplayed(),
                "Phải hiển thị 'Bạn chưa chọn vé. Vui lòng chọn ít nhất một vé để tiếp tục.'");
        Assert.assertEquals(selectPage.getTotalAmount(), 0L, "Tổng tiền tạm tính");
        Assert.assertEquals(BookingTestData.countBookingsOfUser(ConfigurationManager.getCustomerEmail()), bookingsBefore,
                "Không được tạo booking mới");
    }
}
