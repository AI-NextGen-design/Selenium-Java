package com.avishek.pages;

import com.avishek.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {
    private static final Keys SELECT_ALL_MODIFIER =
            System.getProperty("os.name", "").toLowerCase().contains("mac") ? Keys.COMMAND : Keys.CONTROL;

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofMillis(ConfigManager.getTimeout()));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    // Playwright auto-waited until the click would land on the element. Selenium does not, so retry
    // while a loader/overlay intercepts the click (OrangeHRM shows one while forms load).
    protected void click(By by) {
        wait.ignoring(ElementClickInterceptedException.class, StaleElementReferenceException.class)
                .until(d -> {
                    WebElement el = ExpectedConditions.elementToBeClickable(by).apply(d);
                    if (el == null) return false;
                    el.click();
                    return true;
                });
    }

    // Equivalent of Playwright fill(): clear then type
    protected void type(By by, String text) {
        WebElement el = visible(by);
        // clear() is unreliable on React/Vue inputs
        el.sendKeys(Keys.chord(SELECT_ALL_MODIFIER, "a"), Keys.DELETE);
        el.sendKeys(text);
    }

    protected String text(By by) {
        return visible(by).getText();
    }

    // Equivalent of locator.first().waitFor() + allInnerTexts()
    protected List<String> texts(By by) {
        visible(by);
        return driver.findElements(by).stream().map(WebElement::getText).toList();
    }

    protected boolean isDisplayedNow(By by) {
        return driver.findElements(by).stream().anyMatch(WebElement::isDisplayed);
    }

    // Safe XPath string literal for text containing quotes
    protected static String xpathLiteral(String s) {
        if (!s.contains("'")) return "'" + s + "'";
        if (!s.contains("\"")) return "\"" + s + "\"";
        return "concat('" + s.replace("'", "',\"'\",'") + "')";
    }
}
