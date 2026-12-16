package com.avishek.context;

import com.avishek.drivers.DriverManager;
import org.openqa.selenium.WebDriver;

public class TestContext {
    private WebDriver driver;

    public void initializeDriver() {
        driver = DriverManager.getDriver();
    }

    public WebDriver getDriver() {
        return driver;
    }
}
