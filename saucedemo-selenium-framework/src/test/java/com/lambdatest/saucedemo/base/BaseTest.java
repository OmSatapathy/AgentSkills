package com.lambdatest.saucedemo.base;

import com.aventstack.extentreports.ExtentTest;
import com.lambdatest.saucedemo.config.ConfigManager;
import com.lambdatest.saucedemo.config.DriverManager;
import com.lambdatest.saucedemo.config.FrameworkConfig;
import com.lambdatest.saucedemo.utils.ExtentReportManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Base class for all test classes.
 *
 * Responsibilities:
 *  - Start / stop WebDriver per test method (thread-safe via DriverManager)
 *  - Expose config shortcut via cfg()
 *  - Log to ExtentReports from tests via step()
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected FrameworkConfig cfg = ConfigManager.get();

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        String testName = method.getName();
        log.info("====== Setup: {} ======", testName);
        DriverManager.initDriver(testName);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info("====== Teardown: {} — {} ======",
                result.getMethod().getMethodName(),
                result.isSuccess() ? "PASSED" : "FAILED");
        DriverManager.quitDriver();
    }

    /**
     * Log a step to both Log4j and ExtentReports.
     */
    protected void step(String message) {
        log.info("  STEP: {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.info(message);
    }
}
