package com.manas.flipkart.pages;

import com.manas.flipkart.components.LoginPopup;
import com.manas.flipkart.components.SearchBar;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class HomePage extends BasePage {

    private final LoginPopup loginPopup;
    private final SearchBar searchBar;

    public HomePage(Page page) {
        super(page);
        this.loginPopup = new LoginPopup(page);
        this.searchBar = new SearchBar(page);
    }

    public HomePage open(String url) {
        page.navigate(url);
        return this;
    }

    public HomePage closeLoginPopup() {
        loginPopup.closeIfPresent();
        return this;
    }

    public SearchResultsPage searchFor(String keyword) {
        searchBar.search(keyword);
        return new SearchResultsPage(page).waitUntilLoaded();
    }

    @Override
    protected Locator loadedIndicator() {
        return page.locator("input[name='q']:visible").first();
    }
}
