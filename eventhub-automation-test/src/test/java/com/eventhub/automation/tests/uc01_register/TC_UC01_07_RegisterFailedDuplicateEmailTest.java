package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Locale;

public class TC_UC01_07_RegisterFailedDuplicateEmailTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_07: Đăng ký thất bại khi Email đã tồn tại trên hệ thống, gồm cả khác hoa/thường (Exception 4.1)")
    public void testRegisterDuplicateEmail() {
        String existingEmail = ConfigurationManager.getCustomerEmail();
        AuthTestData.requireUserExists(existingEmail);
        int usersBefore = AuthTestData.countUsers();

        RegisterPage registerPage = new RegisterPage(getDriver()).open();

        // Lần 1: Email trùng khớp hoàn toàn
        registerPage.register("CUSTOMER", "Người Dùng Trùng Email", existingEmail, null, "EventHub@123", "EventHub@123");
        Assert.assertEquals(registerPage.waitForAlertError(), MSG_DUPLICATE_EMAIL_409,
                "Phải báo lỗi email đã được đăng ký (HTTP 409)");
        Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                "Phải giữ nguyên trang /register khi email trùng");
        Assert.assertEquals(registerPage.getEmailValue(), existingEmail,
                "Giá trị email đã nhập phải được giữ nguyên để người dùng sửa");
        Assert.assertTrue(registerPage.isSubmitButtonEnabled(),
                "Nút Đăng ký phải bật lại để người dùng thử với email khác");

        // Lần 2: Cùng email nhưng khác chữ hoa/thường và có khoảng trắng đầu cuối
        String mixedCaseEmail = "  " + existingEmail.toUpperCase(Locale.ROOT) + "  ";
        registerPage.enterEmail(mixedCaseEmail);
        registerPage.clickSubmit();

        Assert.assertEquals(registerPage.waitForAlertError(), MSG_DUPLICATE_EMAIL_409,
                "Email trùng không phân biệt chữ hoa/thường cũng phải bị từ chối với thông báo 409");
        Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                "Phải giữ nguyên trang /register khi email trùng khác hoa/thường");
        Assert.assertEquals(AuthTestData.countUsers(), usersBefore,
                "Tổng số bản ghi trong bảng users không được tăng lên");
    }
}
