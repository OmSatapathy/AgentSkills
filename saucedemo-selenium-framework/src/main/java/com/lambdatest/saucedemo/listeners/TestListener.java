package com.lambdatest.saucedemo.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.lambdatest.saucedemo.config.ConfigManager;
import com.lambdatest.saucedemo.config.DriverManager;
import com.lambdatest.saucedemo.utils.ExtentReportManager;
import com.lambdatest.saucedemo.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener that:
 *  - Initialises / flushes ExtentReports at suite level
 *  - Logs each test start / pass / fail / skip to ExtentReports
 *  - Captures screenshots on failure
 *  - Updates LambdaTest test status via JS executor (remote only)
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    // -------------------------------------------------------------------------
    // Suite lifecycle
    // -------------------------------------------------------------------------

    @Override
    public void onStart(ISuite suite) {
        log.info("=== Test Suite Starting: {} ===", suite.getName());
        ExtentReportManager.init();
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("=== Test Suite Finished: {} ===", suite.getName());
        ExtentReportManager.flush();
    }

    // -------------------------------------------------------------------------
    // Test lifecycle
    // -------------------------------------------------------------------------

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        log.info(">>> Starting test: {}", testName);
        ExtentReportManager.createTest(testName,
                description != null ? description : testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.info("<<< PASSED: {}", testName);

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.pass("Test passed");

        updateLambdaTestStatus("passed", "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String errorMsg = result.getThrowable() != null
                ? result.getThrowable().getMessage() : "Unknown error";

        log.error("<<< FAILED: {} — {}", testName, errorMsg);

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.fail(result.getThrowable());

            if (ConfigManager.get().screenshotOnFailure()) {
                String screenshotPath = ScreenshotUtil.capture(testName);
                if (screenshotPath != null) {
                    try {
                        test.fail("Screenshot on failure:",
                                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                    } catch (Exception e) {
                        log.warn("Could not attach screenshot to report: {}", e.getMessage());
                    }
                }
            }
        }

        updateLambdaTestStatus("failed", errorMsg);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.warn("<<< SKIPPED: {}", testName);

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.skip(result.getThrowable());
    }

    // -------------------------------------------------------------------------
    // LambdaTest status update
    // -------------------------------------------------------------------------

    private void updateLambdaTestStatus(String status, String reason) {
        String env = System.getProperty("execution.env", "local");
        if (!"lambdatest".equalsIgnoreCase(env)) return;

        try {
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript(String.format(
                    "lambda-status=%s;lambda-reason=%s", status, reason));
        } catch (Exception e) {
            log.warn("Could not update LambdaTest status: {}", e.getMessage());
        }
    }
}
