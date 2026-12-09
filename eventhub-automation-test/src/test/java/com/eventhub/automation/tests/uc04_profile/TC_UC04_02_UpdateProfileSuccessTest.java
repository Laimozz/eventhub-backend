package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

public class TC_UC04_02_UpdateProfileSuccessTest extends ProfileTestSupport {

    @Test(description = "TC_UC04_02: Cập nhật thành công Họ tên, Số điện thoại và Ngày sinh với dữ liệu hợp lệ")
    public void testUpdateProfileSuccess() {
        ProfilePage profilePage = loginAndOpenEditProfile();
        String newFullName = "Nguyễn Gia Bảo Updated";
        String newPhone = "0912345678";
        String newBirthDateIso = "1999-05-15";

        // Bước 2-3: Cập nhật thông tin hợp lệ và nhấn Xác nhận
        profilePage.enterFullName(newFullName);
        profilePage.enterPhone(newPhone);
        profilePage.enterBirthDate(newBirthDateIso);
        profilePage.clickSubmit();

        // Bước 4: Kiểm tra thông báo thành công, giao diện xem và CSDL
        String toast = profilePage.waitForToastText();
        Assert.assertTrue(toast.contains("Cập nhật thông tin thành công"),
                "Phải hiển thị thông báo cập nhật thành công, thực tế: " + toast);

        profilePage.waitUntilViewLoaded();
        Assert.assertEquals(profilePage.getHeroFullName(), newFullName, "Họ tên mới phải hiển thị sau khi lưu");
        Assert.assertEquals(profilePage.getTileValue("Số điện thoại"), newPhone, "SĐT mới phải hiển thị sau khi lưu");
        Assert.assertEquals(profilePage.getTileValue("Ngày sinh"), "15/05/1999", "Ngày sinh mới phải hiển thị dạng DD/MM/YYYY");

        AuthTestData.ProfileRecord updatedInDb = AuthTestData.findProfileByEmail(getOriginalProfile().email());
        Assert.assertNotNull(updatedInDb, "Bản ghi user phải tồn tại trong CSDL");
        Assert.assertEquals(updatedInDb.fullName(), newFullName, "Cột full_name trong CSDL phải được cập nhật");
        Assert.assertEquals(updatedInDb.phone(), newPhone, "Cột phone trong CSDL phải được cập nhật");
        Assert.assertEquals(updatedInDb.dateOfBirth(), LocalDate.of(1999, 5, 15),
                "Cột date_of_birth trong CSDL phải được cập nhật");
    }
}

