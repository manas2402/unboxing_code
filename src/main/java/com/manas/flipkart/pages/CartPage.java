package com.manas.flipkart.pages;

import java.util.regex.Pattern;

import com.manas.flipkart.components.LoginForm;
import com.manas.flipkart.components.RemoveDialog;
import com.manas.flipkart.utils.TextUtils;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class CartPage extends BasePage {

    private static final Pattern TOTAL_ROW = Pattern.compile("^\\s*Total Amount\\s*₹\\s*[\\d,]+\\s*$");
    private static final Pattern QUANTITY_TOAST = Pattern.compile("You.ve changed .+ QUANTITY to .\\d+.");
    private static final Pattern REMOVED_TOAST = Pattern.compile("from your cart", Pattern.CASE_INSENSITIVE);

    public CartPage(Page page) {
        super(page);
    }

    public Locator item(String productName) {
        return page.getByText(productName).first();
    }

    public int totalAmount() {
        Locator row = page.locator("div").filter(new Locator.FilterOptions().setHasText(TOTAL_ROW)).last();
        return TextUtils.parsePrice(waitVisible(row).innerText());
    }

    public void increaseQuantity() {
    Locator plus = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("+").setExact(true)).first();
    if (appearsWithin(plus, 3000)) {
        plus.click();
        return;
    }
    // Dropdown layout: open "Qty: 1" and pick 2
    page.getByText(Pattern.compile("^\\s*Qty\\s*:?\\s*1\\s*$")).first().click();
    page.getByText("2", new Page.GetByTextOptions().setExact(true)).last().click();
    }
    
    public String quantityMessage() {
        Locator toast = page.getByText(QUANTITY_TOAST).first();
        if (!appearsWithin(toast, 8000)) {
            log.warn("Quantity message not shown");
            return "";
        }
        return TextUtils.normalize(toast.innerText());
    }

    public RemoveDialog clickRemove() {
        Locator remove = xp("//div[normalize-space()='Remove' and not(.//div[normalize-space()='Remove'])]")
                .locator("visible=true").first();
        remove.click();
        log.info("Clicked Remove");
        return new RemoveDialog(page);
    }

    public String removedMessage() {
        Locator toast = page.getByText(REMOVED_TOAST).first();
        if (!appearsWithin(toast, 8000)) {
            log.warn("Removal message not shown");
            return "";
        }
        return TextUtils.normalize(toast.innerText());
    }

    /** Opens the login form from the empty cart screen. */
    public LoginForm openLogin() {
        xp("//*[normalize-space(text())='Missing Cart items?']"
            + "/following::*[normalize-space(text())='Login'][1]").click();
        return new LoginForm(page);
    }

    public Locator emptyCartTitle() {
        return page.getByText("Missing Cart items?");
    }

    public Locator emptyCartSubtitle() {
        return page.getByText("Login to see the items you added previously");
    }

    public boolean hasEmptyCartSubtitle() {
        return appearsWithin(emptyCartSubtitle(), 5000);
    }

    @Override
    protected Locator loadedIndicator() {
        return page.getByText("Total Amount").first();
    }
}
