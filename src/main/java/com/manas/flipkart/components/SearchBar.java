package com.manas.flipkart.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class SearchBar extends BaseComponent {

    private final Locator input;

    public SearchBar(Page page) {
        super(page);
        this.input = page.locator("input[name='q']:visible").first();
    }

    public void search(String keyword) {
        input.click();
        input.fill(keyword);
        input.press("Enter");
    }
}
