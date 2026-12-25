package com.manas.flipkart.tests;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.manas.flipkart.base.BaseTest;
import com.manas.flipkart.components.LoginForm;
import com.manas.flipkart.components.RemoveDialog;
import com.manas.flipkart.config.ConfigReader;
import com.manas.flipkart.data.SearchData;
import com.manas.flipkart.model.Product;
import com.manas.flipkart.pages.CartPage;
import com.manas.flipkart.pages.HomePage;
import com.manas.flipkart.pages.ProductPage;
import com.manas.flipkart.pages.SearchResultsPage;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CartFlowTest extends BaseTest {

    @Test(dataProvider = "searches", dataProviderClass = SearchData.class,
            description = "Search, compare, add to cart, change quantity and remove a product")
    public void searchCompareAndManageCart(String keyword, int first, int second) {
        // Soft assertions: data checks are reported at the end without stopping the flow.
        SoftAssert soft = new SoftAssert();

        SearchResultsPage results = search(keyword, soft);
        compare(results, soft, first, second);
        Product product = results.productAt(first);
        CartPage cart = addToCart(results, first, product, soft);
        increaseQuantity(cart, product, soft);
        removeAndVerifyEmptyCart(cart, product, soft);
        loginIfRequested(cart);

        soft.assertAll();
    }

    private SearchResultsPage search(String keyword, SoftAssert soft) {
        step("Open Flipkart, close login popup, search for " + keyword);
        SearchResultsPage results = new HomePage(page())
                .open(ConfigReader.get("base.url"))
                .closeLoginPopup()
                .searchFor(keyword);
        verifyResultSummary(results.resultSummary(keyword), keyword, soft);
        return results;
    }

    private void compare(SearchResultsPage results, SoftAssert soft, int... positions) {
        step("Add products to compare");
        for (int position : positions) {
                results.addToCompare(position);
                assertThat(results.compareCheckbox(position)).isChecked();
        }
        soft.assertTrue(results.compareTray().isShown(), "Compare tray is not shown");
    }

    private CartPage addToCart(SearchResultsPage results, int position, Product product, SoftAssert soft) {
        step("Open " + product.name() + " and add to cart");
        ProductPage productPage = results.openProduct(position, product);
        productPage.addToCart();
        soft.assertTrue(productPage.buttonChangedToGoingToCart(), "Button did not change to 'Going to cart'");
        CartPage cart = productPage.goToCart();
        assertThat(cart.item(product.name())).isVisible();
        soft.assertEquals(cart.totalAmount(), product.price(),
                "Total Amount differs from listing price (check platform fee / delivery charges)");
        return cart;
    }

    private void increaseQuantity(CartPage cart, Product product, SoftAssert soft) {
        step("Increase quantity by 1");
        cart.increaseQuantity();
        verifyQuantityMessage(cart.quantityMessage(), product.name(), 2, soft);
    }

    private void removeAndVerifyEmptyCart(CartPage cart, Product product, SoftAssert soft) {
        step("Remove product and verify empty cart");
        RemoveDialog dialog = cart.clickRemove();
        boolean popupShown = dialog.isShown();
        soft.assertTrue(popupShown, "Pop-up with Cancel and Remove was not shown");
        if (popupShown) {
            assertThat(dialog.removeButton()).isVisible();
            dialog.confirmRemove();
        }

        String removed = cart.removedMessage();
        soft.assertTrue(removed.contains(product.name()), "Unexpected removal message: " + removed);
        assertThat(cart.emptyCartTitle()).isVisible();
        soft.assertTrue(cart.hasEmptyCartSubtitle(),
        "'Login to see the items you added previously' is not shown on the empty cart screen");
    }

    /** Optional: runs only with -Dlogin.mobile=<your number> in a visible browser. */
    private void loginIfRequested(CartPage cart) {
        String mobile = ConfigReader.get("login.mobile");
        if (mobile.isEmpty()) {
            return;
        }
        step("Log in from the empty cart; type the OTP in the browser");
        LoginForm form = cart.openLogin();
        form.requestOtp(mobile);
        form.waitForManualOtp();
    }

    private void verifyResultSummary(String actual, String keyword, SoftAssert soft) {
        log.info("Result summary: {}", actual);
        String total = ConfigReader.get("expected.total.results");
        if (!total.isEmpty()) {
            String expected = "Showing 1 – 24 of " + total + " results for \"" + keyword + "\"";
            soft.assertEquals(actual, expected, "Result summary mismatch");
        }
        soft.assertTrue(actual.contains("results for"), "Result summary not found on the page");
    }

    /** Flipkart may truncate long names with "...", so the shown name must be a prefix of the full one. */
    private void verifyQuantityMessage(String actual, String productName, int quantity, SoftAssert soft) {
        Matcher m = Pattern.compile("You've changed '(.+?)(?:\\.\\.\\.)?' QUANTITY to '" + quantity + "'")
                .matcher(actual);
        if (!m.find()) {
                soft.assertTrue(false, "Quantity message not shown or different: '" + actual + "'");
                    return;
            }
        soft.assertTrue(productName.startsWith(m.group(1)), "Wrong product in message: " + actual);
    }
}
