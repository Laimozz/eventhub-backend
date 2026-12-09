package com.eventhub.automation.tests.uc11_booking;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.BookingCheckoutPage;
import com.eventhub.automation.utils.BookingTestData;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.eventhub.automation.utils.BookingTestData.CONCERT_EVENT;
import static com.eventhub.automation.utils.BookingTestData.STANDARD;

public class TC_UC11_06_BuyerInfoReadOnlyFromAccountTest extends BookingTestSupport {

    @Test(description = "TC_UC11_06: Thông tin người đặt vé tự động lấy từ tài khoản và không cho chỉnh sửa")
    public void testBuyerInfoReadOnlyFromAccount() {
        String email = ConfigurationManager.getCustomerEmail();
        String fullName = BookingTestData.getUserFullName(email);
        String phone = BookingTestData.getUserPhone(email);
        int eventId = BookingTestData.findBookableEventId(CONCERT_EVENT);
        BookingTestData.requireRemaining(BookingTestData.findTicketTypeId(eventId, STANDARD), 1, STANDARD);

        loginAsCustomer();
        BookingCheckoutPage checkoutPage = holdTickets(eventId, tickets(STANDARD, 1));

        assertReadOnlyValue(checkoutPage.getFullNameInput(), fullName == null || fullName.isBlank() ? "Chưa cập nhật" : fullName, "Họ và tên");
        assertReadOnlyValue(checkoutPage.getPhoneInput(), phone == null || phone.isBlank() ? "Chưa cập nhật" : phone, "Số điện thoại");
        assertReadOnlyValue(checkoutPage.getEmailInput(), email, "Email tài khoản");

        Assert.assertTrue(checkoutPage.isVnPayTheOnlyPaymentMethod(),
                "Phương thức thanh toán duy nhất phải là 'Cổng thanh toán VNPay Sandbox', không có lựa chọn khác");
    }

    private void assertReadOnlyValue(WebElement input, String expected, String field) {
        Assert.assertEquals(input.getAttribute("value"), expected, "Giá trị ô " + field);
        Assert.assertNotNull(input.getAttribute("readonly"), "Ô " + field + " phải ở chế độ chỉ đọc");
        input.sendKeys("Sửa đổi");
        Assert.assertEquals(input.getAttribute("value"), expected, "Ô " + field + " không được thay đổi sau khi gõ");
    }
}
