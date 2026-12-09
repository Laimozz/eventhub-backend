package com.eventhub.automation.tests.uc05_change_password;

import com.eventhub.automation.pages.ChangePasswordPage;
import com.eventhub.automation.pages.RegisterPage;
import com.eventhub.automation.utils.DataHelper;
import com.eventhub.automation.utils.DatabaseCleaner;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC05_08_PasswordUsedOver45DaysTest extends ChangePasswordTestSupport {

    private static final String CURRENT_PASS = "CurrentPass@2026!";
    private static final String OLD_OVER_45_DAYS_PASS = "EventHub@123";

    @Test(description = "TC_UC05_08: Cho phép đổi lại mật khẩu đã sử dụng cách đây hơn 45 ngày")
    public void testPasswordUsedOver45DaysAllowed() {
        String email = DataHelper.generateRandomEmail();
        String fullName = DataHelper.generateRandomName();
        String phone = DataHelper.generateRandomPhone();

        // 1. Tạo mới tài khoản với mật khẩu hiện tại CurrentPass@2026!
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.register("CUSTOMER", fullName, email, phone, CURRENT_PASS, CURRENT_PASS);
        explicitWait().until(ExpectedConditions.urlContains("/login"));

        // 2. Chèn lịch sử mật khẩu EventHub@123 cách đây 60 ngày (> 45 ngày)
        boolean hasExpiredHistory = DatabaseCleaner.insertExpiredPasswordHistory(
                email, DatabaseCleaner.DEFAULT_PASSWORD_BCRYPT, 60);
        Assert.assertTrue(hasExpiredHistory,
                "Phải tồn tại bản ghi trong last_change_passwords có changed_at cách đây hơn 45 ngày");

        // 3. Đăng nhập bằng mật khẩu hiện tại
        loginWith(email, CURRENT_PASS);

        // 4. Đổi mật khẩu sang lại mật khẩu cũ hơn 45 ngày EventHub@123 -> thành công
        ChangePasswordPage changePasswordPage = new ChangePasswordPage(getDriver()).open();
        changePasswordPage.changePassword(CURRENT_PASS, OLD_OVER_45_DAYS_PASS, OLD_OVER_45_DAYS_PASS);

        Assert.assertEquals(changePasswordPage.waitForOutcome(), "SUCCESS",
                "Hệ thống phải cho phép đổi sang mật khẩu đã sử dụng cách đây hơn 45 ngày");
    }
}
