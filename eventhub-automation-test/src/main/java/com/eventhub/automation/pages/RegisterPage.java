package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {
    private final By headingTitle = By.id("auth-title");
    private final By registerForm = By.cssSelector("form");
    private final By roleCustomerRadio = By.cssSelector("input[name='role'][value='CUSTOMER']");
    private final By roleOrganizerRadio = By.cssSelector("input[name='role'][value='ORGANIZER']");
    private final By fullNameInput = By.id("fullName");
    private final By emailInput = By.id("email");
    private final By phoneInput = By.id("phone");
    private final By phoneHint = By.id("phone-hint");
    private final By passwordInput = By.id("password");
    private final By passwordHint = By.id("password-hint");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By togglePasswordButton = By.cssSelector("button[aria-label='Hiện mật khẩu'], button[aria-label='Ẩn mật khẩu']");
    private final By toggleConfirmPasswordButton = By.cssSelector("button[aria-label='Hiện xác nhận mật khẩu'], button[aria-label='Ẩn xác nhận mật khẩu']");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By alertMessage = By.cssSelector("[role='alert']");
    private final By loginLink = By.cssSelector("a[href='/login']");

    private final By fullNameError = By.id("fullName-error");
    private final By passwordError = By.id("password-error");
    private final By confirmPasswordError = By.id("confirmPassword-error");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        open(ConfigurationManager.getBaseUrl() + "/register");
        return waitUntilLoaded();
    }

    public RegisterPage waitUntilLoaded() {
        waitForVisibility(headingTitle);
        waitForVisibility(fullNameInput);
        return this;
    }

    public String getHeadingText() {
        return getText(headingTitle);
    }

    public void selectCustomerRole() {
        click(roleCustomerRadio);
    }

    public void selectOrganizerRole() {
        click(roleOrganizerRadio);
    }

    public boolean isCustomerRoleSelected() {
        return waitForVisibility(roleCustomerRadio).isSelected();
    }

    public boolean isOrganizerRoleSelected() {
        return waitForVisibility(roleOrganizerRadio).isSelected();
    }

    public void enterFullName(String fullName) {
        type(fullNameInput, fullName);
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public void enterPhone(String phone) {
        type(phoneInput, phone);
    }

    public void enterPassword(String password) {
        type(passwordInput, password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        type(confirmPasswordInput, confirmPassword);
    }

    public void clickSubmit() {
        click(submitButton);
    }

    public void clickLoginLink() {
        click(loginLink);
    }

    public void register(String role, String fullName, String email, String phone, String password, String confirmPassword) {
        if ("ORGANIZER".equalsIgnoreCase(role)) {
            selectOrganizerRole();
        } else {
            selectCustomerRole();
        }
        enterFullName(fullName);
        enterEmail(email);
        if (phone != null) {
            enterPhone(phone);
        }
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
        clickSubmit();
    }

    public String getPhoneHint() {
        return getText(phoneHint);
    }

    public String getPasswordHint() {
        return getText(passwordHint);
    }

    public String getSubmitButtonText() {
        return getText(submitButton);
    }

    public boolean isSubmitButtonEnabled() {
        return waitForVisibility(submitButton).isEnabled();
    }

    public String getFullNameValue() {
        return waitForVisibility(fullNameInput).getAttribute("value");
    }

    public String getEmailValue() {
        return waitForVisibility(emailInput).getAttribute("value");
    }

    public String getPhoneValue() {
        return waitForVisibility(phoneInput).getAttribute("value");
    }

    public String getPasswordInputType() {
        return waitForVisibility(passwordInput).getAttribute("type");
    }

    public String getConfirmPasswordInputType() {
        return waitForVisibility(confirmPasswordInput).getAttribute("type");
    }

    public void togglePasswordVisibility() {
        click(togglePasswordButton);
    }

    public void toggleConfirmPasswordVisibility() {
        click(toggleConfirmPasswordButton);
    }

    public String getPasswordToggleAriaPressed() {
        return waitForVisibility(togglePasswordButton).getAttribute("aria-pressed");
    }

    public String getConfirmPasswordToggleAriaPressed() {
        return waitForVisibility(toggleConfirmPasswordButton).getAttribute("aria-pressed");
    }

    public String getFullNameAriaInvalid() {
        return waitForVisibility(fullNameInput).getAttribute("aria-invalid");
    }

    public String getPasswordAriaInvalid() {
        return waitForVisibility(passwordInput).getAttribute("aria-invalid");
    }

    public String getConfirmPasswordAriaInvalid() {
        return waitForVisibility(confirmPasswordInput).getAttribute("aria-invalid");
    }

    public void waitForFormIdle() {
        wait.until(d -> {
            var forms = d.findElements(registerForm);
            return !forms.isEmpty() && !"true".equals(forms.get(0).getAttribute("aria-busy"));
        });
    }

    public String getAlertError() {
        return getText(alertMessage);
    }

    public String waitForAlertError() {
        waitForVisibility(alertMessage);
        waitForFormIdle();
        return getText(alertMessage);
    }

    public boolean isAlertErrorDisplayed() {
        return isDisplayed(alertMessage);
    }

    public boolean isFullNameErrorDisplayed() {
        return isDisplayed(fullNameError);
    }

    public boolean isPasswordErrorDisplayed() {
        return isDisplayed(passwordError);
    }

    public boolean isConfirmPasswordErrorDisplayed() {
        return isDisplayed(confirmPasswordError);
    }

    public String getFullNameError() {
        return getText(fullNameError);
    }

    public String getPasswordError() {
        return getText(passwordError);
    }

    public String getConfirmPasswordError() {
        return getText(confirmPasswordError);
    }
}
