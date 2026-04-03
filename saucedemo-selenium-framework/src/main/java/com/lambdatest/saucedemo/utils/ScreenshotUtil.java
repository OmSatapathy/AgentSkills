package com.lambdatest.saucedemo.utils;

import com.lambdatest.saucedemo.config.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures screenshots and returns their absolute path.
 */
public final class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = "reports/screenshots/";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {}

    /**
     * Takes a screenshot and saves it under reports/screenshots/.
     *
     * @param testName  used to name the file
     * @return absolute path to the saved PNG, or null on error
     */
    public static String capture(String testName) {
        try {
            WebDriver driver = DriverManager.getDriver();
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            String timestamp = LocalDateTime.now().format(FORMATTER);
            String filename = testName.replaceAll("[^a-zA-Z0-9_-]", "_")
                    + "_" + timestamp + ".png";

            Path dir = Paths.get(SCREENSHOT_DIR);
            Files.createDirectories(dir);

            Path filePath = dir.resolve(filename);
            Files.write(filePath, bytes);

            log.info("Screenshot saved: {}", filePath.toAbsolutePath());
            return filePath.toAbsolutePath().toString();

        } catch (IOException e) {
            log.error("Failed to save screenshot: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.warn("Screenshot not available: {}", e.getMessage());
            return null;
        }
    }
}
