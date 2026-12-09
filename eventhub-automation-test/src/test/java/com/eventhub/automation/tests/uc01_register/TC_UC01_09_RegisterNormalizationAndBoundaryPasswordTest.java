package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.DataHelper;
import org.testng.annotations.Test;

import java.util.Locale;

public class TC_UC01_09_RegisterNormalizationAndBoundaryPasswordTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_09: Chuẩn hóa Email, Họ tên và đăng ký thành công với mật khẩu biên 8 ký tự thường")
    public void testRegisterNormalizationAndBoundaryPassword() {
        String baseEmail = DataHelper.generateRandomEmail();
        String rawEmail = "  " + baseEmail.toUpperCase(Locale.ROOT) + "  ";
        String expectedNormalizedEmail = baseEmail.toLowerCase(Locale.ROOT);
        String rawFullName = "  Nguyễn Văn Biên  ";
        String expectedTrimmedFullName = "Nguyễn Văn Biên";
        String boundaryPassword = "abcd1234"; // đúng 8 ký tự thường + số, không yêu cầu chữ hoa hay ký tự đặc biệt

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("CUSTOMER", rawFullName, rawEmail, null, boundaryPassword, boundaryPassword);

        LoginPage loginPage = waitForRegisterSuccessOnLoginPage();
        assertRegisteredUserInDb(expectedNormalizedEmail, expectedTrimmedFullName, null, "CUSTOMER", boundaryPassword);

        // Xác minh đăng nhập bằng email viết thường đã chuẩn hóa và mật khẩu biên 8 ký tự
        assertCanLoginAndRedirect(loginPage, expectedNormalizedEmail, boundaryPassword, "/customer");
    }
}

