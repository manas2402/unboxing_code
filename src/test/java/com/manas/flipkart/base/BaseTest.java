package com.manas.flipkart.base;

import com.manas.flipkart.factory.PlaywrightFactory;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;
import java.nio.file.Paths;

public abstract class BaseTest {

    private static final ThreadLocal<PlaywrightFactory> FACTORY = new ThreadLocal<>();

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @BeforeMethod
    public void setUp() {
        FACTORY.set(new PlaywrightFactory());
    }

    protected Page page() {
        return FACTORY.get().getPage();
    }

    protected void step(String description) {
        log.info(description);
        Allure.step(description);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        PlaywrightFactory factory = FACTORY.get();
        if (factory == null) {
            return;
        }
        try {
            if (!result.isSuccess()) {
                captureEvidence(factory, result.getName());
            }
        } finally {
            factory.close();
            FACTORY.remove();
        }
    }

    private void captureEvidence(PlaywrightFactory factory, String testName) {
        for (Page tab : factory.getContext().pages()) {
            Allure.addAttachment(testName, "image/png", new ByteArrayInputStream(tab.screenshot()), ".png");
        }
        factory.saveTrace(Paths.get("target", "evidence",
                testName + "-" + Thread.currentThread().getId() + "-trace.zip"));
    }
}
