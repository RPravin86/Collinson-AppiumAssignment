@city_selection @regression
Feature: City Selection

  Background:
    Given the city search screen is displayed
    And the city search field is empty

  @TC013 @TC031 @smoke
  Scenario: Select a valid city and view activity rankings
    When I enter "Lon" in the city search field
    Then the city suggestions should include "London"
    When I select the city suggestion "London, UK"
    Then the selected city should be "London, UK"
    And the city suggestions should be dismissed
    And the activity ranking results for "London, UK" should be displayed

  @TC014
  Scenario: Select the intended city from cities with identical names
    Given both Paris locations are available in the search dataset
    When I enter "Paris" in the city search field
    Then the suggestions should include the following distinct cities:
      | city  | region | country       |
      | Paris |        | France        |
      | Paris | Texas  | United States |
    When I select the city suggestion "Paris, Texas, USA"
    Then the selected city should be "Paris, Texas, USA"

  @TC016 @TC042
  Scenario: Select a city suggestion outside the visible area
    Given the search dataset returns scrollable suggestions for "San"
    When I enter "San" in the city search field
    Then matching city suggestions should be displayed
    When I scroll through the city suggestions
    Then additional city suggestions should become visible
    When I select a newly visible city suggestion
    Then the selected city should match the chosen suggestion
    And activity ranking results for the chosen city should be displayed
