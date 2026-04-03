package com.lambdatest.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for https://www.saucedemo.com (Login Page).
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("user-name");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON   = By.id("login-button");
    private static final By ERROR_MESSAGE  = By.cssSelector("[data-test='error']");

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    public LoginPage open(String url) {
        log.info("Opening login page: {}", url);
        driver.get(url);
        // Wait for the login button to confirm page loaded
        wait.until(ExpectedConditions.elementToBeClickable(LOGIN_BUTTON));
        return this;
    }

    public InventoryPage loginAs(String username, String password) {
        log.info("Logging in as user: {}", username);
        typeInto(USERNAME_INPUT, username);
        typeInto(PASSWORD_INPUT, password);
        clickElement(LOGIN_BUTTON);
        return new InventoryPage();
    }

    public LoginPage loginExpectingFailure(String username, String password) {
        log.info("Attempting login (expecting failure) as user: {}", username);
        typeInto(USERNAME_INPUT, username);
        typeInto(PASSWORD_INPUT, password);
        clickElement(LOGIN_BUTTON);
        return this;
    }

    // -------------------------------------------------------------------------
    // State / Assertions
    // -------------------------------------------------------------------------

    public boolean isErrorDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).getText().trim();
    }

    public boolean isOnLoginPage() {
        String url = getCurrentUrl();
        return url.equals("https://www.saucedemo.com/")
            || url.endsWith("/index.html")
            || url.equals("https://www.saucedemo.com");
    }

    // -------------------------------------------------------------------------
    // Private helpers (avoid @FindBy proxy issues)
    // -------------------------------------------------------------------------

    private void typeInto(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        el.clear();
        el.sendKeys(value);
    }

    private void clickElement(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollIntoView(el);
        el.click();
    }
}
