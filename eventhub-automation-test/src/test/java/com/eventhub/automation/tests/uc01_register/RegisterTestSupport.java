package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

/** Các hằng thông báo và bước dùng chung cho kịch bản UC01 - Đăng ký tài khoản. */
public abstract class RegisterTestSupport extends BaseTest {

    protected static final String MSG_REGISTER_SUCCESS =
            "Đăng ký thành công! Hãy đăng nhập để tiếp tục.";
    protected static final String MSG_FULL_NAME_REQUIRED =
            "Vui lòng nhập họ và tên.";
    protected static final String MSG_PASSWORD_MIN_OR_BLANK =
            "Mật khẩu cần ít nhất 8 ký tự, không được chỉ chứa khoảng trắng.";
    protected static final String MSG_CONFIRM_MISMATCH =
            "Mật khẩu xác nhận chưa khớp.";
    protected static final String MSG_INVALID_INPUT_400 =
            "Thông tin chưa hợp lệ. Vui lòng kiểm tra lại các trường đã nhập.";
    protected static final String MSG_DUPLICATE_EMAIL_409 =
            "Email này đã được đăng ký. Vui lòng sử dụng email khác hoặc đăng nhập.";

    protected WebDriverWait explicitWait() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
    }

    /** Bước 1-2 Main Event UC01: từ Trang chủ (/customer) nhấn nút 'Đăng ký' để mở màn hình /register. */
    protected RegisterPage openRegisterFromHome() {
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver()).openHome();
        Assert.assertTrue(header.isRegisterButtonDisplayed(),
                "Trang chủ phải hiển thị nút 'Đăng ký' cho khách chưa đăng nhập");
        header.clickRegister();
        explicitWait().until(ExpectedConditions.urlContains("/register"));
        return new RegisterPage(getDriver()).waitUntilLoaded();
    }

    /** Chờ chuyển hướng sang /login và xác minh thông báo đăng ký thành công. */
    protected LoginPage waitForRegisterSuccessOnLoginPage() {
        explicitWait().until(ExpectedConditions.urlContains("/login"));
        LoginPage loginPage = new LoginPage(getDriver());
        Assert.assertTrue(loginPage.isSuccessNoticeDisplayed(),
                "Trang /login phải hiển thị thông báo đăng ký thành công");
        Assert.assertEquals(loginPage.getSuccessNotice(), MSG_REGISTER_SUCCESS,
                "Nội dung thông báo đăng ký thành công");
        return loginPage;
    }

    /** Kiểm chứng bản ghi tài khoản mới lưu đúng trong bảng users (role, status, email chuẩn hóa, BCrypt). */
    protected AuthTestData.UserRecord assertRegisteredUserInDb(
            String expectedNormalizedEmail,
            String expectedFullName,
            String expectedPhone,
            String expectedRole,
            String rawPassword) {
        AuthTestData.UserRecord user = AuthTestData.findUserByExactEmail(expectedNormalizedEmail);
        Assert.assertNotNull(user,
                "Phải tồn tại bản ghi mới trong bảng users với email đã chuẩn hóa: " + expectedNormalizedEmail);
        Assert.assertEquals(user.fullName(), expectedFullName, "Họ và tên lưu trong CSDL");
        Assert.assertEquals(user.phone(), expectedPhone, "Số điện thoại lưu trong CSDL");
        Assert.assertEquals(user.role(), expectedRole, "Vai trò lưu trong CSDL");
        Assert.assertEquals(user.status(), "ACTIVE", "Trạng thái mặc định sau đăng ký phải là ACTIVE");
        Assert.assertNotEquals(user.passwordHash(), rawPassword, "Mật khẩu không được lưu dạng thuần");
        Assert.assertTrue(AuthTestData.isBcryptHash(user.passwordHash()),
                "Mật khẩu phải được mã hóa BCrypt ($2a$/$2b$/$2y$, độ dài 60 ký tự)");
        return user;
    }

    /** Xác minh tài khoản vừa tạo có thể đăng nhập ngay và chuyển về đúng cổng vai trò. */
    protected void assertCanLoginAndRedirect(LoginPage loginPage, String email, String password, String expectedUrlPart) {
        loginPage.login(email, password);
        explicitWait().until(ExpectedConditions.urlContains(expectedUrlPart));
        Assert.assertTrue(getDriver().getCurrentUrl().contains(expectedUrlPart),
                "Sau khi đăng nhập tài khoản vừa tạo phải chuyển tới '" + expectedUrlPart
                        + "', thực tế: " + getDriver().getCurrentUrl());
    }
}

