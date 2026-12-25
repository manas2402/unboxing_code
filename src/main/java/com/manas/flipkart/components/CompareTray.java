package com.manas.flipkart.components;

import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CompareTray extends BaseComponent {

    public CompareTray(Page page) {
        super(page);
    }

    /** Tray button that reads "COMPARE n". */
    public Locator counter(int itemCount) {
        Pattern label = Pattern.compile("^\\s*COMPARE\\s*" + itemCount + "\\s*$", Pattern.CASE_INSENSITIVE);
        return page.locator("a, div").filter(new Locator.FilterOptions().setHasText(label)).last();
    }

    public boolean isShown() {
        return appearsWithin(page.locator(
                "xpath=//*[translate(normalize-space(text()),'compare','COMPARE')='COMPARE']").first(), 5000);
    }
}
