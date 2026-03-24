package com.orangehrm.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager - Manages Extent Reports lifecycle.
 * Thread-safe singleton that handles HTML report generation.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ExtentReportManager() {
        // Utility class
    }

    /**
     * Initializes the ExtentReports instance with HTML reporter.
     */
    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            initializeReports();
        }
        return extentReports;
    }

    private static void initializeReports() {
        try {
            String reportPath = ConfigReader.getExtentReportPath();
            Files.createDirectories(Paths.get(reportPath).getParent());

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("OrangeHRM Automation Report");
            sparkReporter.config().setReportName("Login & Dashboard Verification");
            sparkReporter.config().setEncoding("utf-8");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Application", "OrangeHRM Demo");
            extentReports.setSystemInfo("URL", ConfigReader.getAppUrl());
            extentReports.setSystemInfo("Browser", ConfigReader.getBrowser());
            extentReports.setSystemInfo("Environment", "QA");
            extentReports.setSystemInfo("Tester", "QA Automation Engineer");
            extentReports.setSystemInfo("Execution Date",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));

            log.info("ExtentReports initialized. Report will be generated at: {}", reportPath);
        } catch (IOException e) {
            log.error("Failed to initialize ExtentReports", e);
            throw new RuntimeException("ExtentReports initialization failed", e);
        }
    }

    /**
     * Creates a new test node in the Extent Report.
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getInstance().createTest(testName, description);
        extentTest.set(test);
        log.info("Created ExtentTest node for: {}", testName);
        return test;
    }

    /**
     * Returns the current thread's ExtentTest instance.
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /**
     * Flushes the report (writes to file). Call after all tests complete.
     */
    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("ExtentReports flushed successfully.");
        }
    }

    /**
     * Removes the current thread's test reference.
     */
    public static void removeTest() {
        extentTest.remove();
    }
}
