# Assumptions

No Android or iOS application build has been provided. The following assumptions support the test design and framework implementation.

## Common Application Assumptions

1. The application supports Android and iOS.
2. The city search screen is assumed to be the initial screen and is accessible after launch.
3. Authentication is not required.
4. Application identifiers, driver capabilities, device identifiers and session-specific ports are configurable.
5. Stable accessibility IDs or platform-specific locators are available.
6. Internet connectivity is required for normal search and ranking retrieval.

## 1. City Search and Autocomplete

7. Autocomplete suggestions are returned after entering at least three characters.
8. Search is case-insensitive, supports accented characters and trims leading and trailing spaces.
9. Autocomplete suggestions are updated asynchronously.
10. Location details distinguish cities with identical names.
11. Clearing search input removes existing suggestions.
12. Unknown cities display a no-results state; invalid input produces no selectable suggestions.
13. The latest search input takes precedence over earlier responses.

## 2. City Selection

14. Selecting a suggestion populates the selected city information and initiates activity ranking retrieval.
15. Selecting another city replaces the previous city and its ranking results.

## 3. Activity Ranking

16. The forecast starts on the current calendar date in the selected city's time zone.
17. The forecast covers seven consecutive dates.
18. Skiing, Surfing, Outdoor Sightseeing and Indoor Sightseeing are displayed for each date.
19. Each activity rank is an integer between 1 and 10 inclusive.
20. Equal ranks are allowed.
21. Each activity has non-empty ranking reasoning.
22. Forecast dates appear in chronological order.
23. The ranking formula and ranking direction are unspecified; exact score calculation is outside scope.

## 4. Network and Error Handling

24. Loading feedback is available while results are being retrieved, including during delayed responses.
25. Meaningful feedback is displayed when network operations fail or connectivity is interrupted.
26. Failed operations can be retried through a supported retry action or by repeating the operation.
27. An empty-data state is displayed when no ranking data is available.
28. Observable UI conditions are available for synchronization; outdated search responses do not replace newer suggestions.

## 5. Mobile Usability and App Lifecycle

29. The native keyboard appears when the search field is focused and can be dismissed on both platforms. City suggestions remain selectable while it is visible, and selecting a suggestion dismisses it.
30. City suggestions and forecast information are accessible through vertical scrolling when the content extends beyond the visible area.
31. Platform-specific interactions, including supported back navigation, are handled within the framework; navigation does not leave the application in an unusable state.
32. Repeated city searches within the same session remain functional without stale city information or accumulated forecast sections.
33. After moving the application to the background and returning to the foreground, the selected city and ranking results are retained or restored correctly and the application remains usable.
34. The application can be terminated and relaunched successfully, and city search remains functional. Persistence of previously selected cities across relaunches is not assumed.

## 6. Framework and Execution

35. Locators are provisional; screen structure and navigation may require adjustment after application inspection.
36. Page Objects contain functional interaction methods using assumed locators.
37. Android package and activity names and iOS bundle identifiers are placeholders.
38. Device execution requires a testable application build or installed application.
39. Real devices, emulators or simulators are prepared before execution.
40. Local and remote Appium server modes are supported by the design.
41. Node.js, Appium and the relevant platform drivers are installed on the server host.
42. Application installation and launch are controlled through capabilities and session configuration.
43. Application readiness is verified before test actions.
44. Each scenario begins with an independent application state.
45. Sequential and parallel execution are configurable.
46. Only one active session is allocated to each device.
47. Android, iOS or both platforms can be selected within one Maven execution.
48. Framework-managed Appium services are shared at suite level and stopped after execution; remote servers are externally managed.

## 7. Validation Constraints

- Confirm locators, application identifiers, screen navigation, language, suggestion limits, date formats and time-zone behaviour once builds are available.
- Controlled failures, delayed and empty responses require suitable test-environment support.
- Direct Open-Meteo and API validation are outside current scope.
- End-to-end execution remains pending until an application build is supplied.
