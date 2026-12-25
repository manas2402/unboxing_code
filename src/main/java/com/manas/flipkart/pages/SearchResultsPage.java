package com.manas.flipkart.pages;

import java.util.regex.Pattern;

import com.manas.flipkart.components.CompareTray;
import com.manas.flipkart.model.Product;
import com.manas.flipkart.utils.TextUtils;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class SearchResultsPage extends BasePage {

    private static final Pattern PRICE = Pattern.compile("^₹[\\d,]+$");

    private final Locator productCards;
    private final CompareTray compareTray;

    public SearchResultsPage(Page page) {
        super(page);
        // Attribute based: Flipkart's CSS class names are generated and change often.
        this.productCards = page.locator("div[data-id]:has(a[href*='/p/'])");
        this.compareTray = new CompareTray(page);
    }

    public String resultSummary(String keyword) {
        Locator summary = page.locator("xpath=(//*[starts-with(normalize-space(.),'Showing') "
                + "and contains(.,'results for')])[last()]");
        if (!appearsWithin(summary, 10000)) {
            log.warn("Result summary not found for {}", keyword);
            return "";
        }
        return TextUtils.normalize(summary.innerText());
    }

    /** @param position 1-based position in the listing */
    private Locator card(int position) {
        return waitVisible(productCards.nth(position - 1));
    }

    public Product productAt(int position) {
        Locator card = card(position);
        String name = card.locator("img[alt]").first().getAttribute("alt");
        int price = TextUtils.parsePrice(card.getByText(PRICE).first().innerText());
        return new Product(name.trim(), price);
    }

    public void addToCompare(int position) {
        Locator compare = page.locator("xpath=(//*[normalize-space(text())='Add to Compare'])["
                + position + "]");
        compare.scrollIntoViewIfNeeded();
        compare.click();
        log.info("Clicked Add to Compare for position {}", position);
    }

    public Locator compareCheckbox(int position) {
        return page.locator("xpath=(//*[normalize-space(text())='Add to Compare'])[" + position
                + "]/preceding::input[@type='checkbox'][1]");
    }

    public CompareTray compareTray() {
        return compareTray;
    }

    /** Clicks the product name. Flipkart normally opens the product in a new tab. */
    public ProductPage openProduct(int position, Product product) {
        Locator card = card(position);
        Locator link = card.locator("a[href*='/p/']").first();
        Locator title = card.getByText(product.name(), new Locator.GetByTextOptions().setExact(true)).first();
        if ("_blank".equals(link.getAttribute("target"))) {
            Page productTab = page.waitForPopup(title::click);
            productTab.waitForLoadState();
            return new ProductPage(productTab).waitUntilLoaded();
        }
        title.click();
        return new ProductPage(page).waitUntilLoaded();
    }

    @Override
    protected Locator loadedIndicator() {
        return productCards.first();
    }
}
