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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DashboardPage - Page Object Model for OrangeHRM Dashboard Page.
 * Contains all widget locators and dashboard verification methods.
 * No Selenium code or locators should exist in test classes.
 */
public class DashboardPage {

    private static final Logger log = LogManager.getLogger(DashboardPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Expected dashboard widget headings (as per assignment spec)
    public static final List<String> EXPECTED_WIDGETS = Arrays.asList(
            "Time at Work",
            "My Actions",
            "Quick Launch",
            "Buzz Latest Posts",
            "Employees on Leave Today"
    );

    // ─── Locators ─────────────────────────────────────────────────────────────

    @FindBy(css = ".oxd-topbar-header")
    private WebElement topNavigationBar;

    @FindBy(css = ".oxd-brand-logo")
    private WebElement brandLogo;

    // Dashboard widget container
    private final By dashboardWidgetsContainer =
            By.cssSelector(".oxd-grid-item");

    // Widget heading locator (each widget title)
    private final By widgetHeadings =
            By.cssSelector(".oxd-text--card-title, .orangehrm-dashboard-widget-header h6, " +
                           ".oxd-grid-item .oxd-text--h6, " +
                           ".orangehrm-dashboard-widget-name-header");

    // Individual widget locators by heading text (XPath)
    private final By timeAtWorkWidget =
            By.xpath("//*[contains(text(),'Time at Work')]");
    private final By myActionsWidget =
            By.xpath("//*[contains(text(),'My Actions')]");
    private final By quickLaunchWidget =
            By.xpath("//*[contains(text(),'Quick Launch')]");
    private final By buzzLatestPostsWidget =
            By.xpath("//*[contains(text(),'Buzz Latest Posts')]");
    private final By employeesOnLeaveWidget =
            By.xpath("//*[contains(text(),'Employees on Leave')]");

    @FindBy(css = ".oxd-userdropdown-name")
    private WebElement userDropdownName;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ─── Actions & Verifications ──────────────────────────────────────────────

    @Step("Verify URL contains '/dashboard'")
    public boolean isDashboardUrl() {
        try {
            wait.until(ExpectedConditions.urlContains("dashboard"));
            boolean result = driver.getCurrentUrl().contains("dashboard");
            log.info("Dashboard URL check: {} | URL: {}", result, driver.getCurrentUrl());
            return result;
        } catch (Exception e) {
            log.error("Dashboard URL check failed: {}", e.getMessage());
            return false;
        }
    }

    @Step("Get current page URL")
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    @Step("Verify top navigation bar is visible")
    public boolean isTopNavigationBarVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(topNavigationBar));
            boolean visible = topNavigationBar.isDisplayed();
            log.info("Top navigation bar visible: {}", visible);
            return visible;
        } catch (Exception e) {
            log.error("Top navigation bar not visible: {}", e.getMessage());
            return false;
        }
    }

    @Step("Wait for dashboard page to fully load")
    public DashboardPage waitForDashboardLoad() {
        try {
            wait.until(ExpectedConditions.urlContains("dashboard"));
            wait.until(ExpectedConditions.visibilityOf(topNavigationBar));
            // Allow widgets time to render
            Thread.sleep(2000);
            log.info("Dashboard page loaded");
        } catch (Exception e) {
            log.warn("Dashboard load wait encountered: {}", e.getMessage());
        }
        return this;
    }

    @Step("Check if 'Time at Work' widget is visible")
    public boolean isTimeAtWorkWidgetVisible() {
        return isWidgetVisible(timeAtWorkWidget, "Time at Work");
    }

    @Step("Check if 'My Actions' widget is visible")
    public boolean isMyActionsWidgetVisible() {
        return isWidgetVisible(myActionsWidget, "My Actions");
    }

    @Step("Check if 'Quick Launch' widget is visible")
    public boolean isQuickLaunchWidgetVisible() {
        return isWidgetVisible(quickLaunchWidget, "Quick Launch");
    }

    @Step("Check if 'Buzz Latest Posts' widget is visible")
    public boolean isBuzzLatestPostsWidgetVisible() {
        return isWidgetVisible(buzzLatestPostsWidget, "Buzz Latest Posts");
    }

    @Step("Check if 'Employees on Leave' widget is visible")
    public boolean isEmployeesOnLeaveWidgetVisible() {
        return isWidgetVisible(employeesOnLeaveWidget, "Employees on Leave");
    }

    /**
     * Returns a map of widget name to its visibility status.
     * Used for comprehensive widget verification in tests.
     */
    @Step("Verify all 5 dashboard widgets are present and visible")
    public Map<String, Boolean> getAllWidgetVisibilityStatus() {
        Map<String, Boolean> widgetStatus = new HashMap<>();
        widgetStatus.put("Time at Work", isTimeAtWorkWidgetVisible());
        widgetStatus.put("My Actions", isMyActionsWidgetVisible());
        widgetStatus.put("Quick Launch", isQuickLaunchWidgetVisible());
        widgetStatus.put("Buzz Latest Posts", isBuzzLatestPostsWidgetVisible());
        widgetStatus.put("Employees on Leave Today", isEmployeesOnLeaveWidgetVisible());

        log.info("Widget visibility status: {}", widgetStatus);
        return widgetStatus;
    }

    @Step("Get widget heading text for: {widgetName}")
    public String getWidgetHeadingText(String widgetName) {
        try {
            By widgetBy = By.xpath("//*[contains(text(),'" + widgetName + "')]");
            WebElement widget = wait.until(ExpectedConditions.visibilityOfElementLocated(widgetBy));
            String text = widget.getText().trim();
            log.info("Widget '{}' text: '{}'", widgetName, text);
            return text;
        } catch (Exception e) {
            log.error("Could not find widget heading for '{}': {}", widgetName, e.getMessage());
            return "";
        }
    }

    @Step("Get logged in username from header")
    public String getLoggedInUserName() {
        try {
            wait.until(ExpectedConditions.visibilityOf(userDropdownName));
            String name = userDropdownName.getText().trim();
            log.info("Logged in user: '{}'", name);
            return name;
        } catch (Exception e) {
            log.warn("Could not retrieve logged in username: {}", e.getMessage());
            return "";
        }
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private boolean isWidgetVisible(By locator, String widgetName) {
        try {
            WebElement widget = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            boolean visible = widget.isDisplayed();
            log.info("Widget '{}' visible: {}", widgetName, visible);
            return visible;
        } catch (Exception e) {
            log.error("Widget '{}' not found or not visible: {}", widgetName, e.getMessage());
            return false;
        }
    }
}
