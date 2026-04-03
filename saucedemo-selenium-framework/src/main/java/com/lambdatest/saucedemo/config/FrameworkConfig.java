package com.lambdatest.saucedemo.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.LoadPolicy;
import org.aeonbits.owner.Config.Sources;

/**
 * Type-safe configuration interface backed by config.properties.
 * All properties are loaded once and cached for the test run.
 */
@LoadPolicy(Config.LoadType.MERGE)
@Sources({
    "system:properties",
    "classpath:config.properties"
})
public interface FrameworkConfig extends Config {

    // Application
    @Key("app.url")
    @DefaultValue("https://www.saucedemo.com")
    String appUrl();

    @Key("app.title")
    @DefaultValue("Swag Labs")
    String appTitle();

    // Credentials
    @Key("valid.username")
    @DefaultValue("standard_user")
    String validUsername();

    @Key("valid.password")
    @DefaultValue("secret_sauce")
    String validPassword();

    @Key("invalid.username")
    @DefaultValue("invalid_user")
    String invalidUsername();

    @Key("invalid.password")
    @DefaultValue("wrong_password")
    String invalidPassword();

    @Key("locked.username")
    @DefaultValue("locked_out_user")
    String lockedUsername();

    @Key("locked.password")
    @DefaultValue("secret_sauce")
    String lockedPassword();

    // Test Data
    @Key("checkout.firstname")
    @DefaultValue("John")
    String checkoutFirstName();

    @Key("checkout.lastname")
    @DefaultValue("Doe")
    String checkoutLastName();

    @Key("checkout.zipcode")
    @DefaultValue("10001")
    String checkoutZipCode();

    // Browser
    @Key("browser")
    @DefaultValue("chrome")
    String browser();

    @Key("headless")
    @DefaultValue("false")
    boolean headless();

    // Waits
    @Key("implicit.wait")
    @DefaultValue("10")
    int implicitWait();

    @Key("explicit.wait")
    @DefaultValue("15")
    int explicitWait();

    @Key("page.load.timeout")
    @DefaultValue("30")
    int pageLoadTimeout();

    // Reports
    @Key("report.path")
    @DefaultValue("reports/")
    String reportPath();

    @Key("report.name")
    @DefaultValue("SauceDemo_TestReport")
    String reportName();

    @Key("screenshot.on.failure")
    @DefaultValue("true")
    boolean screenshotOnFailure();

    // LambdaTest
    @Key("lt.hub.url")
    @DefaultValue("https://%s:%s@hub.lambdatest.com/wd/hub")
    String ltHubUrl();

    @Key("lt.build.name")
    @DefaultValue("SauceDemo-Build")
    String ltBuildName();

    @Key("lt.project.name")
    @DefaultValue("SauceDemo-Selenium-Framework")
    String ltProjectName();

    @Key("lt.browser")
    @DefaultValue("chrome")
    String ltBrowser();

    @Key("lt.browser.version")
    @DefaultValue("latest")
    String ltBrowserVersion();

    @Key("lt.os")
    @DefaultValue("Windows")
    String ltOs();

    @Key("lt.os.version")
    @DefaultValue("11")
    String ltOsVersion();

    @Key("lt.resolution")
    @DefaultValue("1920x1080")
    String ltResolution();
}
