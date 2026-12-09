package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC04_05_UpdateFailedInvalidPhoneTest extends ProfileTestSupport {

    private static final String[] INVALID_PHONES = {
            "0378abc",       // chứa ký tự chữ
            "090812345",     // 9 chữ số (thiếu 1 số)
            "090812345678"   // 12 chữ số (dư số)
    };

    @Test(description = "TC_UC04_05: Cập nhật thất bại khi Số điện thoại sai định dạng hoặc không đủ 10 chữ số")
    public void testUpdateFailedInvalidPhone() {
        ProfilePage profilePage = loginAndOpenEditProfile();
        String originalPhone = getOriginalProfile().phone();

        for (String invalidPhone : INVALID_PHONES) {
            profilePage.enterPhone(invalidPhone);
            profilePage.clickSubmit();

            Assert.assertEquals(profilePage.getFirstFieldError(), MSG_PHONE_INVALID,
                    "Phải báo lỗi định dạng SĐT cho giá trị: " + invalidPhone);
            Assert.assertTrue(profilePage.isEditFormDisplayed(),
                    "Phải ở lại form chỉnh sửa khi SĐT không hợp lệ: " + invalidPhone);
        }

        AuthTestData.ProfileRecord dbAfter = AuthTestData.findProfileByEmail(getOriginalProfile().email());
        Assert.assertEquals(dbAfter.phone(), originalPhone,
                "Dữ liệu phone trong CSDL không được thay đổi");
    }
}

