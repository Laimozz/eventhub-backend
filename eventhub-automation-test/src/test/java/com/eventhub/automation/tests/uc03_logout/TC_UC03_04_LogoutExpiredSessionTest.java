package com.eventhub.automation.tests.uc03_logout;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC03_04_LogoutExpiredSessionTest extends LogoutTestSupport {

    @Test(description = "TC_UC03_04: Đăng xuất vẫn hoàn tất khi phiên làm việc đã hết hạn")
    public void testLogoutWhenSessionExpired() {
        String email = ConfigurationManager.getCustomerEmail();
        CustomerHeaderComponent header = loginAsCustomer();

        // Mô phỏng phiên đã hết hạn / bị thu hồi phía máy chủ trước khi bấm Đăng xuất
        AuthTestData.revokeAllRefreshTokens(email);
        Assert.assertEquals(AuthTestData.countActiveRefreshTokens(email), 0,
                "Phiên của tài khoản phải ở trạng thái đã thu hồi trước khi nhấn Đăng xuất");

        // Thực hiện Đăng xuất -> Xác nhận trên giao diện đang mở
        header.clickLogoutMenuItem();
        header.confirmLogout();

        // Hệ thống vẫn hoàn tất đăng xuất sạch sẽ và chuyển về trạng thái khách
        waitForRedirectToLogin();
        assertGuestHeaderOnHome();
    }
}

