package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC04_03_UpdateFailedEmptyFullNameTest extends ProfileTestSupport {

    @Test(description = "TC_UC04_03: Cập nhật thất bại khi để trống Họ và tên")
    public void testUpdateFailedEmptyFullName() {
        ProfilePage profilePage = loginAndOpenEditProfile();
        String originalName = getOriginalProfile().fullName();

        // Trường hợp 1: Xóa trắng Họ và tên
        profilePage.enterFullName("");
        profilePage.clickSubmit();
        Assert.assertEquals(profilePage.getFirstFieldError(), MSG_FULL_NAME_EMPTY,
                "Phải báo lỗi Họ và tên không được để trống");
        Assert.assertTrue(profilePage.isEditFormDisplayed(), "Phải giữ nguyên ở form chỉnh sửa");

        // Trường hợp 2: Chỉ nhập khoảng trắng
        profilePage.enterFullName("   ");
        profilePage.clickSubmit();
        Assert.assertEquals(profilePage.getFirstFieldError(), MSG_FULL_NAME_EMPTY,
                "Họ và tên chỉ chứa khoảng trắng cũng phải bị chặn");

        AuthTestData.ProfileRecord dbAfter = AuthTestData.findProfileByEmail(getOriginalProfile().email());
        Assert.assertEquals(dbAfter.fullName(), originalName,
                "Dữ liệu full_name trong CSDL không được thay đổi");
    }
}
