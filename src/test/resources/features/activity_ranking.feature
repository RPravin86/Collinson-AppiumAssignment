@ranking @regression
Feature: Activity Ranking

  Background:
    Given the city search screen is displayed
    And the city search field is empty

  @TC018 @TC019 @TC020 @TC021 @TC027 @TC042 @smoke
  Scenario: Verify the seven-day forecast and date sequence
    Given I have selected the city "London, UK"
    And the activity ranking results for "London, UK" are displayed
    Then the first forecast day should be accessible
    When I scroll through the activity ranking results to the last forecast day
    Then all 7 forecast days should have been accessible
    And each forecast day should have a displayed date
    And exactly 7 distinct forecast dates should be displayed
    And the forecast dates should be consecutive without gaps or duplicates
    And the forecast dates should be displayed in ascending chronological order
    And the forecast should start on the current date in "Europe/London"
    And the last forecast day should display its activity information
    When I scroll back to the first forecast day
    Then the first forecast day and its activity information should still be available

  @TC022 @TC023 @TC026 @smoke
  Scenario: Verify supported activities for each forecast day
    Given I have selected the city "London, UK"
    And the activity ranking results for "London, UK" are displayed
    Then each of the 7 forecast days should include the following activities:
      | activity            |
      | Skiing              |
      | Surfing             |
      | Outdoor Sightseeing |
      | Indoor Sightseeing  |
    And every activity across the 7 forecast days should have a supported activity name
    And each of the 7 forecast days should contain exactly 4 activities
    And activity names should be unique within each forecast day

  @TC024 @TC025 @boundary @smoke
  Scenario: Verify activity ranks and reasoning
    Given I have selected the city "London, UK"
    And the activity ranking results for "London, UK" are displayed
    Then every activity across the 7 forecast days should have a displayed rank
    And each activity rank should be an integer between 1 and 10 inclusive
    And every activity across the 7 forecast days should have non-empty ranking reasoning
    And the reasoning should not contain null or undefined placeholders

  @TC028 @smoke
  Scenario: Replace previous activity ranking results after changing the city
    Given I have selected the city "London, UK"
    And the activity ranking results for "London, UK" are displayed
    And exactly 7 distinct forecast dates should be displayed
    When I access the city search field
    And I replace the search input with "Tokyo"
    Then the city suggestions should include "Tokyo"
    When I select the city suggestion "Tokyo, Japan"
    Then the selected city should be "Tokyo, Japan"
    And the activity ranking results for "Tokyo, Japan" should be displayed
    And exactly 7 distinct forecast dates should be displayed
    And the previous city's ranking sections should not be retained or appended
