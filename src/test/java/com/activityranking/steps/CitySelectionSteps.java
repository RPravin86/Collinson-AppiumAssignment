package com.activityranking.steps;

import com.activityranking.pages.ActivityRankingPage;
import com.activityranking.pages.CitySearchPage;
import com.activityranking.pages.CitySearchPage.CitySuggestion;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import java.util.List;
import java.util.Map;

public class CitySelectionSteps {

    private static final Logger LOG = LogManager.getLogger(CitySelectionSteps.class);
    private CitySearchPage page;
    private CitySuggestion chosen;
    private List<CitySuggestion> initialSuggestions;

    private CitySearchPage page() {
        if (page == null) {
            page = new CitySearchPage();
        }
        return page;
    }

    // City lookup: Search by name and select using full location details.
    @Given("I have selected the city {string}")
    public void selectCityFromSearch(String city) {
        page().openSearch();
        page().replaceSearch(city.split(",", 2)[0].strip());
        page().awaitSuggestion(city);
        selectCity(city);
        selectedCity(city);
    }

    @When("I select the city suggestion {string}")
    public void selectCity(String city) {
        page().awaitSuggestion(city);
        page().selectCity(city);
    }

    @Then("the selected city should be {string}")
    public void selectedCity(String city) {
        page().awaitSelectedCity(city);
        Assert.assertEquals(CitySearchPage.normalize(page().selectedCity()),
                CitySearchPage.normalize(city));
    }

    @Then("the city suggestions should be dismissed")
    public void suggestionsDismissed() {
        page().awaitSuggestionsDismissed();
    }

    // Dataset assumption: Log assumed data; later steps verify actual suggestions.
    @Given("both Paris locations are available in the search dataset")
    public void parisDataset() {
        LOG.info("Dataset assumption: Paris, France and Paris, Texas; verified in suggestion step");
    }

    // Table validation: Compare expected city identities from the Gherkin table.
    @Then("the suggestions should include the following distinct cities:")
    public void distinctCities(DataTable table) {
        page().awaitSearchCompletion(page().searchText());
        List<CitySuggestion> suggestions = page().visibleSuggestions();
        for (Map<String, String> row : table.asMaps(String.class, String.class)) {
            CitySuggestion expected = new CitySuggestion(row.get("city"),
                    row.get("region") == null ? "" : row.get("region"), row.get("country"));
            Assert.assertTrue(suggestions.stream().anyMatch(item -> item.matches(expected.label())),
                    "Missing distinct city: " + expected.label());
        }
    }

    @Given("the search dataset returns scrollable suggestions for {string}")
    public void scrollableDataset(String query) {
        LOG.info("Dataset assumption: scrollable suggestions for {}; verified by scrolling", query);
    }

    // Initial viewport: Save visible suggestions for comparison after scrolling.
    @Then("matching city suggestions should be displayed")
    public void matchingSuggestions() {
        String query = page().searchText();
        page().awaitSearchCompletion(query);
        initialSuggestions = page().visibleSuggestions();
        Assert.assertTrue(initialSuggestions.size() > 1, "Expected multiple suggestions");
        Assert.assertTrue(initialSuggestions.stream().allMatch(city ->
                CitySearchPage.normalize(city.city()).contains(CitySearchPage.normalize(query))),
                "Suggestions did not match the search input");
    }

    @When("I scroll through the city suggestions")
    public void scrollSuggestions() {
        chosen = page().scrollToNewSuggestion();
    }

    @Then("additional city suggestions should become visible")
    public void additionalSuggestions() {
        Assert.assertNotNull(chosen, "No new suggestion became visible");
        Assert.assertFalse(initialSuggestions.contains(chosen), "Suggestion was already visible");
        Assert.assertTrue(CitySearchPage.normalize(chosen.city())
                        .contains(CitySearchPage.normalize(page().searchText())),
                "New suggestion does not match query");
    }

    // Selected suggestion: Reuse the newly observed city's complete location label.
    @When("I select a newly visible city suggestion")
    public void selectNewSuggestion() {
        page().selectCity(chosen.label());
    }

    @Then("the selected city should match the chosen suggestion")
    public void selectedNewSuggestion() {
        selectedCity(chosen.label());
    }

    @Then("activity ranking results for the chosen city should be displayed")
    public void resultsForChosenCity() {
        new ActivityRankingPage().awaitResults(chosen.label());
    }
}
