package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.utils.BookingTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class TC_UC11_05_CheckoutUncheckedTermsButtonDisabledTest extends BookingTestSupport {

    @Test(description = "TC_UC11_05: Không thể thanh toán khi chưa tick xác nhận kiểm tra đơn hàng")
    public void testCheckoutUncheckedTermsButtonDisabled() {
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        BookingTestData.requireRemaining(BookingTestData.findTicketTypeId(eventId, STANDARD), 1, STANDARD);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));
        String checkoutUrl = getDriver().getCurrentUrl();

        Assert.assertFalse(checkoutPage.isConfirmChecked(), "Checkbox xác nhận mặc định phải chưa được tick");
        Assert.assertFalse(checkoutPage.isPayButtonEnabled(), "Nút 'Thanh toán qua VNPay' phải bị vô hiệu hóa khi chưa tick");

        checkoutPage.setConfirmChecked(true);
        Assert.assertTrue(checkoutPage.isPayButtonEnabled(), "Nút thanh toán phải được bật sau khi tick xác nhận");

        checkoutPage.setConfirmChecked(false);
        Assert.assertFalse(checkoutPage.isPayButtonEnabled(), "Nút thanh toán phải bị vô hiệu hóa lại khi bỏ tick");
        Assert.assertEquals(getDriver().getCurrentUrl(), checkoutUrl, "Không được chuyển sang cổng VNPay");
    }
}
