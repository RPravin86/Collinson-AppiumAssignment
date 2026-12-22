# Traceability Matrix

## 1. Functional Requirement Traceability

| ID | Requirement | Associated Test Cases | Verification Approach |
|---|---|---|---|
| FR01 | City or town text input | TC001–TC003, TC005–TC012, TC033, TC039, TC040, TC044, TC045 | Manual + UI automation |
| FR02 | Dynamic autocomplete suggestions | TC001–TC012, TC032, TC033, TC039, TC040, TC044 | Manual + UI automation |
| FR03 | City selection | TC013–TC017, TC028, TC040, TC044, TC045 | Manual + UI automation |
| FR04 | Retrieve rankings after selection | TC013, TC015, TC028, TC030, TC034, TC035, TC037, TC044 | Indirect UI verification |
| FR05 | Open-Meteo integration | — | Future scope |
| FR06 | Seven-day forecast | TC018–TC021, TC027–TC030, TC034, TC035, TC037, TC043 | Manual + UI automation |
| FR07 | Forecast date | TC018–TC021, TC029 | Manual + UI automation |
| FR08 | Activity name | TC022, TC023, TC026 | Manual + UI automation |
| FR09 | Rank between 1 and 10 | TC024 | Manual + UI automation |
| FR10 | Ranking reasoning | TC025 | Manual + UI automation |
| FR11 | Skiing | TC022, TC023 | Manual + UI automation |
| FR12 | Surfing | TC022, TC023 | Manual + UI automation |
| FR13 | Outdoor Sightseeing | TC022, TC023 | Manual + UI automation |
| FR14 | Indoor Sightseeing | TC022, TC023 | Manual + UI automation |

## 2. Assignment Requirement Traceability

| ID | Requirement | Planned Implementation |
|---|---|---|
| AR01 | Gherkin scenarios | Four Cucumber feature files |
| AR02 | Android automation | Appium with UiAutomator2 |
| AR03 | iOS automation | Appium with XCUITest |
| AR04 | Alignment with documented tests | Test case ID tags and traceability matrix |
| AR05 | Setup and teardown | Hooks, DriverManager, DeviceManager, AppiumServerManager |
| AR06 | Meaningful assertions | Step definitions |
| AR07 | Necessary comments | Concise comments for non-obvious decisions |
| AR08 | Locator strategy | Platform-specific locators within Page Objects |
| AR09 | Asynchronous UI handling | WaitUtils, Page Objects and explicit waits |
| AR10 | Manual test cases | [Manual test cases](MANUAL_TEST_CASES.md) |
| AR11 | Preconditions, steps and expected results | [Manual test cases](MANUAL_TEST_CASES.md) |
| AR12 | Edge cases | Boundary, negative and edge case tests |

## 3. Feature File Traceability

| Feature File | Planned Standalone Candidates | Demo Candidates | Deferred Candidates | Additional Demo Condition IDs |
|---|---|---|---|---|
| city_autocomplete.feature | TC001–TC010, TC012 | TC001–TC004, TC006, TC010 | TC005, TC007–TC009, TC012 | — |
| city_selection.feature | TC013–TC016 | TC013, TC014, TC016 | TC015 | TC031, TC042 |
| activity_ranking.feature | TC018–TC029 | TC018–TC028 | TC029 | TC042 |
| mobile_interactions.feature | TC039, TC040, TC044 | TC039, TC040, TC044 | — | TC038 |

| Feature File | Planned Candidates | Demo Candidates | Deferred | Demo Definitions | Executions per Platform |
|---|---:|---:|---:|---:|---:|
| city_autocomplete.feature | 11 | 6 | 5 | 4 | 13 |
| city_selection.feature | 4 | 3 | 1 | 3 | 3 |
| activity_ranking.feature | 12 | 11 | 1 | 4 | 4 |
| mobile_interactions.feature | 3 | 3 | 0 | 3 | 3 |
| Total | 30 | 23 | 7 | 14 | 23 |

The grouped ranking scenarios retain all original condition tags they verify. Counts distinguish planned automation candidates, demo scenario definitions and Scenario Outline executions.

| Manual-Only Group | Test Case IDs | Count |
|---|---|---:|
| City Search and Autocomplete | TC011 | 1 |
| City Selection | TC017 | 1 |
| Network and Error Handling | TC030, TC032, TC033, TC034, TC035, TC037 | 6 |
| Mobile Usability and App Lifecycle | TC041, TC043, TC045 | 3 |
| Total | | 11 |

## 4. Consolidated Condition Traceability

| Original Condition ID | Condition | Covered Under | Coverage |
|---|---|---|---|
| TC031 | Synchronization after city selection | TC013 | Automated + Manual |
| TC036 | Delayed response | TC030 | Manual |
| TC038 | Keyboard appearance | TC040 | Automated + Manual |
| TC042 | Vertical scrolling | TC016, TC027 | Automated + Manual |

Original automated condition IDs covered by the demo remain available as tags. TC042 applies to scrolling in two application areas.

## 5. Cucumber Tag Traceability

| Tag | Purpose |
|---|---|
| @smoke | Critical business flows |
| @regression | Regression coverage |
| @android | Android-specific scenarios |
| @ios | iOS-specific scenarios |
| @negative | Negative scenarios |
| @boundary | Boundary conditions |
| @autocomplete | City search and autocomplete |
| @ranking | Activity ranking |
| @city_selection | City selection |
| @mobile_interactions | Mobile-specific interactions |
| @TCxxx | Original test condition ID |

Common scenarios execute on both selected platforms without duplicating feature files.

## 6. Coverage Summary

| Category | Original Conditions | Standalone Cases |
|---|---:|---:|
| Planned Automated + Manual | 33 | 30 |
| Manual Only | 12 | 11 |
| Total | 45 | 41 |

| Planned Automation Breakdown | Original Conditions | Standalone Cases |
|---|---:|---:|
| Demo coverage | 26 | 23 |
| Deferred automation | 7 | 7 |
| Total | 33 | 30 |

FR05 is deferred. FR04 is verified indirectly through UI behaviour. Thirteen of fourteen functional requirements have current test design coverage. All twelve assignment requirements are mapped. Demo automation is implemented and dry-run verified. Actual application execution remains pending.
