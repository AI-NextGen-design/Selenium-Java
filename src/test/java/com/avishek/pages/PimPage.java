package com.avishek.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PimPage extends BasePage {
    private static final By FIRST_NAME = By.xpath("//input[@name = 'firstName']");
    private static final By MIDDLE_NAME = By.xpath("//input[@name = 'middleName']");
    private static final By LAST_NAME = By.xpath("//input[@name = 'lastName']");
    private static final By SAVE_BUTTON = By.xpath("//button[@type='submit']");

    public PimPage(WebDriver driver) {
        super(driver);
    }

    // Playwright getByRole(LINK, name) matched a substring, so contains() keeps that behaviour
    public void clickPimHeader(String headerName) {
        click(By.xpath("//a[contains(normalize-space(), " + xpathLiteral(headerName) + ")]"));
    }

    public void enterEmployeeDetailsAndSave(String firstNameValue, String middleNameValue, String lastNameValue) {
        type(FIRST_NAME, firstNameValue);
        type(MIDDLE_NAME, middleNameValue);
        type(LAST_NAME, lastNameValue);
        click(SAVE_BUTTON);
    }
}
