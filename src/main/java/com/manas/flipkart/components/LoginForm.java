package com.manas.flipkart.components;

import java.util.regex.Pattern;

import com.manas.flipkart.utils.TextUtils;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

/** Mobile + OTP login. The OTP is typed by a person; it is never automated. */
public class LoginForm extends BaseComponent {

    private static final double OTP_WAIT_MS = 120_000;

    private final Locator mobileInput;
    private final Locator requestOtpButton;
    private final Locator verifyButton;

    public LoginForm(Page page) {
        super(page);

        this.mobileInput = page.getByLabel("Phone Number");
        this.requestOtpButton = page.getByText(
                Pattern.compile("^(Continue|Request OTP)$", Pattern.CASE_INSENSITIVE));
        this.verifyButton = page.getByText(TextUtils.exactIgnoreCase("Verify"));
    }

    public void requestOtp(String mobileNumber) {
        waitVisible(mobileInput).fill(mobileNumber);
        waitVisible(requestOtpButton).click();
    }

    /** Blocks until the tester enters the OTP and submits it (up to 2 minutes). */
    public void waitForManualOtp() {
        waitVisible(verifyButton);
        verifyButton.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.HIDDEN)
                .setTimeout(OTP_WAIT_MS));
    }
}