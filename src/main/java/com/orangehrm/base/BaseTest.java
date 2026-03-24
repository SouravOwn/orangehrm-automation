package com.orangehrm.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.ExtentReportManager;
import com.orangehrm.utils.PdfReportGenerator;
import com.orangehrm.utils.ScreenshotUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.time.Duration;

/**
 * BaseTest - Foundation for all test classes.
 * Handles WebDriver setup, teardown, screenshot capture on failure,
 * and Extent/Allure report integration.
 */
public class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    // Thread-local for parallel execution support
    protected static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    protected WebDriverWait wait;

    // ─── Driver Access ────────────────────────────────────────────────────────

    protected WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    // ─── Suite-level Hooks ────────────────────────────────────────────────────

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        log.info("======================================================");
        log.info("  OrangeHRM UI Automation Suite Starting");
        log.info("  Target URL: {}", ConfigReader.getAppUrl());
        log.info("  Browser: {}", ConfigReader.getBrowser());
        log.info("======================================================");
        // Initialize ExtentReports (creates reporter file)
        ExtentReportManager.getInstance();
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        log.info("======================================================");
        log.info("  All tests completed. Generating reports...");
        log.info("======================================================");

        // Flush HTML report
        ExtentReportManager.flushReports();
        log.info("Extent HTML report saved: {}", ConfigReader.getExtentReportPath());

        // Convert HTML to PDF
        PdfReportGenerator.generateReport();
        log.info("PDF report saved: {}", ConfigReader.getPdfReportPath());
    }

    // ─── Test-level Hooks ─────────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional("chrome") String browser) {
        WebDriver driver = initializeDriver(browser);
        driverThreadLocal.set(driver);

        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        driver.manage().deleteAllCookies();

        wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));

        log.info("WebDriver initialized. Browser: {}", browser);
        log.info("Navigating to: {}", ConfigReader.getAppUrl());
        driver.get(ConfigReader.getAppUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver driver = getDriver();
        String testName = result.getName();

        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("TEST FAILED: {}", testName);
            handleTestFailure(driver, testName, result);
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            log.info("TEST PASSED: {}", testName);
            ExtentTest extentTest = ExtentReportManager.getTest();
            if (extentTest != null) {
                extentTest.log(Status.PASS, "Test passed successfully.");
            }
        } else if (result.getStatus() == ITestResult.SKIP) {
            log.warn("TEST SKIPPED: {}", testName);
            ExtentTest extentTest = ExtentReportManager.getTest();
            if (extentTest != null) {
                extentTest.log(Status.SKIP, "Test was skipped.");
            }
        }

        quitDriver();
        ExtentReportManager.removeTest();
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private WebDriver initializeDriver(String browser) {
        boolean headless = ConfigReader.isHeadless();
        WebDriver driver;

        switch (browser.toLowerCase()) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("--headless");
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                }
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-popup-blocking");
                chromeOptions.addArguments("--start-maximized");
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        return driver;
    }

    private void handleTestFailure(WebDriver driver, String testName, ITestResult result) {
        // Capture screenshot
        String screenshotPath = ScreenshotUtil.captureScreenshot(driver, testName);

        // Attach to Allure
        ScreenshotUtil.captureAndAttachToAllure(driver, testName);

        // Attach failure details to Allure
        Allure.addAttachment("Failure Details - " + testName,
                "text/plain",
                result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown failure",
                ".txt");

        // Attach to ExtentReports
        ExtentTest extentTest = ExtentReportManager.getTest();
        if (extentTest != null) {
            extentTest.log(Status.FAIL, "Test FAILED: " + result.getThrowable());
            if (screenshotPath != null) {
                try {
                    extentTest.addScreenCaptureFromPath(screenshotPath,
                            "Failure Screenshot - " + testName);
                } catch (Exception e) {
                    // Try base64 fallback
                    String base64 = ScreenshotUtil.captureAsBase64(driver);
                    if (base64 != null) {
                        extentTest.addScreenCaptureFromBase64String(base64,
                                "Failure Screenshot - " + testName);
                    }
                }
            }
        }

        log.error("Failure screenshot captured for: {}", testName);
    }

    private void quitDriver() {
        WebDriver driver = getDriver();
        if (driver != null) {
            try {
                driver.quit();
                log.info("WebDriver quit successfully.");
            } catch (Exception e) {
                log.error("Error quitting WebDriver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
