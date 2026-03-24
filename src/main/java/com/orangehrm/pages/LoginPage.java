package com.orangehrm.pages;

import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * LoginPage - Page Object Model for OrangeHRM Login Page.
 * Contains all locators and actions related to the login page.
 * No Selenium code or locators should exist in test classes.
 */
public class LoginPage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // ─── Locators ─────────────────────────────────────────────────────────────

    @FindBy(css = ".orangehrm-login-branding img")
    private WebElement loginLogo;

    @FindBy(css = ".orangehrm-login-title")
    private WebElement loginTitle;

    @FindBy(css = "input[name='username']")
    private WebElement usernameField;

    @FindBy(css = "input[name='password']")
    private WebElement passwordField;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    @FindBy(css = ".oxd-alert-content-text")
    private WebElement errorMessageAlert;

    @FindBy(css = ".oxd-form")
    private WebElement loginForm;

    // Validation messages (Required field)
    private final By usernameRequiredMsg =
            By.xpath("//input[@name='username']/following-sibling::span[contains(@class,'oxd-input-field-error-message')]");
    private final By passwordRequiredMsg =
            By.xpath("//input[@name='password']/following-sibling::span[contains(@class,'oxd-input-field-error-message')]");

    // ─── Constructor ──────────────────────────────────────────────────────────

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    @Step("Verify login page title equals 'OrangeHRM'")
    public String getPageTitle() {
        String title = driver.getTitle();
        log.info("Page title retrieved: '{}'", title);
        return title;
    }

    @Step("Check if login logo is displayed")
    public boolean isLoginLogoDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(loginLogo));
            boolean displayed = loginLogo.isDisplayed();
            log.info("Login logo displayed: {}", displayed);
            return displayed;
        } catch (Exception e) {
            log.warn("Login logo not visible: {}", e.getMessage());
            return false;
        }
    }

    @Step("Check if login form is visible")
    public boolean isLoginFormVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(loginForm));
            boolean visible = loginForm.isDisplayed();
            log.info("Login form visible: {}", visible);
            return visible;
        } catch (Exception e) {
            log.warn("Login form not visible: {}", e.getMessage());
            return false;
        }
    }

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        wait.until(ExpectedConditions.elementToBeClickable(usernameField));
        usernameField.clear();
        usernameField.sendKeys(username);
        log.info("Entered username: '{}'", username);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        wait.until(ExpectedConditions.elementToBeClickable(passwordField));
        passwordField.clear();
        passwordField.sendKeys(password);
        log.info("Password entered");
        return this;
    }

    @Step("Click Login button")
    public DashboardPage clickLoginButton() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginButton.click();
        log.info("Login button clicked");
        return new DashboardPage(driver);
    }

    @Step("Click Login button expecting failure")
    public LoginPage clickLoginButtonExpectingFailure() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginButton.click();
        log.info("Login button clicked (expecting failure)");
        return this;
    }

    @Step("Perform login with username: {username}")
    public DashboardPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLoginButton();
    }

    @Step("Perform login with invalid credentials")
    public LoginPage loginWithInvalidCredentials(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLoginButtonExpectingFailure();
    }

    @Step("Submit login form with blank credentials")
    public LoginPage submitBlankCredentials() {
        usernameField.clear();
        passwordField.clear();
        loginButton.click();
        log.info("Login attempted with blank credentials");
        return this;
    }

    @Step("Get error message text")
    public String getErrorMessage() {
        try {
            wait.until(ExpectedConditions.visibilityOf(errorMessageAlert));
            String message = errorMessageAlert.getText().trim();
            log.info("Error message displayed: '{}'", message);
            return message;
        } catch (Exception e) {
            log.error("Error message element not found: {}", e.getMessage());
            return "";
        }
    }

    @Step("Check if error message is displayed")
    public boolean isErrorMessageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(errorMessageAlert));
            return errorMessageAlert.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Get username field required validation message")
    public String getUsernameRequiredMessage() {
        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameRequiredMsg));
            String text = msg.getText().trim();
            log.info("Username required message: '{}'", text);
            return text;
        } catch (Exception e) {
            log.error("Username required message not found: {}", e.getMessage());
            return "";
        }
    }

    @Step("Get password field required validation message")
    public String getPasswordRequiredMessage() {
        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordRequiredMsg));
            String text = msg.getText().trim();
            log.info("Password required message: '{}'", text);
            return text;
        } catch (Exception e) {
            log.error("Password required message not found: {}", e.getMessage());
            return "";
        }
    }

    @Step("Verify user is still on login page")
    public boolean isOnLoginPage() {
        boolean onPage = driver.getCurrentUrl().contains("auth/login");
        log.info("User on login page: {}", onPage);
        return onPage;
    }

    @Step("Wait for login page to load")
    public LoginPage waitForPageLoad() {
        wait.until(ExpectedConditions.visibilityOf(loginForm));
        log.info("Login page loaded");
        return this;
    }
}
