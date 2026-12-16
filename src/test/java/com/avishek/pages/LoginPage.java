package com.avishek.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final By USER_NAME_INPUT = By.xpath("//input[@name='username']");
    private static final By PASSWORD_INPUT = By.xpath("//input[@name = 'password']");
    private static final By LOGIN_BUTTON = By.xpath("//button[@type = 'submit']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToOrangeHRM(String appURL) {
        driver.get(appURL);
    }

    public void login(String username, String password) {
        type(USER_NAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }
}
