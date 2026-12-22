@autocomplete @regression
Feature: City Search and Autocomplete

  Background:
    Given the city search screen is displayed
    And the city search field is empty

  Scenario Outline: Search for a city using a partial or complete name
    When I enter "<query>" in the city search field
    Then the city suggestions should include "<city>"

    @TC001 @smoke
    Examples: Partial city names
      | query | city   |
      | Lon   | London |
      | Pun   | Pune   |
      | Tok   | Tokyo  |

    @TC002
    Examples: Complete city names
      | query  | city   |
      | London | London |
      | Pune   | Pune   |
      | Tokyo  | Tokyo  |

  @TC003 @boundary
  Scenario Outline: Verify the minimum search character requirement
    When I enter "<query>" in the city search field
    Then no city suggestions should be displayed
    When I replace the search input with "Lon"
    Then the city suggestions should include "London"

    Examples:
      | query |
      |       |
      | L     |
      | Lo    |

  @TC004 @smoke
  Scenario: Update autocomplete suggestions when the search input changes
    When I enter "Lon" in the city search field
    Then the city suggestions should include "London"
    When I replace the search input with "Tok"
    Then the city search field should contain "Tok"
    And the city suggestions should include "Tokyo"
    And the city suggestions should not include "London"

  @negative
  Scenario Outline: Search using unknown or invalid city input
    When I attempt to enter "<query>" in the city search field
    Then no selectable city suggestions should be displayed
    And the search should display "<expected outcome>"
    And the city search screen should remain usable

    @TC006
    Examples: Unknown city
      | query   | expected outcome             |
      | zzzxxyy | an empty or no-results state |

    @TC010
    Examples: Invalid city input
      | query | expected outcome          |
      | 12345 | no selectable suggestions |
      | @#$%  | no selectable suggestions |
