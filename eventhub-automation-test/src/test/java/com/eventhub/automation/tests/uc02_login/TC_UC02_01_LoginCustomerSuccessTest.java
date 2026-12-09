package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC02_01_LoginCustomerSuccessTest extends LoginTestSupport {

    @Test(description = "TC_UC02_01: Đăng nhập thành công với vai trò Customer từ trang chủ, xác minh header và duy trì phiên")
    public void testLoginCustomerSuccess() {
        String email = ConfigurationManager.getCustomerEmail();
        String password = ConfigurationManager.getCustomerPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "CUSTOMER", "ACTIVE");
        int activeTokensBefore = AuthTestData.countActiveRefreshTokens(email);

        // Bước 1-3: Từ trang chủ nhấn Đăng nhập và gửi thông tin Customer
        LoginPage loginPage = openLoginFromHome();
        loginPage.login(email, password);

        // Bước 4: Điều hướng về /customer, cập nhật header, cấp refresh token qua HttpOnly cookie
        waitForRedirectTo("/customer");
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        Assert.assertTrue(header.isUserLoggedIn(),
                "Header phải hiển thị avatar và menu tài khoản sau khi đăng nhập");
        Assert.assertFalse(header.isLoginButtonDisplayed(),
                "Nút 'Đăng nhập' phải bị ẩn sau khi đã đăng nhập");
        Assert.assertFalse(header.isRegisterButtonDisplayed(),
                "Nút 'Đăng ký' phải bị ẩn sau khi đã đăng nhập");
        assertLocalStorageEmpty();
        Assert.assertTrue(AuthTestData.countActiveRefreshTokens(email) > activeTokensBefore,
                "CSDL phải ghi nhận thêm phiên hoạt động mới trong bảng refresh_tokens");

        // Bước 5: Tải lại trang vẫn duy trì phiên đăng nhập
        assertSessionPersistsAfterReload("/customer");
        Assert.assertTrue(header.isUserLoggedIn(),
                "Sau khi tải lại trang, menu tài khoản phải vẫn hiển thị");
    }
}
