package com.manas.flipkart.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.WaitForSelectorState;

/** Common behaviour for every page and reusable UI component. */
public abstract class BaseComponent {

    protected final Page page;

    protected BaseComponent(Page page) {
        this.page = page;
    }

    protected Locator xp(String expression) {
        return page.locator("xpath=" + expression);
    }

    protected Locator waitVisible(Locator locator) {
        locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return locator;
    }

    protected boolean appearsWithin(Locator locator, double timeoutMs) {
        try {
            locator.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE).setTimeout(timeoutMs));
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }
}