package com.lambdatest.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for /checkout-complete.html — order confirmation.
 */
public class OrderConfirmationPage extends BasePage {

    private static final By HEADER         = By.cssSelector(".complete-header");
    private static final By TEXT           = By.cssSelector(".complete-text");
    private static final By IMAGE          = By.cssSelector("[data-test='pony-express']");
    private static final By BACK_BUTTON    = By.id("back-to-products");

    public static final String EXPECTED_HEADER = "Thank you for your order!";
    public static final String EXPECTED_TEXT   =
            "Your order has been dispatched, and will arrive just as fast as the pony can get there!";

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    public InventoryPage backToProducts() {
        log.info("Clicking Back to Products");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BACK_BUTTON));
        scrollIntoView(btn);
        btn.click();
        return new InventoryPage();
    }

    // -------------------------------------------------------------------------
    // State / Assertions
    // -------------------------------------------------------------------------

    public boolean isOrderConfirmed() {
        return waitForUrlContains("checkout-complete.html");
    }

    public String getConfirmationHeader() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HEADER)).getText().trim();
    }

    public String getConfirmationText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TEXT)).getText().trim();
    }

    public boolean isConfirmationImageDisplayed() {
        try {
            WebElement img = wait.until(ExpectedConditions.visibilityOfElementLocated(IMAGE));
            return img.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
