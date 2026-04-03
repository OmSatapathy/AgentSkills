package com.lambdatest.saucedemo.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

/**
 * Thread-safe WebDriver factory.
 * Supports local execution and LambdaTest remote grid.
 */
public final class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {}

    /**
     * Initialises a WebDriver for the given test name.
     * Reads execution.env system property: "local" | "lambdatest"
     */
    public static void initDriver(String testName) {
        String env = System.getProperty("execution.env",
                System.getenv().getOrDefault("EXECUTION_ENV", "local"));

        log.info("Initialising driver | env={} | test={}", env, testName);

        WebDriver driver = env.equalsIgnoreCase("lambdatest")
                ? createLambdaTestDriver(testName)
                : createLocalDriver();

        applyTimeouts(driver);
        driverThreadLocal.set(driver);
        log.info("Driver ready: {}", driver.getClass().getSimpleName());
    }

    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialised. Call initDriver() first.");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Quitting driver");
            driver.quit();
            driverThreadLocal.remove();
        }
    }

    // -------------------------------------------------------------------------
    // Local Drivers
    // -------------------------------------------------------------------------

    private static WebDriver createLocalDriver() {
        FrameworkConfig cfg = ConfigManager.get();
        boolean headless = Boolean.parseBoolean(
                System.getProperty("headless", String.valueOf(cfg.headless())));
        String browser = System.getProperty("browser", cfg.browser()).toLowerCase();

        log.info("Creating local driver | browser={} | headless={}", browser, headless);

        if ("firefox".equals(browser)) {
            WebDriverManager.firefoxdriver().setup();
            FirefoxOptions opts = new FirefoxOptions();
            if (headless) opts.addArguments("--headless");
            return new FirefoxDriver(opts);
        } else if ("edge".equals(browser)) {
            WebDriverManager.edgedriver().setup();
            EdgeOptions opts = new EdgeOptions();
            if (headless) opts.addArguments("--headless");
            return new EdgeDriver(opts);
        } else {
            // default: chrome
            WebDriverManager.chromedriver().setup();
            ChromeOptions opts = buildChromeOptions(headless);
            return new ChromeDriver(opts);
        }
    }

    private static ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions opts = new ChromeOptions();
        if (headless) {
            opts.addArguments("--headless=new");
            opts.addArguments("--no-sandbox");
            opts.addArguments("--disable-dev-shm-usage");
        }
        opts.addArguments("--window-size=1920,1080");
        opts.addArguments("--disable-infobars");
        opts.addArguments("--disable-extensions");
        opts.addArguments("--remote-allow-origins=*");
        return opts;
    }

    // -------------------------------------------------------------------------
    // LambdaTest Remote Driver
    // -------------------------------------------------------------------------

    private static WebDriver createLambdaTestDriver(String testName) {
        FrameworkConfig cfg = ConfigManager.get();

        String username = System.getenv("LT_USERNAME");
        String accessKey = System.getenv("LT_ACCESS_KEY");

        if (username == null || accessKey == null) {
            throw new IllegalStateException(
                "LT_USERNAME and LT_ACCESS_KEY environment variables must be set for LambdaTest execution.");
        }

        String hubUrl = String.format(cfg.ltHubUrl(), username, accessKey);

        ChromeOptions browserOptions = new ChromeOptions();
        browserOptions.setPlatformName(cfg.ltOs() + " " + cfg.ltOsVersion());
        browserOptions.setBrowserVersion(cfg.ltBrowserVersion());

        HashMap<String, Object> ltOptions = new HashMap<>();
        ltOptions.put("username", username);
        ltOptions.put("accessKey", accessKey);
        ltOptions.put("build", cfg.ltBuildName());
        ltOptions.put("project", cfg.ltProjectName());
        ltOptions.put("name", testName);
        ltOptions.put("selenium_version", "4.0.0");
        ltOptions.put("w3c", true);
        ltOptions.put("networkLogs", true);
        ltOptions.put("console", "info");
        ltOptions.put("video", true);
        ltOptions.put("visual", true);
        ltOptions.put("resolution", cfg.ltResolution());
        ltOptions.put("smartWait", 10);

        browserOptions.setCapability("LT:Options", ltOptions);

        log.info("Connecting to LambdaTest grid | build={} | test={}", cfg.ltBuildName(), testName);

        try {
            return new RemoteWebDriver(new URL(hubUrl), browserOptions);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid LambdaTest hub URL: " + hubUrl, e);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static void applyTimeouts(WebDriver driver) {
        FrameworkConfig cfg = ConfigManager.get();
        // Intentionally no implicit wait — mixing implicit + explicit waits causes
        // unpredictable behaviour. All waits are explicit via WebDriverWait.
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(cfg.pageLoadTimeout()));
        driver.manage().window().maximize();
    }
}
