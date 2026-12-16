package com.eventhub.automation.tests.admin_refunds;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class NonAdminCannotAccessRefundsTest extends RefundTestSupport {

    @Test(description = "Chặn tài khoản không phải Quản trị viên truy cập trang Hoàn tiền sự kiện đã hủy")
    public void testNonAdminCannotAccessRefunds() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập Khách hàng thất bại");

        getDriver().get(ConfigurationManager.getBaseUrl() + "/admin/refunds");
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> !d.getCurrentUrl().contains("/admin/refunds"));
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/admin/refunds"),
                "Tài khoản Khách hàng không được phép truy cập trang Hoàn tiền của Admin");
    }
}

