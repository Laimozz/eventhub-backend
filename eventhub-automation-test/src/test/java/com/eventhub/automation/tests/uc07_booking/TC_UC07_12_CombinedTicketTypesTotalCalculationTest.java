package com.eventhub.automation.tests.uc07_booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.pages.SelectTicketsPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.EARLY_BIRD;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;
import static com.eventhub.automation.utils.BookingTestData.VIP;

public class TC_UC07_12_CombinedTicketTypesTotalCalculationTest extends BookingTestSupport {

    @Test(description = "TC_UC07_12: Tổng tiền chính xác khi chọn kết hợp nhiều loại vé")
    public void testCombinedTicketTypesTotalCalculation() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        BookingTestData.requireRemaining(BookingTestData.findTicketTypeId(eventId, STANDARD), 3, STANDARD);
        BookingTestData.requireRemaining(BookingTestData.findTicketTypeId(eventId, VIP), 2, VIP);
        BookingTestData.requireRemaining(BookingTestData.findTicketTypeId(eventId, EARLY_BIRD), 1, EARLY_BIRD);

        loginAsCustomer();
        SelectTicketsPage selectPage = new SelectTicketsPage(getDriver()).open(eventId);
        selectTickets(selectPage, tickets(STANDARD, 3, VIP, 2, EARLY_BIRD, 1));

        Assert.assertEquals(selectPage.getSummaryRowLabel(STANDARD), "3 × " + STANDARD);
        Assert.assertEquals(selectPage.getSummaryRowAmount(STANDARD), 1_050_000L, "Thành tiền 3 × Tiêu chuẩn");
        Assert.assertEquals(selectPage.getSummaryRowLabel(VIP), "2 × " + VIP);
        Assert.assertEquals(selectPage.getSummaryRowAmount(VIP), 1_400_000L, "Thành tiền 2 × VIP");
        Assert.assertEquals(selectPage.getSummaryRowLabel(EARLY_BIRD), "1 × " + EARLY_BIRD);
        Assert.assertEquals(selectPage.getSummaryRowAmount(EARLY_BIRD), 280_000L, "Thành tiền 1 × Early Bird");
        Assert.assertEquals(selectPage.getContinueButtonText(), "Tiếp tục (6 vé)", "Tổng số vé");
        Assert.assertEquals(selectPage.getTotalAmount(), 2_730_000L, "Tổng tiền tạm tính");

        // Giá chính thức do backend xác nhận tại checkout
        selectPage.clickContinue();
        BookingCheckoutPage checkoutPage = new BookingCheckoutPage(getDriver()).waitUntilLoaded();
        Assert.assertEquals(checkoutPage.getTotalAmount(), 2_730_000L, "Tổng thanh toán tại checkout");
        Assert.assertEquals(BookingTestData.getBookingTotalAmount(checkoutPage.getBookingId()), 2_730_000L,
                "Tổng tiền booking trong CSDL");
    }
}
