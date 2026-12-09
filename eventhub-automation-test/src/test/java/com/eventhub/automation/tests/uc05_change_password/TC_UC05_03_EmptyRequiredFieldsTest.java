package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ChangePasswordPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class TC_UC05_03_EmptyRequiredFieldsTest extends ChangePasswordTestSupport {

    @Test(description = "TC_UC05_03: Đổi mật khẩu thất bại khi để trống các trường bắt buộc")
    public void testEmptyRequiredFields() {
        loginDefaultCustomer();
        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();

        // Trường hợp 1: Để trống cả 3 trường
        changePasswordPage.clickSubmit();
        List<String> allErrors = changePasswordPage.getAllFieldErrors();
        Assert.assertEquals(allErrors.size(), 3, "Phải hiển thị đủ 3 thông báo lỗi khi để trống cả 3 ô");

        // Trường hợp 2: Nhập mật khẩu hiện tại, bỏ trống mật khẩu mới và xác nhận
        changePasswordPage.enterCurrentPassword(ConfigurationManager.getCustomerPassword());
        changePasswordPage.clickSubmit();
        List<String> twoErrors = changePasswordPage.getAllFieldErrors();
        Assert.assertTrue(twoErrors.stream().anyMatch(e -> e.contains("Mật khẩu mới không được để trống")),
                "Phải báo lỗi mật khẩu mới không được để trống");

        // Trường hợp 3: Nhập mật khẩu mới, bỏ trống xác nhận mật khẩu
        changePasswordPage.enterNewPassword("NewPass@2026!");
        changePasswordPage.clickSubmit();
        List<String> confirmErrors = changePasswordPage.getAllFieldErrors();
        Assert.assertTrue(confirmErrors.stream().anyMatch(e -> e.contains("Vui lòng nhập lại mật khẩu mới")),
                "Phải báo lỗi yêu cầu nhập lại mật khẩu mới để xác nhận");
    }
}
