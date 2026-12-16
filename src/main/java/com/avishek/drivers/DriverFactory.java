package com.avishek.drivers;

import com.avishek.config.ConfigManager;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static WebDriver create() {
        boolean headless = ConfigManager.isHeadless();
        return switch (ConfigManager.getBrowser().toLowerCase()) {
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                o.setPageLoadStrategy(PageLoadStrategy.EAGER); // explicit waits cover the rest; avoids slow-site load timeouts
                if (headless) o.addArguments("-headless");
                o.addArguments("--width=1920", "--height=1080");
                yield new FirefoxDriver(o);
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                o.setPageLoadStrategy(PageLoadStrategy.EAGER); // explicit waits cover the rest; avoids slow-site load timeouts
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1920,1080");
                yield new EdgeDriver(o);
            }
            // Safari is macOS only and has no headless mode
            case "safari", "webkit" -> new SafariDriver();
            default -> {
                ChromeOptions o = new ChromeOptions();
                o.setPageLoadStrategy(PageLoadStrategy.EAGER); // explicit waits cover the rest; avoids slow-site load timeouts
                if (headless) o.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
                o.addArguments("--window-size=1920,1080");
                // Parallel headed windows get throttled when occluded/backgrounded, which caused
                // "Timed out receiving message from renderer" page-load failures
                o.addArguments("--disable-backgrounding-occluded-windows",
                        "--disable-renderer-backgrounding",
                        "--disable-background-timer-throttling");
                yield new ChromeDriver(o);
            }
        };
    }
}
