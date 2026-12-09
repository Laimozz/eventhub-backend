package com.eventhub.automation.tests.uc01_register;

import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.AuthTestData;
import com.eventhub.automation.utils.DataHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC01_08_RegisterFailedEmptyRequiredFieldsTest extends RegisterTestSupport {

    @Test(description = "TC_UC01_08: Đăng ký thất bại khi để trống các trường bắt buộc (Exception 3.1)")
    public void testRegisterFailedEmptyRequiredFields() {
        int usersBefore = AuthTestData.countUsers();

        RegisterPage registerPage = new RegisterPage(getDriver()).open();

        // Trường hợp 1: Bấm Đăng ký khi để trống toàn bộ các ô
        registerPage.clickSubmit();
        Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                "Không được chuyển trang khi để trống toàn bộ trường bắt buộc");
        Assert.assertEquals(registerPage.getFullNameError(), MSG_FULL_NAME_REQUIRED,
                "Phải hiển thị lỗi yêu cầu nhập họ và tên");
        Assert.assertEquals(registerPage.getPasswordError(), MSG_PASSWORD_MIN_OR_BLANK,
                "Phải hiển thị lỗi yêu cầu nhập mật khẩu tối thiểu 8 ký tự");

        // Trường hợp 2: Họ và tên chỉ chứa khoảng trắng, các trường khác hợp lệ
        registerPage.enterFullName("   ");
        registerPage.enterEmail(DataHelper.generateRandomEmail());
        registerPage.enterPassword("EventHub@123");
        registerPage.enterConfirmPassword("EventHub@123");
        registerPage.clickSubmit();

        Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                "Không được submit khi Họ và tên chỉ gồm khoảng trắng");
        Assert.assertEquals(registerPage.getFullNameError(), MSG_FULL_NAME_REQUIRED,
                "Họ và tên toàn khoảng trắng phải báo lỗi bắt buộc");
        Assert.assertEquals(registerPage.getFullNameAriaInvalid(), "true",
                "Ô Họ và tên phải được đánh dấu aria-invalid=true");

        // Trường hợp 3: Họ tên + Mật khẩu hợp lệ, bỏ trống riêng trường Email -> backend trả 400
        registerPage.enterFullName("Nguyễn Văn Kiểm Thử");
        registerPage.enterEmail("");
        registerPage.clickSubmit();

        Assert.assertEquals(registerPage.waitForAlertError(), MSG_INVALID_INPUT_400,
                "Để trống Email phải nhận lỗi 400 từ hệ thống");
        Assert.assertFalse(registerPage.isFullNameErrorDisplayed(),
                "Lỗi họ tên trước đó phải được xóa khi đã nhập Họ và tên hợp lệ");
        Assert.assertTrue(registerPage.getCurrentUrl().contains("/register"),
                "Phải ở lại /register khi để trống Email");

        Assert.assertEquals(AuthTestData.countUsers(), usersBefore,
                "Không được tạo bản ghi mới nào trong bảng users");
    }
}
