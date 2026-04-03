package com.lambdatest.saucedemo.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.lambdatest.saucedemo.config.ConfigManager;
import com.lambdatest.saucedemo.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Thread-safe Extent Reports singleton.
 *
 * Usage:
 *   ExtentReportManager.init();            // once, before all tests
 *   ExtentTest test = ExtentReportManager.createTest("My Test");
 *   ExtentReportManager.getTest().pass("step passed");
 *   ExtentReportManager.flush();           // once, after all tests
 */
public final class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() {}

    public static synchronized void init() {
        if (extentReports != null) return;

        FrameworkConfig cfg = ConfigManager.get();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = Paths.get(cfg.reportPath(),
                cfg.reportName() + "_" + timestamp + ".html").toString();

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("SauceDemo Test Report");
        spark.config().setReportName("SauceDemo Automation Results");
        spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
        spark.config().setEncoding("utf-8");

        extentReports = new ExtentReports();
        extentReports.attachReporter(spark);
        extentReports.setSystemInfo("Application", cfg.appUrl());
        extentReports.setSystemInfo("Browser", cfg.browser());
        extentReports.setSystemInfo("OS", System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("Execution Env",
                System.getProperty("execution.env", "local"));

        log.info("ExtentReports initialised: {}", reportPath);
    }

    public static ExtentTest createTest(String testName) {
        ExtentTest test = extentReports.createTest(testName);
        testThreadLocal.set(test);
        return test;
    }

    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        testThreadLocal.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return testThreadLocal.get();
    }

    public static synchronized void flush() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("ExtentReports flushed");
        }
    }
}
