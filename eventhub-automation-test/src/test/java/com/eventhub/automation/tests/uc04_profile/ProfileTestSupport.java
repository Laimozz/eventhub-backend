package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;

import java.time.Duration;

/** Các bước dùng chung và tự động khôi phục hồ sơ gốc cho kịch bản UC04 - Cập nhật hồ sơ cá nhân. */
public abstract class ProfileTestSupport extends BaseTest {

    protected static final String MSG_FULL_NAME_EMPTY = "Họ và tên không được để trống.";
    protected static final String MSG_EMAIL_INVALID = "Email không đúng định dạng (ví dụ: example@domain.com).";
    protected static final String MSG_PHONE_INVALID = "Số điện thoại không đúng định dạng (gồm 10 chữ số, ví dụ: 0908123456).";
    protected static final String MSG_BIRTHDATE_FUTURE = "Ngày sinh phải trước ngày hiện tại.";
    protected static final String MSG_AVATAR_INVALID_FORMAT = "Định dạng ảnh không hợp lệ. Vui lòng chọn tệp định dạng JPG hoặc PNG.";

    private AuthTestData.ProfileRecord originalProfile;

    protected WebDriverWait explicitWait() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
    }

    /** Đăng nhập Customer mặc định và lưu ảnh chụp hồ sơ gốc để tự động khôi phục sau test. */
    protected AuthTestData.ProfileRecord loginCustomerAndCaptureProfile() {
        String email = ConfigurationManager.getCustomerEmail();
        String password = ConfigurationManager.getCustomerPassword();
        AuthTestData.requireUserWithRoleAndStatus(email, "CUSTOMER", "ACTIVE");
        originalProfile = AuthTestData.findProfileByEmail(email);

        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);
        explicitWait().until(d -> !d.getCurrentUrl().contains("/login") && d.getCurrentUrl().contains("/customer"));
        return originalProfile;
    }

    /** Mở trang Thông tin cá nhân qua menu Tài khoản trên header. */
    protected ProfilePage openProfileViaHeaderMenu() {
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        header.clickProfileMenuItem();
        explicitWait().until(d -> d.getCurrentUrl().contains("/customer/profile"));
        return new ProfilePage(getDriver()).waitUntilViewLoaded();
    }

    /** Đăng nhập Customer và mở sẵn form chỉnh sửa thông tin cá nhân. */
    protected ProfilePage loginAndOpenEditProfile() {
        loginCustomerAndCaptureProfile();
        ProfilePage profilePage = new ProfilePage(getDriver()).open();
        profilePage.clickEditProfile();
        return profilePage;
    }

    protected AuthTestData.ProfileRecord getOriginalProfile() {
        return originalProfile;
    }

    @AfterMethod(alwaysRun = true)
    public void restoreOriginalProfile(ITestResult result) {
        if (originalProfile != null && ConfigurationManager.isDbRollbackEnabled()) {
            AuthTestData.restoreProfile(originalProfile);
            originalProfile = null;
        }
    }
}

