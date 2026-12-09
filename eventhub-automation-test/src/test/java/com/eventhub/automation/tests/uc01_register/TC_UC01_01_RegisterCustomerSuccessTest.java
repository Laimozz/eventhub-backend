package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.DataHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_01_RegisterCustomerSuccessTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_01: Đăng ký thành công tài khoản Khách mua vé (Customer) từ trang chủ và xác minh đăng nhập")
    public void testRegisterCustomerSuccess() {
        String email = DataHelper.generateRandomEmail();
        String fullName = DataHelper.generateRandomName();
        String phone = DataHelper.generateRandomPhone();
        String password = "EventHub@123";

        // Bước 1-2: Từ trang chủ nhấn nút 'Đăng ký'
        RegisterPage registerPage = openRegisterFromHome();
        Assert.assertEquals(registerPage.getHeadingText(), "Đăng ký tài khoản", "Tiêu đề màn hình đăng ký");
        Assert.assertTrue(registerPage.isCustomerRoleSelected(), "Mặc định phải chọn loại tài khoản Khách mua vé");

        // Bước 3-4: Nhập đầy đủ thông tin hợp lệ và nhấn 'Đăng ký'
        registerPage.register("CUSTOMER", fullName, email, phone, password, password);

        // Bước 5: Chuyển về /login kèm thông báo thành công (chưa tự đăng nhập) và kiểm chứng CSDL
        LoginPage loginPage = waitForRegisterSuccessOnLoginPage();
        assertRegisteredUserInDb(email, fullName, phone, "CUSTOMER", password);

        // Bước 6: Đăng nhập bằng tài khoản vừa tạo -> vào trang chủ /customer
        assertCanLoginAndRedirect(loginPage, email, password, "/customer");
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        Assert.assertTrue(header.isUserLoggedIn(),
                "Menu tài khoản phải hiển thị sau khi đăng nhập bằng tài khoản Customer vừa tạo");
    }
}
