package com.manas.flipkart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.LoadState;

public class ProductPage extends BasePage {

    private static final String FLAG = "sawGoingToCart";

    private final Locator addToCartButton;
    private final Locator iconButton;
    private final Locator cartButton;

    public ProductPage(Page page) {
        super(page);
        // Icon layout: the element with no text, just before "Buy with EMI" or "Buy now"
        this.iconButton = xp("//div[contains(@class,'_7dzyg20') and contains(.,'Buy now')]/div[1]")
        .locator("visible=true").first();
        // Text layout: a button that reads "Add to cart"
        this.addToCartButton = xp("//*[translate(normalize-space(text()),'ADTOCR','adtocr')='add to cart']")
                .locator("visible=true").first();
        this.cartButton = xp("//*[normalize-space(text())='Go to cart' or normalize-space(text())='Cart'] "
                + "| //a[contains(@href,'viewcart')]").locator("visible=true").first();
    }

    public ProductPage addToCart() {
        page.waitForLoadState(LoadState.LOAD);
        watchForGoingToCart();

        // Flipkart shows one of two layouts: a named button or only a cart icon
        boolean hasTextButton = appearsWithin(addToCartButton, 5000);
        Locator button = hasTextButton ? addToCartButton : iconButton;

        log.info("Clicking {}", hasTextButton ? "Add to cart text button" : "cart icon");
        button.highlight();
        button.click();
        return this;
    }

    public boolean buttonChangedToGoingToCart() {
        try {
            page.waitForFunction("flag => sessionStorage.getItem(flag) === 'true'", FLAG,
                    new Page.WaitForFunctionOptions().setTimeout(5000));
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    public CartPage goToCart() {
        try {
            page.waitForURL("**/viewcart**", new Page.WaitForURLOptions().setTimeout(5000));
        } catch (TimeoutError e) {
            cartButton.click();
            log.info("Clicked Cart");
            page.waitForURL("**/viewcart**");
        }
        return new CartPage(page).waitUntilLoaded();
    }

    /** Records "Going to cart" even if it shows only for a moment. */
    private void watchForGoingToCart() {
        page.evaluate("flag => {"
                + " sessionStorage.removeItem(flag);"
                + " new MutationObserver(() => {"
                + "   if (/going to cart/i.test(document.body.innerText)) sessionStorage.setItem(flag, 'true');"
                + " }).observe(document.body, {subtree: true, childList: true, characterData: true, attributes: true});"
                + "}", FLAG);
    }

    @Override
    protected Locator loadedIndicator() {
        return iconButton.or(addToCartButton).first();
    }
}