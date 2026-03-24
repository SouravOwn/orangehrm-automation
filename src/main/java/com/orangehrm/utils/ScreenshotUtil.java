package com.orangehrm.utils;

import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtil - Captures and attaches screenshots on test failures.
 * Supports both Allure and ExtentReports screenshot attachment.
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
        // Utility class
    }

    /**
     * Captures a screenshot and returns the file path.
     *
     * @param driver   the WebDriver instance
     * @param testName the name of the test (used for filename)
     * @return absolute path to the saved screenshot file, or null on failure
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            log.warn("WebDriver is null - cannot capture screenshot for: {}", testName);
            return null;
        }

        try {
            String screenshotsDir = ConfigReader.getScreenshotsDir();
            Files.createDirectories(Paths.get(screenshotsDir));

            String timestamp = LocalDateTime.now().format(FORMATTER);
            String fileName = testName.replaceAll("[^a-zA-Z0-9_]", "_") + "_" + timestamp + ".png";
            Path screenshotPath = Paths.get(screenshotsDir, fileName);

            byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(screenshotPath, screenshotBytes);

            log.info("Screenshot saved: {}", screenshotPath.toAbsolutePath());
            return screenshotPath.toAbsolutePath().toString();

        } catch (IOException e) {
            log.error("Failed to capture screenshot for test: {}", testName, e);
            return null;
        }
    }

    /**
     * Captures screenshot and attaches it to Allure report.
     *
     * @param driver   the WebDriver instance
     * @param testName the name of the test
     */
    public static void captureAndAttachToAllure(WebDriver driver, String testName) {
        if (driver == null) {
            log.warn("WebDriver is null - skipping Allure screenshot for: {}", testName);
            return;
        }

        try {
            byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot - " + testName,
                    "image/png",
                    new ByteArrayInputStream(screenshotBytes),
                    ".png");
            log.info("Screenshot attached to Allure report for: {}", testName);
        } catch (Exception e) {
            log.error("Failed to attach screenshot to Allure for test: {}", testName, e);
        }
    }

    /**
     * Captures screenshot as byte array (for ExtentReports base64 embedding).
     *
     * @param driver the WebDriver instance
     * @return base64-encoded screenshot string, or null on failure
     */
    public static String captureAsBase64(WebDriver driver) {
        if (driver == null) {
            log.warn("WebDriver is null - cannot capture base64 screenshot");
            return null;
        }

        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture base64 screenshot", e);
            return null;
        }
    }

    /**
     * Copies a screenshot file to the reports directory for inclusion in reports.
     *
     * @param sourcePath source screenshot file path
     * @param reportsDir target reports directory
     * @return path in reports directory
     */
    public static String copyToReports(String sourcePath, String reportsDir) {
        if (sourcePath == null) return null;

        try {
            Files.createDirectories(Paths.get(reportsDir));
            Path source = Paths.get(sourcePath);
            Path target = Paths.get(reportsDir, source.getFileName().toString());
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException e) {
            log.error("Failed to copy screenshot to reports: {}", sourcePath, e);
            return sourcePath;
        }
    }
}
