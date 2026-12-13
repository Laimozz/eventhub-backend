package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC23_08_NonOrganizerCannotAccessWalletPageTest extends WithdrawalTestSupport {

    @Test(description = "TC_UC23_08: Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Doanh thu & Rút tiền")
    public void testNonOrganizerCannotAccessWalletPage() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập tài khoản Customer thất bại");

        getDriver().get(ConfigurationManager.getBaseUrl() + "/organizer/wallet");

        OrganizerWalletPage page = new OrganizerWalletPage(getDriver());
        String currentUrl = getDriver().getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("/organizer/wallet") && page.isLoaded(),
                "Tài khoản Customer không được phép truy cập trang Doanh thu & Rút tiền của Ban tổ chức, URL: " + currentUrl);
    }
}

