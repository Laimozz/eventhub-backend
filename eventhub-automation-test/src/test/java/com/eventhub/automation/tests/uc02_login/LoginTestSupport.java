package com.eventhub.automation.tests.uc02_login;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

/** Các hằng thông báo và bước dùng chung cho kịch bản UC02 - Đăng nhập. */
public abstract class LoginTestSupport extends BaseTest {

    protected static final String MSG_INVALID_CREDENTIALS_OR_LOCKED =
            "Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.";

    protected WebDriverWait explicitWait() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
    }

    /** Mở trang đăng nhập bằng cách nhấn nút 'Đăng nhập' từ trang chủ /customer. */
    protected LoginPage openLoginFromHome() {
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver()).openHome();
        Assert.assertTrue(header.isLoginButtonDisplayed(),
                "Trang chủ phải hiển thị nút 'Đăng nhập' cho khách chưa đăng nhập");
        header.clickLogin();
        explicitWait().until(ExpectedConditions.urlContains("/login"));
        return new LoginPage(getDriver()).waitUntilLoaded();
    }

    /** Chờ trình duyệt rời khỏi /login và chuyển đúng tới đường dẫn mong đợi. */
    protected void waitForRedirectTo(String expectedUrlPart) {
        explicitWait().until(d -> !d.getCurrentUrl().contains("/login") && d.getCurrentUrl().contains(expectedUrlPart));
        Assert.assertTrue(getDriver().getCurrentUrl().contains(expectedUrlPart),
                "Sau khi đăng nhập phải điều hướng tới '" + expectedUrlPart
                        + "', thực tế: " + getDriver().getCurrentUrl());
    }

    /** Kiểm tra localStorage không lưu token xác thực (hệ thống dùng HttpOnly cookie). */
    protected void assertLocalStorageEmpty() {
        Object length = ((JavascriptExecutor) getDriver()).executeScript("return window.localStorage.length;");
        Assert.assertEquals(((Number) length).intValue(), 0,
                "Không được lưu token đăng nhập vào localStorage (phải dùng HttpOnly cookie)");
    }

    /** Tải lại trang và kiểm tra phiên đăng nhập vẫn được duy trì tại đường dẫn mong đợi. */
    protected void assertSessionPersistsAfterReload(String expectedUrlPart) {
        getDriver().navigate().refresh();
        explicitWait().until(d -> !d.getCurrentUrl().contains("/login") && d.getCurrentUrl().contains(expectedUrlPart));
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Sau khi tải lại trang phải giữ nguyên phiên đăng nhập, không bị đẩy về /login");
        Assert.assertTrue(getDriver().getCurrentUrl().contains(expectedUrlPart),
                "Sau khi tải lại trang phải ở lại vùng '" + expectedUrlPart
                        + "', thực tế: " + getDriver().getCurrentUrl());
    }
}

