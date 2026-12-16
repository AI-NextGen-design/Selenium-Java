package com.avishek.stepdefinitions;

import com.avishek.context.TestContext;
import com.avishek.pages.LandingPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import org.testng.Assert;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LandingPageSteps {
    private final TestContext testContext;
    private final LandingPage landingPage;

    public LandingPageSteps(TestContext testContext) {
        this.testContext = testContext;
        this.landingPage = new LandingPage(testContext.getDriver());
    }

    @Then("navigate the side menu options")
    public void validateTheSideMenu(List<String> expectedSideMenu) {
        Set<String> actualSideMenu = new HashSet<>(landingPage.getSideMenu());
        Assert.assertEquals(actualSideMenu, new HashSet<>(expectedSideMenu));
    }

    @Then("Click on side panel {string}")
    public void clickOnSidePanel(String sidePanel) {
        landingPage.clickSidePanel(sidePanel);
    }
}