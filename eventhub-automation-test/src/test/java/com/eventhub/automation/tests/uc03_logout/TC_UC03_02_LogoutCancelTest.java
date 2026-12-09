package com.eventhub.automation.tests.uc03_logout;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC03_02_LogoutCancelTest extends LogoutTestSupport {

    @Test(description = "TC_UC03_02: Hủy bỏ đăng xuất khi chọn 'Hủy' trong hộp thoại xác nhận")
    public void testLogoutCancel() {
        String email = ConfigurationManager.getCustomerEmail();
        CustomerHeaderComponent header = loginAsCustomer();
        int activeTokensBeforeCancel = AuthTestData.countActiveRefreshTokens(email);

        // Bước 1-2: Mở hộp thoại xác nhận đăng xuất rồi nhấn 'Hủy'
        header.clickLogoutMenuItem();
        Assert.assertTrue(header.isLogoutModalDisplayed(), "Hộp thoại xác nhận đăng xuất phải hiển thị");
        header.cancelLogout();

        // Bước 3: Hộp thoại đóng lại, phiên và trạng thái đăng nhập được giữ nguyên
        Assert.assertFalse(header.isLogoutModalDisplayed(), "Hộp thoại xác nhận đăng xuất phải đóng sau khi bấm Hủy");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer"),
                "Người dùng vẫn phải ở lại giao diện /customer");
        Assert.assertTrue(header.isUserLoggedIn(),
                "Menu tài khoản phải tiếp tục hiển thị khi chọn Hủy");
        Assert.assertEquals(AuthTestData.countActiveRefreshTokens(email), activeTokensBeforeCancel,
                "Phiên đăng nhập trong bảng refresh_tokens không được bị thu hồi khi chọn Hủy");
    }
}
