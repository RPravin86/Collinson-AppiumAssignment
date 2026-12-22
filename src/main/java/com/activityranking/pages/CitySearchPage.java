package com.activityranking.pages;

import com.activityranking.enums.Direction;
import com.activityranking.enums.Platform;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Locale;

public final class CitySearchPage extends BasePage {

    // Assumed locators: Use provisional Android resource IDs and iOS accessibility IDs.
    private final By searchField = locator("city_search_input", "citySearchInput");
    private final By searchEntry = locator("city_search_button", "citySearchButton");
    private final By suggestions = locator("city_suggestions", "citySuggestions");
    private final By suggestionRow = locator("city_suggestion", "citySuggestion");
    private final By cityName = locator("suggestion_city", "suggestionCity");
    private final By region = locator("suggestion_region", "suggestionRegion");
    private final By country = locator("suggestion_country", "suggestionCountry");
    private final By loading = locator("search_loading", "searchLoading");
    private final By completedQuery = locator("search_completed_query", "searchCompletedQuery");
    private final By noResults = locator("search_no_results", "searchNoResults");
    private final By selectedCity = locator("selected_city", "selectedCity");

    public record CitySuggestion(String city, String region, String country) {
        // City identity: Combine location fields to distinguish identical city names.
        public String label() {
            return String.join(", ", List.of(city, region, country).stream()
                    .filter(value -> !value.isBlank()).toList());
        }

        // City matching: Support simple names and fully qualified locations.
        public boolean matches(String expected) {
            return normalize(expected).equals(normalize(city))
                    || normalize(expected).equals(normalize(label()));
        }
    }

    // Search navigation: Handle initial search and navigation from ranking results.
    public void openSearch() {
        wait.until(ignored -> wait.isVisible(searchField) || wait.isVisible(searchEntry));
        if (!wait.isVisible(searchField)) {
            actions.tap(searchEntry);
        }
        waitForSearchScreen();
    }

    public void waitForSearchScreen() {
        wait.clickable(searchField);
    }

    public void focusSearch() {
        actions.tap(searchField);
    }

    public void replaceSearch(String query) {
        actions.replaceText(searchField, query);
    }

    public String searchText() {
        WebElement field = wait.visible(searchField);
        String value = field.getAttribute(platform == Platform.ANDROID ? "text" : "value");
        if (value == null) {
            return "";
        }
        // iOS placeholder: Treat placeholder text as an empty search field.
        if (platform == Platform.IOS && value.equals(field.getAttribute("placeholderValue"))) {
            return "";
        }
        return value;
    }

    public void clearSearch() {
        actions.clear(searchField);
        wait.until(ignored -> searchText().isEmpty());
    }

    public List<CitySuggestion> visibleSuggestions() {
        return wait.visibleElements(suggestionRow).stream().map(this::readCity).toList();
    }

    public void awaitSearchCompletion(String query) {
        // Search completion: Assume the indicator identifies the processed query.
        wait.until(ignored -> !wait.isVisible(loading)
                && driver.findElements(completedQuery).stream()
                .anyMatch(element -> query.equals(element.getText())));
    }

    // Suggestion wait: Wait for query completion before checking expected suggestions.
    public void awaitSuggestion(String expected) {
        awaitSearchCompletion(searchText());
        wait.until(ignored -> visibleSuggestions().stream().anyMatch(city -> city.matches(expected)));
    }

    public void awaitNoSuggestions(String processedQuery) {
        awaitSearchCompletion(processedQuery);
        wait.until(ignored -> visibleSuggestions().isEmpty());
    }

    public boolean hasSelectableSuggestions() {
        return wait.visibleElements(suggestionRow).stream().anyMatch(WebElement::isEnabled);
    }

    // Negative wait: Wait for processing before checking absent or disabled suggestions.
    public void awaitNoSelectableSuggestions(String processedQuery) {
        awaitSearchCompletion(processedQuery);
        wait.until(ignored -> !hasSelectableSuggestions());
    }

    public boolean isNoResultsState() {
        return wait.isVisible(noResults);
    }

    public boolean isSearchUsable() {
        return wait.visible(searchField).isEnabled();
    }

    public String selectedCity() {
        return actions.text(selectedCity);
    }

    public void awaitSelectedCity(String expected) {
        wait.until(ignored -> wait.isVisible(selectedCity)
                && normalize(selectedCity()).equals(normalize(expected)));
    }

    public void awaitSuggestionsDismissed() {
        wait.invisible(suggestions);
        wait.invisible(suggestionRow);
    }

    // Suggestion scrolling: Compare visible rows before and after scrolling.
    public CitySuggestion scrollToNewSuggestion() {
        List<CitySuggestion> before = visibleSuggestions();
        gestures.swipe(wait.visible(suggestions), Direction.UP);
        return wait.until(ignored -> visibleSuggestions().stream()
                .filter(city -> !before.contains(city)).findFirst().orElse(null));
    }

    // City selection: Select an enabled row matching the expected location.
    public void selectCity(String expected) {
        WebElement row = wait.until(ignored -> wait.visibleElements(suggestionRow).stream()
                .filter(element -> readCity(element).matches(expected) && element.isEnabled())
                .findFirst().orElse(null));
        row.click();
    }

    public boolean isKeyboardShown() {
        return keyboard.isShown();
    }

    public void awaitKeyboard(boolean shown) {
        keyboard.waitForVisibility(shown);
    }

    public void dismissKeyboard() {
        keyboard.dismiss();
    }

    private CitySuggestion readCity(WebElement row) {
        return new CitySuggestion(childText(row, cityName), childText(row, region),
                childText(row, country));
    }

    // City normalization: Standardize casing, spacing and country abbreviations.
    public static String normalize(String city) {
        return city.strip().toLowerCase(Locale.ROOT)
                .replaceAll(",\\s*uk$", ", united kingdom")
                .replaceAll(",\\s*usa$", ", united states")
                .replaceAll("\\s*,\\s*", ", ");
    }
}
