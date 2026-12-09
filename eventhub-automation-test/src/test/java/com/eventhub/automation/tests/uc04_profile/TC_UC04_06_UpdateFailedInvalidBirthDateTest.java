package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

public class TC_UC04_06_UpdateFailedInvalidBirthDateTest extends ProfileTestSupport {

    @Test(description = "TC_UC04_06: Cập nhật thất bại khi Ngày sinh không trước ngày hiện tại")
    public void testUpdateFailedInvalidBirthDate() {
        ProfilePage profilePage = loginAndOpenEditProfile();
        LocalDate originalDob = getOriginalProfile().dateOfBirth();

        // Trường hợp 1: Ngày sinh ở tương lai -> client chặn lưu
        profilePage.enterBirthDate("2030-01-01");
        profilePage.clickSubmit();
        Assert.assertEquals(profilePage.getFirstFieldError(), MSG_BIRTHDATE_FUTURE,
                "Ngày sinh trong tương lai phải báo lỗi");
        Assert.assertTrue(profilePage.isEditFormDisplayed(), "Phải giữ nguyên ở form chỉnh sửa");

        // Trường hợp 2: Ngày sinh bằng đúng ngày hôm nay -> backend @Past trả 400
        String todayIso = LocalDate.now().toString();
        profilePage.enterBirthDate(todayIso);
        profilePage.clickSubmit();
        Assert.assertTrue(profilePage.getFirstFieldError().contains("Ngày sinh phải trước ngày hiện tại")
                        || profilePage.waitForToastText().contains("Ngày sinh phải trước ngày hiện tại"),
                "Ngày sinh bằng ngày hiện tại phải bị từ chối");
        Assert.assertTrue(profilePage.isEditFormDisplayed(), "Phải giữ nguyên ở form chỉnh sửa");

        AuthTestData.ProfileRecord dbAfter = AuthTestData.findProfileByEmail(getOriginalProfile().email());
        Assert.assertEquals(dbAfter.dateOfBirth(), originalDob,
                "Dữ liệu date_of_birth trong CSDL không được thay đổi");
    }
}

