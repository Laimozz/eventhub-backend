package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChangePasswordPage extends BasePage {

    private final By currentPasswordInput = By.id("currentPassword");
    private final By newPasswordInput = By.id("newPassword");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By btnSubmit = By.cssSelector("button[type='submit']");
    private final By btnCancel = By.cssSelector("button[class*='btnCancel']");
    private final By fieldErrorTexts = By.cssSelector("p[class*='fieldErrorText']");
    private final By toastContainer = By.cssSelector("div[class*='toastContainer']");
    private final By toastTitle = By.cssSelector("h4[class*='toastTitle']");
    private final By toastBody = By.cssSelector("p[class*='toastMessage']");

    public ChangePasswordPage(WebDriver driver) {
        super(driver);
    }

    public ChangePasswordPage open() {
        open(ConfigurationManager.getBaseUrl() + "/customer/profile?mode=CHANGE_PASSWORD");
        return waitUntilLoaded();
    }

    public ChangePasswordPage waitUntilLoaded() {
        waitForVisibility(currentPasswordInput);
        return this;
    }

    public void enterCurrentPassword(String password) {
        type(currentPasswordInput, password);
    }

    public void enterNewPassword(String password) {
        type(newPasswordInput, password);
    }

    public void enterConfirmPassword(String password) {
        type(confirmPasswordInput, password);
    }

    public void clickSubmit() {
        click(btnSubmit);
    }

    public void clickCancel() {
        click(btnCancel);
    }

    public void changePassword(String currentPass, String newPass, String confirmPass) {
        if (currentPass != null && !currentPass.isEmpty()) {
            enterCurrentPassword(currentPass);
        }
        if (newPass != null && !newPass.isEmpty()) {
            enterNewPassword(newPass);
        }
        if (confirmPass != null && !confirmPass.isEmpty()) {
            enterConfirmPassword(confirmPass);
        }
        clickSubmit();
    }

    public boolean isToastOrSuccessDisplayed() {
        return waitForToastOrError();
    }

    /**
     * Chờ kết quả sau khi bấm xác nhận đổi mật khẩu (không bị chặn bởi implicit.wait).
     * Trả về "SUCCESS", "ERROR" hoặc "NONE".
     */
    public String waitForOutcome() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(10), Duration.ofMillis(100));
            return shortWait.until(d -> {
                if (hasDisplayedElementFast(d, fieldErrorTexts)) {
                    return "ERROR";
                }

                String title = getDisplayedTextFast(d, toastTitle).toLowerCase(Locale.ROOT);
                if (!title.isEmpty()) {
                    if (title.contains("thất bại")) {
                        return "ERROR";
                    }
                    if (title.contains("thành công")) {
                        return "SUCCESS";
                    }
                }

                if (hasDisplayedElementFast(d, toastContainer)) {
                    if (hasDisplayedElementFast(d, By.cssSelector("div[class*='toastIconCircle'][class*='error']"))) {
                        return "ERROR";
                    }
                    if (hasDisplayedElementFast(d, By.cssSelector("div[class*='toastIconCircle'][class*='success']"))) {
                        return "SUCCESS";
                    }
                }

                boolean exitedChangePasswordMode = !d.getCurrentUrl().contains("mode=CHANGE_PASSWORD")
                        && d.findElements(currentPasswordInput).isEmpty();
                if (exitedChangePasswordMode) {
                    return "SUCCESS";
                }
                return null;
            });
        } catch (Exception e) {
            return "NONE";
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    public boolean waitForSuccessToast() {
        return "SUCCESS".equals(waitForOutcome());
    }

    public boolean waitForErrorResponse() {
        return "ERROR".equals(waitForOutcome());
    }

    public boolean waitForToastOrError() {
        return !"NONE".equals(waitForOutcome());
    }

    public String getToastTitle() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return getDisplayedTextFast(driver, toastTitle);
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    public String getToastMessage() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            String body = getDisplayedTextFast(driver, toastBody);
            if (!body.isEmpty()) {
                return body;
            }
            return getDisplayedTextFast(driver, toastContainer);
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    public boolean isFieldErrorDisplayed() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return hasDisplayedElementFast(driver, fieldErrorTexts);
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    public String getFieldError() {
        String raw = getText(fieldErrorTexts);
        return raw.replaceFirst("^error\\s*", "").trim();
    }

    public List<String> getAllFieldErrors() {
        List<String> texts = new ArrayList<>();
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            for (WebElement el : driver.findElements(fieldErrorTexts)) {
                if (el.isDisplayed()) {
                    texts.add(el.getText().trim());
                }
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
        return texts;
    }

    private boolean hasDisplayedElementFast(WebDriver d, By locator) {
        try {
            for (WebElement element : d.findElements(locator)) {
                if (element.isDisplayed()) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private String getDisplayedTextFast(WebDriver d, By locator) {
        try {
            for (WebElement element : d.findElements(locator)) {
                if (element.isDisplayed()) {
                    return element.getText().trim();
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }
}
