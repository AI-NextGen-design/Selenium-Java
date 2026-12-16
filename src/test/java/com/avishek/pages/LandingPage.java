package com.avishek.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class LandingPage extends BasePage {
    private static final By UPGRADE_BUTTON = By.xpath("//button[contains(@class,'upgrade')]");
    private static final By LEFT_NAVIGATION_MENU =
            By.cssSelector("a.oxd-main-menu-item span.oxd-main-menu-item--name");
    private static final By SIDE_PANEL_COLLAPSE =
            By.xpath("//button[@class='oxd-icon-button oxd-main-menu-button']");

    public LandingPage(WebDriver driver) {
        super(driver);
    }

    public String getUpgradeText() {
        return text(UPGRADE_BUTTON);
    }

    public List<String> getSideMenu() {
        return texts(LEFT_NAVIGATION_MENU);
    }

    public void clickSidePanel(String menuName) {
        // Any text node, not just the first: Vue leaves empty text nodes before the real text
        By menuItem = By.xpath("//*[text()[normalize-space()=" + xpathLiteral(menuName) + "]]");
        // Wait for the side panel to render, then expand it only if the item is hidden
        visible(LEFT_NAVIGATION_MENU);
        if (!isDisplayedNow(menuItem)) {
            click(SIDE_PANEL_COLLAPSE);
        }
        click(menuItem);
    }
}
