package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.DataHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_02_RegisterOrganizerSuccessTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_02: Đăng ký thành công tài khoản Ban tổ chức (Organizer) khi bỏ trống số điện thoại và xác minh đăng nhập")
    public void testRegisterOrganizerSuccess() {
        String email = DataHelper.generateRandomEmail();
        String fullName = "Công Ty Tổ Chức Sự Kiện Auto";
        String password = "OrganizerPass123@";

        // Bước 1-2: Mở trang đăng ký và chọn vai trò Ban tổ chức
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.selectOrganizerRole();
        Assert.assertTrue(registerPage.isOrganizerRoleSelected(), "Phải chọn được vai trò Ban tổ chức");

        // Bước 3-4: Nhập thông tin bắt buộc, bỏ trống Số điện thoại (không bắt buộc) và nhấn Đăng ký
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.clickSubmit();

        // Bước 5: Kiểm tra thông báo trên /login và bản ghi trong CSDL (role=ORGANIZER, phone=NULL)
        LoginPage loginPage = waitForRegisterSuccessOnLoginPage();
        assertRegisteredUserInDb(email, fullName, null, "ORGANIZER", password);

        // Bước 6: Đăng nhập bằng tài khoản Organizer vừa tạo -> điều hướng sang cổng /organizer
        assertCanLoginAndRedirect(loginPage, email, password, "/organizer");
    }
}
