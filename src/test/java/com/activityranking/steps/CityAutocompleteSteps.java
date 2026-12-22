package com.activityranking.steps;

import com.activityranking.pages.CitySearchPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class CityAutocompleteSteps {

    private CitySearchPage page;
    private String attemptedQuery;

    // Lazy initialization: Create page objects after scenario setup.
    private CitySearchPage page() {
        if (page == null) {
            page = new CitySearchPage();
        }
        return page;
    }

    @Given("the city search screen is displayed")
    public void searchScreenDisplayed() {
        page().openSearch();
    }

    @Given("the city search field is empty")
    public void searchFieldEmpty() {
        Assert.assertEquals(page().searchText(), "", "Search field should start empty");
    }

    @When("I enter {string} in the city search field")
    @When("I replace the search input with {string}")
    public void enterQuery(String query) {
        page().replaceSearch(query);
        Assert.assertEquals(page().searchText(), query, "Search input was not retained");
    }

    // Invalid input: Remember attempted input for the outcome assertion.
    @When("I attempt to enter {string} in the city search field")
    public void attemptQuery(String query) {
        attemptedQuery = query;
        page().replaceSearch(query);
    }

    @Then("the city suggestions should include {string}")
    public void suggestionsInclude(String city) {
        page().awaitSuggestion(city);
        Assert.assertTrue(page().visibleSuggestions().stream().anyMatch(item -> item.matches(city)),
                "City not found in suggestions: " + city);
    }

    @Then("no city suggestions should be displayed")
    public void noSuggestions() {
        page().awaitNoSuggestions(page().searchText());
        Assert.assertTrue(page().visibleSuggestions().isEmpty(), "Unexpected suggestions");
    }

    @Then("the city search field should contain {string}")
    public void fieldContains(String expected) {
        Assert.assertEquals(page().searchText(), expected);
    }

    // Stale suggestions: Check results after the latest query completes.
    @Then("the city suggestions should not include {string}")
    public void suggestionsExclude(String city) {
        page().awaitSearchCompletion(page().searchText());
        Assert.assertFalse(page().visibleSuggestions().stream().anyMatch(item -> item.matches(city)),
                "Stale city suggestion found: " + city);
    }

    @Then("no selectable city suggestions should be displayed")
    public void noSelectableSuggestions() {
        page().awaitNoSelectableSuggestions(page().searchText());
        Assert.assertFalse(page().hasSelectableSuggestions(), "Unexpected selectable suggestions");
    }

    // Negative outcome: Distinguish unknown city results from invalid characters.
    @Then("the search should display {string}")
    public void searchOutcome(String outcome) {
        switch (outcome) {
            case "an empty or no-results state" -> {
                Assert.assertEquals(page().searchText(), attemptedQuery, "Unknown city input changed");
                Assert.assertTrue(page().visibleSuggestions().isEmpty() || page().isNoResultsState(),
                        "Expected empty or no-results state");
            }
            case "no selectable suggestions" ->
                Assert.assertFalse(page().hasSelectableSuggestions(), "Invalid input returned suggestions");
            default -> Assert.fail("Unsupported expected outcome: " + outcome);
        }
    }

    @Then("the city search screen should remain usable")
    public void searchUsable() {
        Assert.assertTrue(page().isSearchUsable(), "Search field is not usable");
    }
}
