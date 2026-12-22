package com.activityranking.steps;

import com.activityranking.pages.CitySearchPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class MobileInteractionSteps {

    private CitySearchPage page;

    // Lazy initialization: Create page objects only after scenario driver setup.
    private CitySearchPage page() {
        if (page == null) {
            page = new CitySearchPage();
        }
        return page;
    }

    @When("I access the city search field")
    public void accessSearchField() {
        page().openSearch();
    }

    @When("I tap the city search field")
    public void tapSearchField() {
        page().focusSearch();
    }

    // Keyboard assertion: Wait for visibility before asserting native keyboard state.
    @Then("the native keyboard should be displayed")
    public void keyboardDisplayed() {
        page().awaitKeyboard(true);
        Assert.assertTrue(page().isKeyboardShown(), "Keyboard is not displayed");
    }

    // Keyboard interaction: Reuse shared handling without platform-specific test steps.
    @When("I dismiss the native keyboard")
    public void dismissKeyboard() {
        page().dismissKeyboard();
    }

    @Then("the native keyboard should be dismissed")
    public void keyboardDismissed() {
        page().awaitKeyboard(false);
        Assert.assertFalse(page().isKeyboardShown(), "Keyboard is still displayed");
    }
}
