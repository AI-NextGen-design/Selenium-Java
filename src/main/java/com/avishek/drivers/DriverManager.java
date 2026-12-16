package com.avishek.drivers;

import com.avishek.config.ConfigManager;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

// One WebDriver per thread, replaces Playwright + Browser + BrowserContext
public final class DriverManager {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    // Browser/driver launches are serialised: concurrent cold starts made the first navigation time out
    private static final Object LAUNCH_LOCK = new Object();

    private DriverManager() {
    }

    public static void initialize() {
        if (DRIVER.get() != null) {
            return;
        }
        WebDriver driver;
        synchronized (LAUNCH_LOCK) {
            driver = DriverFactory.create();
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofMillis(ConfigManager.getNavigationTimeout()));
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVER.remove();
        }
    }
}
