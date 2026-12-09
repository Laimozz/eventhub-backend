package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC04_07_CancelEditAndReadOnlyRoleTest extends ProfileTestSupport {

    @Test(description = "TC_UC04_07: Hủy chỉnh sửa giữ nguyên thông tin gốc và kiểm tra trường Vai trò chỉ đọc")
    public void testCancelEditAndReadOnlyRole() {
        ProfilePage profilePage = loginAndOpenEditProfile();
        String originalName = getOriginalProfile().fullName();
        String originalPhone = getOriginalProfile().phone();

        // Bước 1: Kiểm tra ô Vai trò ở chế độ chỉ đọc (disabled)
        Assert.assertTrue(profilePage.isRoleFieldReadOnly(),
                "Ô Vai trò phải ở chế độ chỉ đọc (disabled), không cho người dùng sửa");

        // Bước 2-3: Nhập thay đổi tạm rồi nhấn Hủy
        profilePage.enterFullName("Tên Tạm Không Lưu");
        profilePage.enterPhone("0999888777");
        profilePage.clickCancel();

        // Kiểm tra quay về giao diện xem với dữ liệu gốc không đổi
        Assert.assertEquals(profilePage.getHeroFullName(), originalName,
                "Họ tên phải giữ nguyên dữ liệu gốc sau khi bấm Hủy");
        Assert.assertEquals(profilePage.getTileValue("Số điện thoại"), originalPhone,
                "Số điện thoại phải giữ nguyên dữ liệu gốc sau khi bấm Hủy");

        AuthTestData.ProfileRecord dbAfter = AuthTestData.findProfileByEmail(getOriginalProfile().email());
        Assert.assertEquals(dbAfter.fullName(), originalName, "full_name trong CSDL không được thay đổi");
        Assert.assertEquals(dbAfter.phone(), originalPhone, "phone trong CSDL không được thay đổi");
    }
}

