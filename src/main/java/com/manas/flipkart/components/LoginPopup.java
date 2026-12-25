package com.manas.flipkart.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class LoginPopup extends BaseComponent {

    private final Locator closeIcon;

    public LoginPopup(Page page) {
        super(page);
        this.closeIcon = page.locator("span[role='button']:has-text('✕'), button:has-text('✕')").first();
    }

    /** The popup is not shown on every visit, so it is closed only if it appears. */
    public void closeIfPresent() {
        if (appearsWithin(closeIcon, 7000)) {
            closeIcon.click();
        }
    }
}
