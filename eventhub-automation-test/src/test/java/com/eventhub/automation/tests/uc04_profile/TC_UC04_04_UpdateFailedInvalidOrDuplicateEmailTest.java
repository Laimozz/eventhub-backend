package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC04_04_UpdateFailedInvalidOrDuplicateEmailTest extends ProfileTestSupport {

    @Test(description = "TC_UC04_04: Cập nhật thất bại khi Email sai định dạng hoặc đã được tài khoản khác sử dụng")
    public void testUpdateFailedInvalidOrDuplicateEmail() {
        String otherEmail = ConfigurationManager.getSecondCustomerEmail();
        AuthTestData.requireUserExists(otherEmail);

        ProfilePage profilePage = loginAndOpenEditProfile();
        String originalEmail = getOriginalProfile().email();

        // Trường hợp 1: Email sai định dạng -> client chặn lưu
        profilePage.enterEmail("email_sai_dinh_dang");
        profilePage.clickSubmit();
        Assert.assertEquals(profilePage.getFirstFieldError(), MSG_EMAIL_INVALID,
                "Phải báo lỗi Email không đúng định dạng");
        Assert.assertTrue(profilePage.isEditFormDisplayed(), "Phải ở lại form chỉnh sửa khi email sai định dạng");

        // Trường hợp 2: Email trùng tài khoản khác -> backend trả 409 Conflict
        profilePage.enterEmail(otherEmail);
        profilePage.clickSubmit();
        String toast = profilePage.waitForToastText();
        Assert.assertTrue(toast.contains("Email đã được sử dụng") || toast.contains("Email này đã được sử dụng"),
                "Phải báo lỗi email đã được tài khoản khác sử dụng, thực tế: " + toast);
        Assert.assertTrue(profilePage.isEditFormDisplayed(), "Phải ở lại form chỉnh sửa khi email trùng");

        AuthTestData.ProfileRecord dbAfter = AuthTestData.findProfileByEmail(originalEmail);
        Assert.assertNotNull(dbAfter, "Email gốc trong CSDL không được bị thay đổi");
    }
}

