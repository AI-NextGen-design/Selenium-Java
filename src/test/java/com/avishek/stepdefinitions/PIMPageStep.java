package com.avishek.stepdefinitions;

import com.avishek.context.TestContext;
import com.avishek.pages.PimPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

public class PIMPageStep {
    private final TestContext testContext;
    private final PimPage pimPage;

    public PIMPageStep(TestContext testContext) {
        this.testContext = testContext;
        this.pimPage = new PimPage(testContext.getDriver());
    }

    @Then("Click On Add Employee {string}")
    public void clickOnAddEmployee(String headerMenu) {
        pimPage.clickPimHeader(headerMenu);
    }

    @And("Enter employee details and click on save button {string} {string} {string}")
    public void enterEmployeeDetailsAndClickOnSaveButton(String firstName, String middleName, String lastName) {
        pimPage.enterEmployeeDetailsAndSave(firstName, middleName, lastName);
    }
}