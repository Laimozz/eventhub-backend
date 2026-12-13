package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC23_03_NewOrganizerZeroBalanceEmptyHistoryTest extends WithdrawalTestSupport {

    @Test(description = "TC_UC23_03: Ban tổ chức chưa có doanh thu hiển thị số dư bằng 0 và lịch sử yêu cầu rút tiền trống")
    public void testNewOrganizerZeroBalanceEmptyHistory() {
        String newOrganizerEmail = createEmptyOrganizerAccount();

        new LoginPage(getDriver()).open().login(
                newOrganizerEmail,
                ConfigurationManager.getOrganizerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập tài khoản Organizer mới thất bại");

        OrganizerWalletPage page = new OrganizerWalletPage(getDriver()).open();
        Assert.assertTrue(page.isLoaded(), "Trang Doanh thu & Quản lý số dư phải tải thành công");

        Assert.assertTrue(page.getAvailableBalanceText().startsWith("0"),
                "Số dư khả dụng phải bằng 0 đ, thực tế: " + page.getAvailableBalanceText());
        Assert.assertTrue(page.getTotalWithdrawnText().startsWith("0"),
                "Tổng tiền đã rút phải bằng 0 đ, thực tế: " + page.getTotalWithdrawnText());
        Assert.assertEquals(page.getHistoryRowCount(), 0,
                "Lịch sử yêu cầu rút tiền phải có 0 dòng");
        Assert.assertTrue(page.isHistoryEmptyDisplayed(),
                "Phải hiển thị thông báo lịch sử yêu cầu rút tiền trống");
    }
}

