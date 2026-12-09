package com.eventhub.automation.tests.uc03_logout;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC03_01_LogoutSuccessTest extends LogoutTestSupport {

    @Test(description = "TC_UC03_01: Đăng xuất thành công khi xác nhận trong hộp thoại")
    public void testLogoutSuccess() {
        String email = ConfigurationManager.getCustomerEmail();
        AuthTestData.requireUserWithRoleAndStatus(email, "CUSTOMER", "ACTIVE");
        int activeTokensBeforeLogin = AuthTestData.countActiveRefreshTokens(email);

        // Bước 1: Đăng nhập Customer và kiểm tra phiên active
        CustomerHeaderComponent header = loginAsCustomer();
        Assert.assertTrue(AuthTestData.countActiveRefreshTokens(email) > activeTokensBeforeLogin,
                "Phải có phiên active mới trong refresh_tokens sau khi đăng nhập");

        // Bước 2: Mở menu Tài khoản và kiểm tra đầy đủ các mục
        header.openAccountMenu();
        Assert.assertTrue(header.isAccountDropdownDisplayed(), "Menu tài khoản phải hiển thị");
        Assert.assertTrue(header.isProfileItemDisplayed(), "Mục 'Thông tin cá nhân' phải hiển thị");
        Assert.assertTrue(header.isChangePasswordItemDisplayed(), "Mục 'Đổi mật khẩu' phải hiển thị");
        Assert.assertTrue(header.isMyBookingsItemDisplayed(), "Mục 'Booking của tôi' phải hiển thị");
        Assert.assertTrue(header.isMyTicketsItemDisplayed(), "Mục 'Vé của tôi' phải hiển thị");
        Assert.assertTrue(header.isNotificationsItemDisplayed(), "Mục 'Thông báo' phải hiển thị");
        Assert.assertTrue(header.isLogoutItemDisplayed(), "Nút 'Đăng xuất' phải hiển thị");

        // Bước 3: Nhấn Đăng xuất -> kiểm tra hộp thoại xác nhận -> nhấn Xác nhận
        header.clickLogoutInOpenMenu();
        Assert.assertTrue(header.isLogoutModalDisplayed(), "Hộp thoại 'Xác nhận đăng xuất' phải hiển thị");
        Assert.assertEquals(header.getLogoutModalBodyText(), MSG_LOGOUT_CONFIRM_BODY,
                "Nội dung hộp thoại xác nhận đăng xuất");
        header.confirmLogout();

        // Bước 4: Điều hướng về /login, phiên bị thu hồi và quay lại /customer ở trạng thái khách
        waitForRedirectToLogin();
        Assert.assertEquals(AuthTestData.countActiveRefreshTokens(email), activeTokensBeforeLogin,
                "Phiên đăng nhập phải bị thu hồi trong bảng refresh_tokens");
        assertGuestHeaderOnHome();
    }
}
