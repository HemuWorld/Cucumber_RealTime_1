package org.example.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.pages.AmazonHomePage;
import org.testng.Assert;

public class AmazonSteps {

    private final AmazonHomePage homePage =
            new AmazonHomePage();


    // =========================
    // Search
    // =========================
    @When("user enters {string} in search box")
    public void userEntersInSearchBox(String product) {
        homePage.enterSearchText(product);
    }

    @When("user clicks on search button")
    public void userClicksOnSearchButton() {
        homePage.clickSearchButton();
    }

    @Then("search results should be displayed")
    public void searchResultsShouldBeDisplayed() {
        Assert.assertTrue(
                homePage.isResultDisplayed(),
                "Search results are not displayed."
        );
    }

    @Then("results page should contain {string}")
    public void resultsPageShouldContain(String product) {
        Assert.assertTrue(
                homePage.pageContainsText(product),
                "Results page does not contain product."
        );
    }
}
