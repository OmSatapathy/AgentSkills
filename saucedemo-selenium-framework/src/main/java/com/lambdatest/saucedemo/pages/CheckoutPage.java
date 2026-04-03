package com.lambdatest.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for /checkout-step-one.html and /checkout-step-two.html.
 *
 * Step One  – fill in customer information.
 * Step Two  – review order summary and finish.
 */
public class CheckoutPage extends BasePage {

    // ── Step 1 Locators ─────────────────────────────────────────────────────
    private static final By FIRST_NAME    = By.id("first-name");
    private static final By LAST_NAME     = By.id("last-name");
    private static final By ZIP_CODE      = By.id("postal-code");
    private static final By CONTINUE_BTN  = By.id("continue");
    private static final By ERROR_MSG     = By.cssSelector("[data-test='error']");

    // ── Step 2 Locators ─────────────────────────────────────────────────────
    private static final By SUBTOTAL      = By.cssSelector(".summary_subtotal_label");
    private static final By TAX           = By.cssSelector(".summary_tax_label");
    private static final By TOTAL         = By.cssSelector(".summary_total_label");
    private static final By FINISH_BTN    = By.id("finish");
    private static final By CANCEL_BTN    = By.id("cancel");

    // ── Step 1 Actions ───────────────────────────────────────────────────────

    public CheckoutPage fillCustomerInfo(String firstName, String lastName, String zipCode) {
        log.info("Filling checkout info: {} {}, ZIP: {}", firstName, lastName, zipCode);
        clearAndType(FIRST_NAME, firstName);
        clearAndType(LAST_NAME, lastName);
        clearAndType(ZIP_CODE, zipCode);
        return this;
    }

    public CheckoutPage clickContinue() {
        log.info("Clicking Continue on checkout step 1");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CONTINUE_BTN));
        scrollIntoView(btn);
        btn.click();
        return this;
    }

    // ── Step 2 Actions ───────────────────────────────────────────────────────

    public OrderConfirmationPage clickFinish() {
        log.info("Clicking Finish — placing order");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(FINISH_BTN));
        scrollIntoView(btn);
        btn.click();
        return new OrderConfirmationPage();
    }

    public CartPage clickCancel() {
        log.info("Cancelling checkout");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CANCEL_BTN));
        scrollIntoView(btn);
        btn.click();
        return new CartPage();
    }

    // ── State / Assertions ────────────────────────────────────────────────────

    public boolean isOnCheckoutStepOne() {
        return waitForUrlContains("checkout-step-one.html");
    }

    public boolean isOnCheckoutStepTwo() {
        return waitForUrlContains("checkout-step-two.html");
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(wait.until(ExpectedConditions.presenceOfElementLocated(ERROR_MSG)));
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_MSG)).getText().trim();
    }

    public String getSubtotal() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SUBTOTAL)).getText().trim();
    }

    public String getTax() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TAX)).getText().trim();
    }

    public String getTotal() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TOTAL)).getText().trim();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void clearAndType(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        el.clear();
        el.sendKeys(value);
    }
}
