package com.lambdatest.saucedemo.tests;

import com.lambdatest.saucedemo.base.BaseTest;
import com.lambdatest.saucedemo.pages.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Order Flow Test Suite — SauceDemo (https://www.saucedemo.com)
 *
 * Flow under test:
 *   Login → Browse Inventory → Add to Cart → Checkout → Confirm Order
 *
 * Test 1 (Positive): Full successful order with a valid standard user.
 * Test 2 (Negative): Attempt to login as a locked-out user; verify error message.
 */
public class OrderFlowTest extends BaseTest {

    // =========================================================================
    // TEST 1 — POSITIVE: Successful end-to-end order flow
    // =========================================================================

    @Test(
        description = "Positive: Standard user can complete a full order from login to confirmation",
        groups = {"smoke", "order-flow", "positive"},
        priority = 1
    )
    public void testSuccessfulOrderFlow() {

        // ── Step 1: Navigate to SauceDemo ──────────────────────────────────
        step("Navigate to " + cfg.appUrl());
        LoginPage loginPage = new LoginPage().open(cfg.appUrl());

        assertThat(loginPage.isOnLoginPage())
                .as("Should be on the login page")
                .isTrue();

        // ── Step 2: Login with valid credentials ───────────────────────────
        step("Login as valid user: " + cfg.validUsername());
        InventoryPage inventoryPage = loginPage.loginAs(cfg.validUsername(), cfg.validPassword());

        assertThat(inventoryPage.isOnInventoryPage())
                .as("Should land on inventory page after login")
                .isTrue();

        assertThat(inventoryPage.getPageHeading())
                .as("Inventory page heading")
                .isEqualToIgnoringCase("Products");

        assertThat(inventoryPage.getInventoryItemCount())
                .as("Should have products listed")
                .isGreaterThan(0);

        step("Verified: Inventory page loaded with " + inventoryPage.getInventoryItemCount() + " products");

        // ── Step 3: Add first product to cart ─────────────────────────────
        step("Add first item to cart");
        String addedItem = inventoryPage.addFirstItemToCart();

        assertThat(inventoryPage.getCartItemCount())
                .as("Cart badge should show 1 after adding an item")
                .isEqualTo(1);

        step("Item added to cart: " + addedItem);

        // ── Step 4: Navigate to cart ───────────────────────────────────────
        step("Navigate to Shopping Cart");
        CartPage cartPage = inventoryPage.goToCart();

        assertThat(cartPage.isOnCartPage())
                .as("Should be on the cart page")
                .isTrue();

        assertThat(cartPage.getCartItemCount())
                .as("Cart should contain exactly 1 item")
                .isEqualTo(1);

        assertThat(cartPage.containsItem(addedItem))
                .as("Cart should contain the item we added: " + addedItem)
                .isTrue();

        step("Cart verified — item present: " + addedItem + " at price: " + cartPage.getCartItemPrice(0));

        // ── Step 5: Proceed to checkout ────────────────────────────────────
        step("Proceed to Checkout (Step 1 — Customer Info)");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        assertThat(checkoutPage.isOnCheckoutStepOne())
                .as("Should be on checkout step 1")
                .isTrue();

        // ── Step 6: Fill customer information ─────────────────────────────
        step("Fill in customer info: " + cfg.checkoutFirstName() + " " + cfg.checkoutLastName());
        checkoutPage.fillCustomerInfo(
                cfg.checkoutFirstName(),
                cfg.checkoutLastName(),
                cfg.checkoutZipCode()
        ).clickContinue();

        assertThat(checkoutPage.isOnCheckoutStepTwo())
                .as("Should advance to checkout step 2 — order review")
                .isTrue();

        step("Order Summary — Subtotal: " + checkoutPage.getSubtotal()
                + " | Tax: " + checkoutPage.getTax()
                + " | Total: " + checkoutPage.getTotal());

        // ── Step 7: Confirm order ──────────────────────────────────────────
        step("Click Finish — place the order");
        OrderConfirmationPage confirmationPage = checkoutPage.clickFinish();

        assertThat(confirmationPage.isOrderConfirmed())
                .as("Should be on checkout-complete page")
                .isTrue();

        assertThat(confirmationPage.getConfirmationHeader())
                .as("Confirmation header text")
                .isEqualTo(OrderConfirmationPage.EXPECTED_HEADER);

        assertThat(confirmationPage.getConfirmationText())
                .as("Confirmation body text")
                .isEqualTo(OrderConfirmationPage.EXPECTED_TEXT);

        assertThat(confirmationPage.isConfirmationImageDisplayed())
                .as("Pony Express confirmation image should be visible")
                .isTrue();

        step("Order confirmed! Header: '" + confirmationPage.getConfirmationHeader() + "'");
    }

    // =========================================================================
    // TEST 2 — NEGATIVE: Locked-out user cannot log in
    // =========================================================================

    @Test(
        description = "Negative: Locked-out user is blocked at login with a descriptive error message",
        groups = {"regression", "order-flow", "negative"},
        priority = 2
    )
    public void testOrderFlowWithLockedOutUser() {

        // ── Step 1: Navigate to SauceDemo ──────────────────────────────────
        step("Navigate to " + cfg.appUrl());
        LoginPage loginPage = new LoginPage().open(cfg.appUrl());

        assertThat(loginPage.isOnLoginPage())
                .as("Should be on the login page")
                .isTrue();

        // ── Step 2: Attempt login with a locked-out user ───────────────────
        step("Attempt login as locked user: " + cfg.lockedUsername());
        loginPage.loginExpectingFailure(cfg.lockedUsername(), cfg.lockedPassword());

        // ── Step 3: Verify user is NOT redirected to inventory ─────────────
        step("Assert user remains on the login page");
        assertThat(loginPage.isOnLoginPage())
                .as("Locked user should NOT be redirected to inventory")
                .isTrue();

        // ── Step 4: Verify error message is displayed ──────────────────────
        step("Assert error message is displayed");
        assertThat(loginPage.isErrorDisplayed())
                .as("An error message should be visible")
                .isTrue();

        String errorMsg = loginPage.getErrorMessage();
        step("Error message received: '" + errorMsg + "'");

        assertThat(errorMsg)
                .as("Error message should indicate the account is locked")
                .containsIgnoringCase("locked out");

        // ── Step 5: Verify the URL has NOT changed ─────────────────────────
        step("Assert URL has not changed to inventory");
        assertThat(loginPage.getCurrentUrl())
                .as("URL should remain on the login page, not /inventory.html")
                .doesNotContain("inventory.html");

        step("Negative test complete — locked user correctly blocked with error: '" + errorMsg + "'");
    }
}
