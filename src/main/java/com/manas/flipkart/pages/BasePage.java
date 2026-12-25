package com.manas.flipkart.pages;

import com.manas.flipkart.components.BaseComponent;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BasePage extends BaseComponent {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(Page page) {
        super(page);
    }

    /** An element that proves this page is ready. */
    protected abstract Locator loadedIndicator();

    /** Returns this page once ready, so navigation methods can chain it. */
    @SuppressWarnings("unchecked")
    public <T extends BasePage> T waitUntilLoaded() {
        waitVisible(loadedIndicator());
        log.info("{} loaded", getClass().getSimpleName());
        return (T) this;
    }
}
