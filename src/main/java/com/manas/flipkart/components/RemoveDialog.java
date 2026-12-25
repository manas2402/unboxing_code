package com.manas.flipkart.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class RemoveDialog extends BaseComponent {

    private final Locator cancelButton;
    private final Locator removeButton;

    public RemoveDialog(Page page) {
        super(page);
        // The pop-up is added at the end of the page, so take the last match.
        this.cancelButton = button("cancel");
        this.removeButton = button("remove");
    }

    private Locator button(String label) {
        return xp("//*[translate(normalize-space(text()),'CANCELRMOV','cancelrmov')='" + label + "']")
                .locator("visible=true").last();
    }

    public boolean isShown() {
        return appearsWithin(cancelButton, 5000);
    }

    public Locator cancelButton() {
        return cancelButton;
    }

    public Locator removeButton() {
        return removeButton;
    }

    public void confirmRemove() {
        removeButton.click();
    }
}