package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC04_01_ViewProfileDetailsTest extends ProfileTestSupport {

    @Test(description = "TC_UC04_01: Xem thông tin cá nhân từ menu Tài khoản và đối chiếu dữ liệu CSDL")
    public void testViewProfileDetails() {
        AuthTestData.ProfileRecord dbProfile = loginCustomerAndCaptureProfile();

        // Bước 1-2: Từ trang chủ mở menu Tài khoản -> chọn 'Thông tin cá nhân'
        ProfilePage profilePage = openProfileViaHeaderMenu();

        // Bước 3: Đối chiếu dữ liệu hiển thị với bảng users
        Assert.assertTrue(profilePage.getHeadlineTitle().contains("Thông tin cá nhân"),
                "Tiêu đề trang phải là 'Thông tin cá nhân'");
        Assert.assertEquals(profilePage.getHeroFullName(), dbProfile.fullName(),
                "Họ và tên ở phần đầu hồ sơ phải khớp CSDL");
        Assert.assertEquals(profilePage.getTileValue("Họ và tên"), dbProfile.fullName(),
                "Ô Họ và tên phải khớp CSDL");
        Assert.assertEquals(profilePage.getTileValue("Địa chỉ Email"), dbProfile.email(),
                "Ô Địa chỉ Email phải khớp CSDL");
        Assert.assertEquals(profilePage.getTileValue("Số điện thoại"), dbProfile.phone(),
                "Ô Số điện thoại phải khớp CSDL");
        Assert.assertTrue(profilePage.getTileValue("Vai trò tài khoản").contains("Customer"),
                "Ô Vai trò tài khoản phải hiển thị Customer");
        Assert.assertTrue(profilePage.isEditButtonDisplayed(),
                "Nút 'Chỉnh sửa thông tin cá nhân' phải hiển thị");
    }
}
