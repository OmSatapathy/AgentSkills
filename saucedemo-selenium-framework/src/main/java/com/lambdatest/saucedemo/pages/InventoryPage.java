package com.lambdatest.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for /inventory.html — the product listing page.
 */
public class InventoryPage extends BasePage {

    private static final String INVENTORY_URL_FRAGMENT = "inventory.html";

    private static final By INVENTORY_ITEMS = By.cssSelector(".inventory_item");
    private static final By ITEM_NAME       = By.cssSelector(".inventory_item_name");
    private static final By CART_BADGE      = By.cssSelector("span.shopping_cart_badge");
    private static final By CART_LINK       = By.cssSelector("a.shopping_cart_link");
    private static final By PAGE_TITLE      = By.cssSelector(".title");
    // SauceDemo buttons have class "btn_inventory" (also btn, btn_primary, btn_small)
    private static final By ADD_BUTTON      = By.cssSelector("button.btn_inventory");

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    /** Add the first item in the inventory to the cart and return its name. */
    public String addFirstItemToCart() {
        // Wait for all inventory items to be visible
        List<WebElement> items = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(INVENTORY_ITEMS));

        WebElement firstItem = items.get(0);
        String itemName = firstItem.findElement(ITEM_NAME).getText();

        // Find the add-to-cart button within the first item
        WebElement addButton = firstItem.findElement(ADD_BUTTON);
        wait.until(ExpectedConditions.elementToBeClickable(addButton));

        log.info("Adding '{}' to cart via JS click", itemName);
        // Use JS click to bypass headless-mode interactability quirks
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addButton);

        // Wait for cart badge to confirm item was added
        wait.until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE));
        log.info("Cart badge confirmed visible after adding '{}'", itemName);
        return itemName;
    }

    /** Add a specific item by product name. */
    public InventoryPage addItemToCartByName(String productName) {
        log.info("Adding to cart by name: {}", productName);
        String selector = String.format("[data-test='add-to-cart-%s']",
                productName.toLowerCase().replace(" ", "-"));
        WebElement btn = waitForClickable(By.cssSelector(selector));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        return this;
    }

    /** Navigate to the shopping cart. */
    public CartPage goToCart() {
        log.info("Navigating to cart");
        WebElement cartLink = waitForClickable(CART_LINK);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cartLink);
        waitForUrlContains("cart.html");
        return new CartPage();
    }

    // -------------------------------------------------------------------------
    // State / Assertions
    // -------------------------------------------------------------------------

    public boolean isOnInventoryPage() {
        return waitForUrlContains(INVENTORY_URL_FRAGMENT);
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public int getCartItemCount() {
        try {
            return Integer.parseInt(
                    wait.until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE)).getText().trim());
        } catch (Exception e) {
            return 0;
        }
    }

    public int getInventoryItemCount() {
        List<WebElement> items = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(INVENTORY_ITEMS));
        return items.size();
    }
}
