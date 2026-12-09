package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_08_LoginNavigateToRegisterTest extends LoginTestSupport {

    @Test(description = "TC_UC02_08: Kiểm tra giao diện trang Đăng nhập, nút ẩn/hiện mật khẩu và liên kết chuyển sang Đăng ký")
    public void testLoginNavigateToRegister() {
        // Bước 1-2: Mở trang Đăng nhập từ Trang chủ và kiểm tra cấu trúc form
        LoginPage loginPage = openLoginFromHome();
        Assert.assertEquals(loginPage.getHeadingText(), "Đăng nhập", "Tiêu đề màn hình Đăng nhập");
        Assert.assertEquals(loginPage.getFormInputCount(), 2,
                "Form đăng nhập chỉ gồm đúng 2 ô nhập (Email và Mật khẩu)");
        Assert.assertFalse(loginPage.hasForgotPasswordLink(),
                "Giao diện Đăng nhập không có chức năng Quên mật khẩu");

        // Bước 3: Kiểm tra nút ẩn/hiện mật khẩu
        loginPage.enterPassword("EventHub@123");
        Assert.assertEquals(loginPage.getPasswordInputType(), "password", "Ô mật khẩu mặc định phải ẩn");
        loginPage.togglePasswordVisibility();
        Assert.assertEquals(loginPage.getPasswordInputType(), "text", "Nhấn Hiện mật khẩu phải đổi type=text");
        Assert.assertEquals(loginPage.getPasswordToggleAriaPressed(), "true", "aria-pressed phải là true");
        loginPage.togglePasswordVisibility();
        Assert.assertEquals(loginPage.getPasswordInputType(), "password", "Nhấn Ẩn mật khẩu phải đổi lại type=password");

        // Bước 4: Nhấn liên kết 'Đăng ký ngay' chuyển sang /register
        loginPage.clickSwitchRegisterLink();
        explicitWait().until(ExpectedConditions.urlContains("/register"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/register"),
                "Nhấn 'Đăng ký ngay' phải chuyển sang đường dẫn /register");
    }
}
