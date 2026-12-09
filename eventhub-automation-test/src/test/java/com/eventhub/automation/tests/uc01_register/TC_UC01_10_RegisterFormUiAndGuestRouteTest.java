package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_10_RegisterFormUiAndGuestRouteTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_10: Kiểm tra giao diện form, nút ẩn/hiện mật khẩu, liên kết đăng nhập và chặn truy cập /register khi đã đăng nhập")
    public void testRegisterFormUiAndGuestRoute() {
        String customerEmail = ConfigurationManager.getCustomerEmail();
        AuthTestData.requireUserExists(customerEmail);

        // Bước 1-2: Mở /register từ trang chủ và kiểm tra đầy đủ thành phần form
        RegisterPage registerPage = openRegisterFromHome();
        Assert.assertEquals(registerPage.getHeadingText(), "Đăng ký tài khoản", "Tiêu đề form đăng ký");
        Assert.assertTrue(registerPage.isCustomerRoleSelected(), "Mặc định phải chọn 'Khách mua vé'");
        Assert.assertFalse(registerPage.isOrganizerRoleSelected(), "'Ban tổ chức' không được chọn mặc định");
        Assert.assertEquals(registerPage.getPhoneHint(), "Không bắt buộc", "Gợi ý trường Số điện thoại");
        Assert.assertEquals(registerPage.getPasswordHint(), "Tối thiểu 8 ký tự", "Gợi ý trường Mật khẩu");
        Assert.assertEquals(registerPage.getSubmitButtonText(), "Đăng ký", "Nhãn nút xác nhận đăng ký");

        // Bước 3: Kiểm tra ẩn/hiện cho cả ô Mật khẩu và Xác nhận mật khẩu
        registerPage.enterPassword("Secret1234");
        registerPage.enterConfirmPassword("Secret1234");
        Assert.assertEquals(registerPage.getPasswordInputType(), "password", "Ô mật khẩu mặc định phải ẩn");
        Assert.assertEquals(registerPage.getConfirmPasswordInputType(), "password", "Ô xác nhận mật khẩu mặc định phải ẩn");

        registerPage.togglePasswordVisibility();
        Assert.assertEquals(registerPage.getPasswordInputType(), "text", "Nhấn Hiện mật khẩu phải đổi type=text");
        Assert.assertEquals(registerPage.getPasswordToggleAriaPressed(), "true", "aria-pressed phải là true");
        registerPage.togglePasswordVisibility();
        Assert.assertEquals(registerPage.getPasswordInputType(), "password", "Nhấn Ẩn mật khẩu phải đổi lại type=password");

        registerPage.toggleConfirmPasswordVisibility();
        Assert.assertEquals(registerPage.getConfirmPasswordInputType(), "text", "Nhấn Hiện xác nhận mật khẩu phải đổi type=text");
        Assert.assertEquals(registerPage.getConfirmPasswordToggleAriaPressed(), "true", "aria-pressed phải là true");
        registerPage.toggleConfirmPasswordVisibility();
        Assert.assertEquals(registerPage.getConfirmPasswordInputType(), "password", "Nhấn Ẩn xác nhận mật khẩu phải đổi lại type=password");

        // Bước 4: Liên kết 'Đăng nhập ngay ›' điều hướng về /login
        registerPage.clickLoginLink();
        explicitWait().until(ExpectedConditions.urlContains("/login"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Nhấn 'Đăng nhập ngay' phải chuyển về /login");

        // Bước 5: Sau khi đăng nhập Customer, truy cập trực tiếp /register bị GuestRoute chuyển về /customer
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(customerEmail, ConfigurationManager.getCustomerPassword());
        explicitWait().until(ExpectedConditions.urlContains("/customer"));

        getDriver().get(ConfigurationManager.getBaseUrl() + "/register");
        explicitWait().until(ExpectedConditions.urlContains("/customer"));
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/register"),
                "Người dùng đã đăng nhập không được ở lại trang /register (GuestRoute)");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer"),
                "Customer đã đăng nhập truy cập /register phải được chuyển hướng về /customer");
    }
}
