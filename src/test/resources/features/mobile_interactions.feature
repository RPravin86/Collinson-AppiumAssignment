@mobile_interactions @regression
Feature: Mobile Usability and App Interactions

  Background:
    Given the city search screen is displayed
    And the city search field is empty

  @TC039
  Scenario: Dismiss the keyboard without losing search input
    When I tap the city search field
    Then the native keyboard should be displayed
    When I enter "London" in the city search field
    Then the city suggestions should include "London"
    When I dismiss the native keyboard
    Then the native keyboard should be dismissed
    And the city search field should contain "London"
    And the city search screen should remain usable

  @TC040 @TC038 @smoke
  Scenario: Select a city while the keyboard is visible
    When I tap the city search field
    Then the native keyboard should be displayed
    When I enter "Lon" in the city search field
    Then the city suggestions should include "London"
    And the native keyboard should be displayed
    When I select the city suggestion "London, UK"
    Then the selected city should be "London, UK"
    And the native keyboard should be dismissed
    And the activity ranking results for "London, UK" should be displayed

  @TC044
  Scenario: Perform repeated city searches within the same session
    Given I have selected the city "London, UK"
    And the activity ranking results for "London, UK" are displayed

    When I access the city search field
    And I replace the search input with "Pune"
    Then the city suggestions should include "Pune"
    When I select the city suggestion "Pune, India"
    Then the selected city should be "Pune, India"
    And the activity ranking results for "Pune, India" should be displayed
    And the previous city's ranking sections should not be retained or appended

    When I access the city search field
    And I replace the search input with "Tokyo"
    Then the city suggestions should include "Tokyo"
    When I select the city suggestion "Tokyo, Japan"
    Then the selected city should be "Tokyo, Japan"
    And the activity ranking results for "Tokyo, Japan" should be displayed
    And the previous city's ranking sections should not be retained or appended

    When I access the city search field
    And I replace the search input with "London"
    Then the city suggestions should include "London"
    When I select the city suggestion "London, UK"
    Then the selected city should be "London, UK"
    And the activity ranking results for "London, UK" should be displayed
    And the previous city's ranking sections should not be retained or appended
