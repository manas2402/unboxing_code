package com.manas.flipkart.factory;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import com.microsoft.playwright.Playwright;

/** Add a browser by adding a constant; PlaywrightFactory does not change. */
public enum BrowserKind {
    CHROMIUM {
        @Override
        Browser launch(Playwright pw, LaunchOptions options) {
            return pw.chromium().launch(options);
        }
    },
    CHROME {
        @Override
        Browser launch(Playwright pw, LaunchOptions options) {
            return pw.chromium().launch(options.setChannel("chrome"));
        }
    },
    FIREFOX {
        @Override
        Browser launch(Playwright pw, LaunchOptions options) {
            return pw.firefox().launch(options);
        }
    },
    WEBKIT {
        @Override
        Browser launch(Playwright pw, LaunchOptions options) {
            return pw.webkit().launch(options);
        }
    };

    abstract Browser launch(Playwright pw, LaunchOptions options);
}
