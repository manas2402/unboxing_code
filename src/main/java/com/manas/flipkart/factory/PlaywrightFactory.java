package com.manas.flipkart.factory;

import com.manas.flipkart.config.ConfigReader;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;

import java.nio.file.Path;

/** Owns the Playwright lifecycle. Create one instance per test thread. */
public class PlaywrightFactory implements AutoCloseable {

    private final Playwright playwright;
    private final Browser browser;
    private final BrowserContext context;
    private final Page page;

    public PlaywrightFactory() {
        playwright = Playwright.create();
        browser = launch(ConfigReader.get("browser"));
        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1440, 900));
        context.setDefaultTimeout(ConfigReader.getInt("timeout.ms"));
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        page = context.newPage();
    }

    private Browser launch(String name) {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(ConfigReader.getBoolean("headless"))
                .setSlowMo(ConfigReader.getInt("slowmo.ms"));
        return BrowserKind.valueOf(name.toUpperCase()).launch(playwright, options);
    }

    public Page getPage() {
        return page;
    }

    public BrowserContext getContext() {
        return context;
    }

    public void saveTrace(Path path) {
        context.tracing().stop(new Tracing.StopOptions().setPath(path));
    }

    @Override
    public void close() {
        context.close();
        browser.close();
        playwright.close();
    }
}
