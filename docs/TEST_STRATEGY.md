# Test Strategy

## 1. Objective

Validate city autocomplete, city selection and seven-day activity ranking behaviour on Android and iOS. Demonstrate a maintainable mobile UI automation approach using documented assumptions because application builds are unavailable.

## 2. Functional Requirements

| ID | Requirement |
|---|---|
| FR01 | Search for a city or town using text input |
| FR02 | Display dynamic autocomplete suggestions |
| FR03 | Select a city from suggestions |
| FR04 | Retrieve activity rankings after selection |
| FR05 | Integrate with Open-Meteo (future scope) |
| FR06 | Display a seven-day forecast |
| FR07 | Display forecast date |
| FR08 | Display activity name |
| FR09 | Display rank between 1 and 10 |
| FR10 | Display ranking reasoning |
| FR11 | Include Skiing |
| FR12 | Include Surfing |
| FR13 | Include Outdoor Sightseeing |
| FR14 | Include Indoor Sightseeing |

## 3. Automation Requirements

| ID | Requirement |
|---|---|
| AR01 | Gherkin scenarios |
| AR02 | Android automation |
| AR03 | iOS automation |
| AR04 | Alignment with documented tests |
| AR05 | Setup and teardown |
| AR06 | Meaningful assertions |
| AR07 | Necessary code comments |
| AR08 | Locator strategy |
| AR09 | Asynchronous UI handling |
| AR10 | Manual test cases |
| AR11 | Preconditions, test steps and expected results |
| AR12 | Edge cases |

## 4. Scope

- City search, dynamic autocomplete, selection and result updates.
- Seven-day forecast structure, activity names, rank range and reasoning presence.
- Network and error handling, mobile usability and app lifecycle.
- Android and iOS UI automation with shared business scenarios.

Open-Meteo integration, direct API validation, mocking and ranking formula correctness are outside current scope.

## 5. Test Design

| Approach | Coverage |
|---|---|
| Functional | Valid search, city selection and ranking results |
| Boundary | Minimum search length, dates and rank range |
| Negative testing | Unknown cities and invalid search input (TC006 and TC010) |
| Edge cases | Duplicate city names, accents, spaces, rapid input changes and time zones |
| Mobile usability | Keyboard, scrolling and platform navigation |
| Network and recovery | Loading, connectivity loss, retry, delayed and empty results |
| App lifecycle | Background, foreground and relaunch |

## 6. Test Coverage

| Group | Original Conditions | Standalone Cases | Planned Automation | Demo | Deferred | Manual Only |
|---|---:|---:|---:|---:|---:|---:|---:|
| City Search and Autocomplete | 12 | 12 | 11 | 6 | 5 | 1 |
| City Selection | 5 | 5 | 4 | 3 | 1 | 1 |
| Activity Ranking | 12 | 12 | 12 | 11 | 1 | 0 |
| Network and Error Handling | 8 | 6 | 0 | 0 | 0 | 6 |
| Mobile Usability and App Lifecycle | 8 | 6 | 3 | 3 | 0 | 3 |
| Total | 45 | 41 | 30 | 23 | 7 | 11 |

Combined conditions retain their original IDs in the traceability matrix. All standalone cases have manual scripts.

The time-limited demo prioritizes end-to-end flows, data-driven testing, synchronization, scrolling, cross-platform interaction, date/time handling and collection validation. Related forecast assertions run within shared scenarios. The demo contains 14 scenario definitions and 23 planned executions per platform.

Deferred automation candidates: TC005, TC007, TC008, TC009, TC012, TC015 and TC029. They remain part of the automation plan and manual suite, not implemented demo coverage.

## 7. Automation Approach

- Java 17, Appium, Cucumber, TestNG and Maven.
- Four feature files with scenario outlines and test case ID tags as appropriate.
- Shared Page Objects with platform-specific locators and reusable utilities.
- Explicit waits for asynchronous UI updates.
- Step-level assertions, failure screenshots, Cucumber reporting and Log4j2 logs.

## 8. Execution Strategy

- Run the selected scenarios on Android, iOS or both.
- Support sequential and mixed-platform parallel execution within a Maven invocation.
- Allocate one active session per device with independent driver references and session-specific ports.
- Start framework-managed local Appium servers at suite level; use remote server endpoints without stopping their processes.
- Establish a clean scenario state and release drivers, devices and owned server resources even after failures.

## 9. Test Data

Use documented city inputs, duplicate locations, accented names and invalid values. Forecast date checks use the selected city's local time zone. Controlled response timing and empty datasets require appropriate environment support.

## 10. Risks

| Risk | Mitigation |
|---|---|
| No build or confirmed locators | Document assumptions and use provisional locators |
| Dynamic search and weather data | Verify observable results and structural constraints, not fixed scores |
| Asynchronous responses | Explicit waits and latest-result checks |
| Platform differences | Platform-aware interactions and device configuration |
| Unavailable controlled failures | Record prerequisites and retain manual cases |

## 11. Entry Criteria

- Approved requirements, assumptions, test cases and automation design.
- For runtime execution: application build or installed identifiers, configured devices, app server and test data.

## 12. Exit Criteria

- Test designs cover the planned 45 conditions and traceability is complete.
- Demo automation is implemented and locally reviewed.
- When a build is available, execute applicable scenarios, review failures and document remaining limitations.

## 13. Execution Limitations

No application build is available. UI behaviour and ranking retrieval are verified indirectly from the UI when execution is possible. Test design coverage is not an execution result. Direct API, Open-Meteo and controlled service validation remain future scope.
