package com.orangehrm.tests;

import com.aventstack.extentreports.Status;
import com.orangehrm.base.BaseTest;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.ExtentReportManager;
import io.qameta.allure.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * LoginTest - TestNG test class for OrangeHRM Login & Dashboard verification.
 *
 * RULES (per POM requirements):
 *  - No locators in this class
 *  - No Selenium WebDriver API calls (except via page objects)
 *  - All interactions go through LoginPage / DashboardPage
 */
@Epic("OrangeHRM UI Automation")
@Feature("Login & Dashboard Verification")
public class LoginTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(LoginTest.class);

    // ──────────────────────────────────────────────────────────────────────────
    // TC-01: Login Page Title and Logo Verification
    // ──────────────────────────────────────────────────────────────────────────

    @Test(priority = 1,
          description = "Verify login page title and logo are displayed correctly")
    @Story("Login Page Load Verification")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Launch the OrangeHRM URL and verify the login page title equals 'OrangeHRM' " +
                 "and the login form and logo are visible before interacting.")
    public void TC01_verifyLoginPageTitleAndLogo() {
        log.info("=== TC-01: Verify Login Page Title and Logo ===");

        ExtentReportManager.createTest(
                "TC-01: Login Page Title & Logo Verification",
                "Verify login page title equals 'OrangeHRM' and logo/form are visible");

        LoginPage loginPage = new LoginPage(getDriver()).waitForPageLoad();

        // Assert page title
        String actualTitle = loginPage.getPageTitle();
        ExtentReportManager.getTest().log(Status.INFO, "Page title: '" + actualTitle + "'");

        Assert.assertEquals(actualTitle, "OrangeHRM",
                "FAILED: Page title mismatch. Expected 'OrangeHRM' but got: '" + actualTitle + "'");
        ExtentReportManager.getTest().log(Status.PASS, "Page title verified: 'OrangeHRM'");

        // Assert logo displayed
        boolean logoDisplayed = loginPage.isLoginLogoDisplayed();
        ExtentReportManager.getTest().log(Status.INFO, "Login logo displayed: " + logoDisplayed);

        Assert.assertTrue(logoDisplayed,
                "FAILED: OrangeHRM login logo is not displayed on the login page.");
        ExtentReportManager.getTest().log(Status.PASS, "Login logo is visible");

        // Assert login form visible
        boolean formVisible = loginPage.isLoginFormVisible();
        ExtentReportManager.getTest().log(Status.INFO, "Login form visible: " + formVisible);

        Assert.assertTrue(formVisible,
                "FAILED: Login form is not visible before interacting with the page.");
        ExtentReportManager.getTest().log(Status.PASS, "Login form is visible");

        log.info("TC-01 PASSED: Login page title and logo verified successfully.");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // TC-02: Successful Login and Dashboard Redirect
    // ──────────────────────────────────────────────────────────────────────────

    @Test(priority = 2,
          description = "Log in as Admin and verify redirect to dashboard")
    @Story("Successful Authentication")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Log in as Admin using valid credentials and verify a successful redirect " +
                 "to the dashboard. Assert URL contains /dashboard and top navigation is visible.")
    public void TC02_verifySuccessfulLoginAndDashboardRedirect() {
        log.info("=== TC-02: Verify Successful Login and Dashboard Redirect ===");

        ExtentReportManager.createTest(
                "TC-02: Successful Login & Dashboard Redirect",
                "Login with valid credentials and assert dashboard URL and navigation bar");

        LoginPage loginPage = new LoginPage(getDriver()).waitForPageLoad();

        // Perform login
        DashboardPage dashboardPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );

        dashboardPage.waitForDashboardLoad();
        ExtentReportManager.getTest().log(Status.INFO, "Login performed with valid credentials");

        // Assert URL contains /dashboard
        String currentUrl = dashboardPage.getCurrentUrl();
        ExtentReportManager.getTest().log(Status.INFO, "Current URL: " + currentUrl);

        Assert.assertTrue(dashboardPage.isDashboardUrl(),
                "FAILED: URL does not contain '/dashboard' after login. Actual URL: " + currentUrl);
        ExtentReportManager.getTest().log(Status.PASS, "URL contains '/dashboard': " + currentUrl);

        // Assert top navigation bar is visible
        boolean navVisible = dashboardPage.isTopNavigationBarVisible();
        ExtentReportManager.getTest().log(Status.INFO, "Top navigation bar visible: " + navVisible);

        Assert.assertTrue(navVisible,
                "FAILED: Top navigation bar is not visible on the dashboard after successful login.");
        ExtentReportManager.getTest().log(Status.PASS, "Top navigation bar is visible on dashboard");

        log.info("TC-02 PASSED: Successful login and dashboard redirect verified.");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // TC-03: Dashboard Widgets Verification (all 5 widgets)
    // ──────────────────────────────────────────────────────────────────────────

    @Test(priority = 3,
          description = "Verify all 5 dashboard widgets are present and visible")
    @Story("Dashboard Widget Verification")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Login and verify all 5 dashboard widgets are present and visible: " +
                 "Time at Work, My Actions, Quick Launch, Buzz Latest Posts, Employees on Leave Today.")
    public void TC03_verifyAllDashboardWidgets() {
        log.info("=== TC-03: Verify All Dashboard Widgets ===");

        ExtentReportManager.createTest(
                "TC-03: Dashboard Widget Verification",
                "Assert all 5 widgets are present with correct heading text");

        LoginPage loginPage = new LoginPage(getDriver()).waitForPageLoad();
        DashboardPage dashboardPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );
        dashboardPage.waitForDashboardLoad();

        // Collect widget visibility status
        Map<String, Boolean> widgetStatus = dashboardPage.getAllWidgetVisibilityStatus();

        // Assert each widget individually with meaningful failure messages
        assertWidget(widgetStatus, "Time at Work");
        assertWidget(widgetStatus, "My Actions");
        assertWidget(widgetStatus, "Quick Launch");
        assertWidget(widgetStatus, "Buzz Latest Posts");
        assertWidget(widgetStatus, "Employees on Leave Today");

        ExtentReportManager.getTest().log(Status.PASS,
                "All 5 dashboard widgets verified: " + widgetStatus);

        log.info("TC-03 PASSED: All dashboard widgets verified. Status: {}", widgetStatus);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // TC-04: Invalid Credentials - Error Message Verification
    // ──────────────────────────────────────────────────────────────────────────

    @Test(priority = 4,
          description = "Verify error message on login with invalid credentials")
    @Story("Negative Login Scenarios")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Attempt login with invalid credentials and verify the error message reads " +
                 "'Invalid credentials' and the user stays on the login page.")
    public void TC04_verifyInvalidCredentialsErrorMessage() {
        log.info("=== TC-04: Verify Invalid Credentials Error Message ===");

        ExtentReportManager.createTest(
                "TC-04: Invalid Credentials Error Message",
                "Assert 'Invalid credentials' error appears and user stays on login page");

        LoginPage loginPage = new LoginPage(getDriver()).waitForPageLoad();

        // Attempt login with invalid credentials
        loginPage.loginWithInvalidCredentials(
                ConfigReader.getInvalidUsername(),
                ConfigReader.getInvalidPassword()
        );
        ExtentReportManager.getTest().log(Status.INFO,
                "Login attempted with invalid credentials: " +
                ConfigReader.getInvalidUsername());

        // Assert error message is displayed
        boolean errorDisplayed = loginPage.isErrorMessageDisplayed();
        ExtentReportManager.getTest().log(Status.INFO, "Error message displayed: " + errorDisplayed);

        Assert.assertTrue(errorDisplayed,
                "FAILED: No error message displayed after login with invalid credentials.");

        // Assert error message text
        String actualError = loginPage.getErrorMessage();
        ExtentReportManager.getTest().log(Status.INFO, "Actual error message: '" + actualError + "'");

        Assert.assertEquals(actualError, "Invalid credentials",
                "FAILED: Error message mismatch. Expected 'Invalid credentials' but got: '" + actualError + "'");
        ExtentReportManager.getTest().log(Status.PASS, "Error message verified: 'Invalid credentials'");

        // Assert user stays on login page
        boolean onLoginPage = loginPage.isOnLoginPage();
        Assert.assertTrue(onLoginPage,
                "FAILED: User was redirected away from login page after invalid credentials.");
        ExtentReportManager.getTest().log(Status.PASS, "User remains on the login page");

        log.info("TC-04 PASSED: Invalid credentials error message verified.");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // TC-05: Blank Credentials - Field Validation Messages
    // ──────────────────────────────────────────────────────────────────────────

    @Test(priority = 5,
          description = "Verify field-level validation messages for blank credentials")
    @Story("Negative Login Scenarios")
    @Severity(SeverityLevel.NORMAL)
    @Description("Attempt login with blank username and password. Assert 'Required' validation " +
                 "messages appear below both fields without server submission.")
    public void TC05_verifyBlankCredentialsValidationMessages() {
        log.info("=== TC-05: Verify Blank Credentials Field Validation ===");

        ExtentReportManager.createTest(
                "TC-05: Blank Credentials Field Validation",
                "Assert 'Required' messages appear below both fields without server call");

        LoginPage loginPage = new LoginPage(getDriver()).waitForPageLoad();

        // Submit blank credentials
        loginPage.submitBlankCredentials();
        ExtentReportManager.getTest().log(Status.INFO,
                "Login attempted with blank username and password");

        // Assert username required message
        String usernameMsg = loginPage.getUsernameRequiredMessage();
        ExtentReportManager.getTest().log(Status.INFO,
                "Username validation message: '" + usernameMsg + "'");

        Assert.assertEquals(usernameMsg, "Required",
                "FAILED: Username field validation message mismatch. " +
                "Expected 'Required' but got: '" + usernameMsg + "'");
        ExtentReportManager.getTest().log(Status.PASS,
                "'Required' message shown below username field");

        // Assert password required message
        String passwordMsg = loginPage.getPasswordRequiredMessage();
        ExtentReportManager.getTest().log(Status.INFO,
                "Password validation message: '" + passwordMsg + "'");

        Assert.assertEquals(passwordMsg, "Required",
                "FAILED: Password field validation message mismatch. " +
                "Expected 'Required' but got: '" + passwordMsg + "'");
        ExtentReportManager.getTest().log(Status.PASS,
                "'Required' message shown below password field");

        // Assert user stays on login page (no server redirect)
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "FAILED: User was redirected from login page during blank field validation.");
        ExtentReportManager.getTest().log(Status.PASS,
                "User remains on login page - no server submission occurred");

        log.info("TC-05 PASSED: Blank credentials field validation messages verified.");
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private void assertWidget(Map<String, Boolean> widgetStatus, String widgetName) {
        boolean visible = widgetStatus.getOrDefault(widgetName, false);
        ExtentReportManager.getTest().log(
                visible ? Status.PASS : Status.FAIL,
                "Widget '" + widgetName + "' visible: " + visible);
        Assert.assertTrue(visible,
                "FAILED: Dashboard widget '" + widgetName + "' is not present or not visible.");
    }
}
