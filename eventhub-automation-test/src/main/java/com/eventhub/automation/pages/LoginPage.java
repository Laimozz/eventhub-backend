package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LoginPage extends BasePage {
    private final By headingTitle = By.id("auth-title");
    private final By loginForm = By.cssSelector("form");
    private final By formInputs = By.cssSelector("form input");
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By togglePasswordButton = By.cssSelector("button[aria-label='Hiện mật khẩu'], button[aria-label='Ẩn mật khẩu']");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By alertMessage = By.cssSelector("[role='alert']");
    private final By successNotice = By.cssSelector("[role='status']");
    private final By registerLink = By.cssSelector("a[href='/register']");
    private final By switchRegisterLink = By.xpath("//p[contains(., 'Chưa có tài khoản')]//a[@href='/register']");
    private final By forgotPasswordIndicator = By.xpath("//*[contains(text(), 'Quên mật khẩu')] | //a[contains(@href, 'forgot')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        open(ConfigurationManager.getBaseUrl() + "/login");
        return waitUntilLoaded();
    }

    public LoginPage waitUntilLoaded() {
        waitForVisibility(headingTitle);
        waitForVisibility(emailInput);
        return this;
    }

    public String getHeadingText() {
        return getText(headingTitle);
    }

    public int getFormInputCount() {
        return driver.findElements(formInputs).size();
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public void enterPassword(String password) {
        type(passwordInput, password);
    }

    public void clickSubmit() {
        click(submitButton);
    }

    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickSubmit();
        try {
            wait.until(d -> !d.getCurrentUrl().contains("/login") || isErrorMessageDisplayed());
        } catch (Exception ignored) {
        }
    }

    public void waitForFormIdle() {
        wait.until(d -> {
            var forms = d.findElements(loginForm);
            return !forms.isEmpty() && !"true".equals(forms.get(0).getAttribute("aria-busy"));
        });
    }

    public String getEmailValue() {
        return waitForVisibility(emailInput).getAttribute("value");
    }

    public boolean isEmailValueMissing() {
        return isValueMissing(waitForVisibility(emailInput));
    }

    public boolean isPasswordValueMissing() {
        return isValueMissing(waitForVisibility(passwordInput));
    }

    private boolean isValueMissing(WebElement element) {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return Boolean(arguments[0].validity && arguments[0].validity.valueMissing);", element);
        return Boolean.TRUE.equals(result);
    }

    public String getPasswordInputType() {
        return waitForVisibility(passwordInput).getAttribute("type");
    }

    public void togglePasswordVisibility() {
        click(togglePasswordButton);
    }

    public String getPasswordToggleAriaPressed() {
        return waitForVisibility(togglePasswordButton).getAttribute("aria-pressed");
    }

    public boolean isSubmitButtonEnabled() {
        return waitForVisibility(submitButton).isEnabled();
    }

    public boolean hasForgotPasswordLink() {
        return isDisplayed(forgotPasswordIndicator);
    }

    public String getErrorMessage() {
        return getText(alertMessage);
    }

    public String waitForErrorMessage() {
        waitForVisibility(alertMessage);
        waitForFormIdle();
        return getText(alertMessage);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(alertMessage);
    }

    public String getSuccessNotice() {
        return getText(successNotice);
    }

    public boolean isSuccessNoticeDisplayed() {
        return isDisplayed(successNotice);
    }

    public void clickRegisterLink() {
        click(registerLink);
    }

    public void clickSwitchRegisterLink() {
        click(switchRegisterLink);
    }
}
