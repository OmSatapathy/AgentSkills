package com.lambdatest.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for /cart.html — the shopping cart page.
 */
public class CartPage extends BasePage {

    private static final By PAGE_TITLE         = By.cssSelector(".title");
    private static final By CART_ITEMS         = By.cssSelector(".cart_item");
    private static final By ITEM_NAME          = By.cssSelector(".inventory_item_name");
    private static final By ITEM_PRICE         = By.cssSelector(".inventory_item_price");
    private static final By CHECKOUT_BUTTON    = By.id("checkout");
    private static final By CONTINUE_SHOPPING  = By.id("continue-shopping");

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CHECKOUT_BUTTON));
        scrollIntoView(btn);
        btn.click();
        return new CheckoutPage();
    }

    public InventoryPage continueShopping() {
        log.info("Continuing shopping");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CONTINUE_SHOPPING));
        scrollIntoView(btn);
        btn.click();
        return new InventoryPage();
    }

    // -------------------------------------------------------------------------
    // State / Assertions
    // -------------------------------------------------------------------------

    public boolean isOnCartPage() {
        return waitForUrlContains("cart.html");
    }

    public int getCartItemCount() {
        try {
            List<WebElement> items = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(CART_ITEMS));
            return items.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean containsItem(String itemName) {
        try {
            List<WebElement> items = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(CART_ITEMS));
            return items.stream()
                    .map(item -> item.findElement(ITEM_NAME).getText())
                    .anyMatch(name -> name.equalsIgnoreCase(itemName));
        } catch (Exception e) {
            return false;
        }
    }

    public String getCartItemName(int index) {
        List<WebElement> items = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(CART_ITEMS));
        return items.get(index).findElement(ITEM_NAME).getText();
    }

    public String getCartItemPrice(int index) {
        List<WebElement> items = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(CART_ITEMS));
        return items.get(index).findElement(ITEM_PRICE).getText();
    }
}
