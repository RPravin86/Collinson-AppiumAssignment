# Manual Test Cases

45 original conditions; 41 standalone test cases (30 automation candidates, 11 manual only). All cases cover Android and iOS. Expected behaviour is based on documented assumptions; no application build was supplied.

Coverage indicates the planned automation classification, not implementation status. Demo coverage is limited to 23 automation candidates; TC005, TC007, TC008, TC009, TC012, TC015 and TC029 are deferred from the demo. All 41 manual scripts remain in scope.

Priority: P0 – Critical; P1 – High; P2 – Medium.

## 1. City Search and Autocomplete

### Common Preconditions

1. Application is installed on an Android or iOS device.
2. Internet connectivity is available.
3. Application is launched and the city search screen is accessible.
4. City search field is empty before each test case or test data iteration.
5. Required city data is available through the configured search service.

### Test Cases

| Test Case ID | Requirement ID | Test Case Name | Priority | Testing Type | Test Data | Test Steps | Expected Results | Platform | Coverage |
|:---|:---|:---|:---:|:---|:---|:---|:---|:---:|:---|
| TC001 | FR01<br>FR02 | Verify autocomplete using a partial city name | P0 | Functional | Lon<br>Pun<br>Tok | 1. Tap the city search field.<br>2. Enter Lon.<br>3. Clear the field and enter Pun.<br>4. Clear the field and enter Tok. | 1. Search field is active and keyboard is displayed.<br>2. Suggestions include London.<br>3. Suggestions are updated and include Pune.<br>4. Suggestions are updated and include Tokyo. | Android<br>iOS | Automated + Manual |
| TC002 | FR01<br>FR02 | Verify autocomplete using a complete city name | P1 | Functional | London<br>Pune<br>Tokyo | 1. Tap the city search field.<br>2. Enter London.<br>3. Clear the field and enter Pune.<br>4. Clear the field and enter Tokyo. | 1. Search field is active.<br>2. Suggestions include London.<br>3. Suggestions are updated and include Pune.<br>4. Suggestions are updated and include Tokyo. | Android<br>iOS | Automated + Manual |
| TC003 | FR01<br>FR02 | Verify minimum search character requirement | P1 | Boundary | Empty input<br>L<br>Lo<br>Lon | 1. Observe the empty search field.<br>2. Enter L.<br>3. Enter Lo.<br>4. Enter Lon. | 1. No search suggestions are displayed.<br>2. No search suggestions are displayed.<br>3. No search suggestions are displayed.<br>4. Matching suggestions are displayed, including London. | Android<br>iOS | Automated + Manual |
| TC004 | FR02 | Verify dynamic suggestion updates | P0 | Functional | Lon<br>Tok | 1. Enter Lon and wait for suggestions.<br>2. Replace the input with Tok.<br>3. Wait for the updated suggestions. | 1. Suggestions include London.<br>2. Search field displays Tok.<br>3. Suggestions include Tokyo and previous London suggestions are removed. | Android<br>iOS | Automated + Manual |
| TC005 | FR01<br>FR02 | Verify case-insensitive city search | P1 | Functional | LONDON<br>london<br>LoNdOn | 1. Enter LONDON.<br>2. Clear the field and enter london.<br>3. Clear the field and enter LoNdOn. | 1. Suggestions include London.<br>2. Suggestions include London irrespective of lowercase input.<br>3. Suggestions include London irrespective of mixed-case input. | Android<br>iOS | Automated + Manual |
| TC006 | FR01<br>FR02 | Verify search using an unknown city name | P1 | Negative | zzzxxyy | 1. Tap the city search field.<br>2. Enter zzzxxyy.<br>3. Observe the autocomplete area after search completion. | 1. Search field is active.<br>2. No matching city suggestions are returned.<br>3. An empty or no-results state is displayed without an application crash. | Android<br>iOS | Automated + Manual |
| TC007 | FR01<br>FR02 | Verify clearing the city search field | P1 | Functional | Lon | 1. Enter Lon.<br>2. Wait for matching suggestions.<br>3. Clear the search field. | 1. Search field displays Lon.<br>2. Suggestions include London.<br>3. Search field is empty and previous suggestions are removed. | Android<br>iOS | Automated + Manual |
| TC008 | FR01<br>FR02 | Verify suggestions for cities with identical names | P1 | Edge Case | Paris<br>Paris, France<br>Paris, Texas, USA | **Precondition:** Both Paris locations must be available within the returned suggestion set.<br>1. Enter Paris.<br>2. Wait for matching suggestions.<br>3. Inspect the available Paris entries. | 1. Search field displays Paris.<br>2. Multiple matching entries are available for the configured dataset.<br>3. Cities are distinguishable using available regional or country information. | Android<br>iOS | Automated + Manual |
| TC009 | FR01<br>FR02 | Verify city search with accented characters | P2 | Edge Case | Zürich<br>München | 1. Enter Zürich.<br>2. Observe the matching suggestions.<br>3. Clear the field and enter München.<br>4. Observe the matching suggestions. | 1. Accented input is accepted.<br>2. Suggestions include Zürich or its localized equivalent.<br>3. Accented input is accepted.<br>4. Suggestions include München or its localized equivalent. | Android<br>iOS | Automated + Manual |
| TC010 | FR01<br>FR02 | Verify search using numeric and special characters | P2 | Negative | 12345<br>@#$% | 1. Enter 12345.<br>2. Observe the autocomplete area after input handling completes.<br>3. Clear the field and enter @#$%.<br>4. Observe the autocomplete area after input handling completes. | 1. Numeric input is accepted safely or rejected by input validation.<br>2. No selectable city suggestions are displayed.<br>3. Special characters are accepted safely or rejected by input validation.<br>4. No selectable city suggestions are displayed and the application remains responsive. | Android<br>iOS | Automated + Manual |
| TC011 | FR01<br>FR02 | Verify rapid search input changes | P1 | Edge Case | Lon<br>Par<br>Tok | 1. Enter Lon.<br>2. Quickly replace the input with Par.<br>3. Immediately replace the input with Tok.<br>4. Wait for suggestions to settle. | 1. Search input is accepted.<br>2. Application remains responsive.<br>3. Latest search input is accepted.<br>4. Final suggestions correspond to Tok rather than previous search inputs. | Android<br>iOS | Manual Only |
| TC012 | FR01<br>FR02 | Verify city search with leading and trailing spaces | P2 | Edge Case | "&nbsp;&nbsp;London"<br>"London&nbsp;&nbsp;"<br>"&nbsp;&nbsp;London&nbsp;&nbsp;" | 1. Enter London with leading spaces.<br>2. Clear the field and enter London with trailing spaces.<br>3. Clear the field and enter London with leading and trailing spaces. | 1. Suggestions include London.<br>2. Suggestions include London.<br>3. Suggestions include London. | Android<br>iOS | Automated + Manual |

### Notes

- TC003 assumes a minimum of three search characters.
- TC008 depends on available duplicate city names and suggestion limits.
- TC009 permits localized city names.
- TC011 covers rapid input changes; TC032 covers out-of-order responses.
- TC012 assumes leading and trailing spaces are trimmed.

## 2. City Selection

### Common Preconditions

1. Application is installed on an Android or iOS device.
2. Internet connectivity is available.
3. Application is launched and the city search screen is accessible.
4. City search field is empty at the beginning of each test case.
5. Search and activity ranking services are available.

### Test Cases

| Test Case ID | Requirement ID | Test Case Name | Priority | Testing Type | Test Data | Test Steps | Expected Results | Platform | Coverage |
|:---|:---|:---|:---:|:---|:---|:---|:---|:---:|:---|
| TC013<br>Includes TC031 | FR03<br>FR04 | Verify selection of a valid city suggestion | P0 | Functional | Lon<br>London, UK | 1. Enter Lon in the city search field.<br>2. Wait for matching suggestions.<br>3. Select London from the suggestions.<br>4. Wait for activity ranking results. | 1. Search field displays Lon.<br>2. London is displayed in the suggestions.<br>3. London is selected and the suggestion list is dismissed.<br>4. Activity ranking results for the selected city are displayed. | Android<br>iOS | Automated + Manual |
| TC014 | FR03 | Verify selected city information | P0 | Functional | Paris<br>Paris, France<br>Paris, Texas, USA | **Precondition:** Both Paris locations are available in the suggestion list.<br>1. Enter Paris in the city search field.<br>2. Identify Paris, Texas, USA from the suggestions.<br>3. Select the identified city.<br>4. Verify the selected city information. | 1. Matching suggestions for Paris are displayed.<br>2. Paris, Texas is distinguishable from Paris, France.<br>3. The intended city is selected.<br>4. The displayed selected city information corresponds to Paris, Texas, USA. | Android<br>iOS | Automated + Manual |
| TC015 | FR03<br>FR04 | Verify selection of another city after ranking results are displayed | P0 | Functional | London, UK<br>Pune, India | 1. Search for and select London.<br>2. Wait for activity ranking results.<br>3. Access the city search field and search for Pune.<br>4. Select Pune from the suggestions.<br>5. Wait for the activity ranking results. | 1. London is selected.<br>2. Activity ranking results for London are displayed.<br>3. Matching suggestions for Pune are displayed.<br>4. Selected city is updated to Pune.<br>5. Activity ranking results for Pune are displayed. | Android<br>iOS | Automated + Manual |
| TC016<br>Includes TC042 | FR03 | Verify selection of a city suggestion outside the visible area | P2 | Mobile Interaction | San<br>Off-screen matching city | **Precondition:** The search returns enough suggestions to require scrolling.<br>1. Enter San in the city search field.<br>2. Observe the available suggestions.<br>3. Scroll through the suggestion list.<br>4. Select a matching city that was initially outside the visible area.<br>5. Wait for the ranking results. | 1. Search field displays San.<br>2. Multiple matching suggestions are displayed.<br>3. Additional suggestions become visible.<br>4. The intended city is selected successfully.<br>5. Activity ranking results for the selected city are displayed. | Android<br>iOS | Automated + Manual |
| TC017 | FR03 | Verify application behaviour without selecting a city | P1 | Functional | London | **Precondition:** No city has been selected and no ranking results are currently displayed.<br>1. Enter London in the city search field.<br>2. Wait for matching suggestions.<br>3. Do not select any suggestion.<br>4. Dismiss the keyboard without selecting a city.<br>5. Observe the activity ranking area. | 1. Search field displays London.<br>2. Matching city suggestions are displayed.<br>3. No city selection is confirmed.<br>4. Keyboard is dismissed without confirming a city selection.<br>5. No new activity ranking results are displayed. | Android<br>iOS | Manual Only |

### Notes

- TC014 requires distinguishing cities with identical names.
- TC015 verifies selection of another city; TC028 verifies replacement of previous data.
- TC016 requires enough suggestions to scroll.
- Ranking request behaviour is observed indirectly via the UI; direct API checks are outside scope.

## 3. Activity Ranking

### Common Preconditions

1. Application is installed and launched on an Android or iOS device.
2. Internet connectivity is available.
3. City search and activity ranking services are available.
4. A valid city is selected and activity ranking results are loaded, unless specified otherwise.
5. Device date and time are correctly configured.

### Test Cases

| Test Case ID | Requirement ID | Test Case Name | Priority | Testing Type | Test Data | Test Steps | Expected Results | Platform | Coverage |
|:---|:---|:---|:---:|:---|:---|:---|:---|:---:|:---|
| TC018 | FR06<br>FR07 | Verify seven-day activity forecast | P0 | Functional | London, UK<br>7 forecast days | 1. Observe the activity ranking results.<br>2. Inspect all available forecast dates by scrolling if required.<br>3. Count the distinct forecast dates. | 1. Activity ranking results are displayed.<br>2. Each forecast day has a displayed date.<br>3. Exactly seven distinct forecast dates are available. | Android<br>iOS | Automated + Manual |
| TC019 | FR06<br>FR07 | Verify consecutive forecast dates | P0 | Functional | London, UK<br>7 consecutive dates | 1. Collect all displayed forecast dates.<br>2. Compare each date with the preceding date. | 1. Seven forecast dates are available.<br>2. Each subsequent date is exactly one calendar day after the preceding date, without gaps or duplicates. | Android<br>iOS | Automated + Manual |
| TC020 | FR06<br>FR07 | Verify forecast starting date | P1 | Functional | London, UK<br>Current date in London | 1. Determine the current calendar date in the selected city's time zone.<br>2. Observe the first forecast date.<br>3. Compare the displayed date with the expected starting date. | 1. Expected starting date is identified.<br>2. First forecast date is displayed.<br>3. First forecast date matches the current date in the selected city's time zone. | Android<br>iOS | Automated + Manual |
| TC021 | FR06<br>FR07 | Verify chronological ordering of forecast dates | P1 | Functional | London, UK<br>Ascending date order | 1. Inspect forecast dates in their displayed order.<br>2. Compare each date with the preceding date. | 1. Forecast dates are visible.<br>2. Dates are displayed in ascending chronological order. | Android<br>iOS | Automated + Manual |
| TC022 | FR08<br>FR11<br>FR12<br>FR13<br>FR14 | Verify all supported activities are displayed for each forecast day | P0 | Functional | Skiing<br>Surfing<br>Outdoor Sightseeing<br>Indoor Sightseeing | 1. Inspect the activity list for the first forecast day.<br>2. Verify the availability of all four supported activities.<br>3. Repeat the verification for the remaining six forecast days. | 1. Activity list is displayed for the first day.<br>2. All four supported activities are available.<br>3. All four supported activities are available for every forecast day. | Android<br>iOS | Automated + Manual |
| TC023 | FR08<br>FR11<br>FR12<br>FR13<br>FR14 | Verify displayed activity names are valid | P0 | Functional | Skiing<br>Surfing<br>Outdoor Sightseeing<br>Indoor Sightseeing | 1. Inspect each displayed activity name.<br>2. Compare the names against the supported activity list.<br>3. Repeat the verification for all forecast days. | 1. Activity names are displayed.<br>2. Each activity name matches a supported activity.<br>3. No unsupported, blank or undefined activity names are displayed across the seven forecast days. | Android<br>iOS | Automated + Manual |
| TC024 | FR09 | Verify activity ranking values are within the supported range | P0 | Boundary | Minimum rank: 1<br>Maximum rank: 10 | 1. Inspect the rank displayed for each activity.<br>2. Verify the rank is an integer.<br>3. Verify the rank is within the inclusive range of 1 to 10.<br>4. Repeat the verification for all forecast days. | 1. A rank is displayed for each activity.<br>2. Each rank is a valid integer.<br>3. Each rank is between 1 and 10 inclusive.<br>4. All activity ranks satisfy the supported format and range. | Android<br>iOS | Automated + Manual |
| TC025 | FR10 | Verify reasoning is displayed for every activity ranking | P0 | Functional | All four activities<br>All seven days | 1. Inspect the reasoning displayed for each activity.<br>2. Verify the reasoning contains non-empty text.<br>3. Repeat the verification for all forecast days. | 1. Ranking reasoning is available for each activity.<br>2. Reasoning is not blank, null or an undefined placeholder.<br>3. Every activity across the seven forecast days has non-empty reasoning. | Android<br>iOS | Automated + Manual |
| TC026 | FR08 | Verify activities are not duplicated within a forecast day | P1 | Functional | 4 unique activities per day | 1. Inspect all activity names for the first forecast day.<br>2. Count total and distinct activity names.<br>3. Repeat the verification for the remaining forecast days. | 1. Activity names are available.<br>2. Exactly four activities are displayed and each activity name is unique within the day.<br>3. No duplicate activities are displayed within any forecast day. | Android<br>iOS | Automated + Manual |
| TC027<br>Includes TC042 | FR06 | Verify scrolling through seven-day activity ranking results | P1 | Mobile Interaction | First forecast day<br>Seventh forecast day | 1. Observe the first forecast day.<br>2. Scroll down through the ranking results until the final forecast day is reached.<br>3. Inspect the final day's activity information.<br>4. Scroll back to the first forecast day. | 1. First forecast day is accessible.<br>2. All seven forecast days can be accessed through scrolling.<br>3. Final day's activity information is accessible.<br>4. First forecast day can be accessed again without losing the ranking results. | Android<br>iOS | Automated + Manual |
| TC028 | FR03<br>FR04<br>FR06 | Verify previous activity ranking results are replaced after changing the city | P0 | Functional | London, UK<br>Tokyo, Japan | 1. Search for and select London.<br>2. Wait for London ranking results.<br>3. Search for and select Tokyo.<br>4. Wait for the updated results.<br>5. Inspect the selected city information and displayed forecast. | 1. London is selected.<br>2. London's seven-day ranking results are displayed.<br>3. Tokyo is selected.<br>4. Updated ranking results are displayed for Tokyo.<br>5. Only the current city's seven-day results are presented; previous city sections are not retained or appended. | Android<br>iOS | Automated + Manual |
| TC029 | FR06<br>FR07 | Verify forecast dates for cities in different time zones | P1 | Edge Case | Tokyo, Japan<br>New York, USA | **Precondition:** Execute at a time when the selected cities have different local calendar dates to exercise the date boundary.<br>1. Determine the current calendar date in Tokyo and New York.<br>2. Search for and select Tokyo.<br>3. Verify its first forecast date and seven-day date sequence.<br>4. Search for and select New York.<br>5. Verify its first forecast date and seven-day date sequence. | 1. Expected local dates for both cities are identified.<br>2. Tokyo ranking results are displayed.<br>3. Forecast starts on Tokyo's current local date and covers seven consecutive dates.<br>4. New York ranking results are displayed.<br>5. Forecast starts on New York's current local date and covers seven consecutive dates. | Android<br>iOS | Automated + Manual |

### Notes

- TC018–TC021 separately verify date count, continuity, start date and order.
- TC020 and TC029 assume the selected city’s time zone; avoid or account for midnight rollover. TC029 requires different local calendar dates for full boundary coverage.
- TC022–TC026 cover four activities across seven days (28 entries).
- TC024 checks rank format and range; TC025 checks reasoning presence, not its accuracy.
- TC028 does not require the numerical ranks to differ between cities.

## 4. Network and Error Handling

### Common Preconditions

1. Application is installed on an Android or iOS device.
2. Application is launched and the city search screen is accessible.
3. City search and activity ranking services are available under normal network conditions.
4. Network connectivity can be disabled, restored or throttled as required.
5. The application is returned to a clean search state before each test case.

### Test Cases

| Test Case ID | Requirement ID | Test Case Name | Priority | Testing Type | Test Data | Test Steps | Expected Results | Platform | Coverage |
|:---|:---|:---|:---:|:---|:---|:---|:---|:---:|:---|
| TC030<br>Includes TC036 | FR04<br>FR06 | Verify application behaviour during slow network responses | P1 | Network Behaviour | London, UK<br>Throttled network | **Precondition:** Network throttling is available and configured to produce a delayed response.<br>1. Search for London and wait for suggestions.<br>2. Select London.<br>3. Observe the application while the ranking response is pending.<br>4. Wait for the response to complete. | 1. Matching city suggestions are displayed.<br>2. London is selected.<br>3. Loading feedback is displayed and the application remains responsive.<br>4. Loading feedback is dismissed and the seven-day ranking results are displayed. | Android<br>iOS | Manual Only |
| TC032 | FR02 | Verify autocomplete behaviour with outdated responses | P1 | Edge Case | Lon<br>Tok<br>Controlled response delay | **Precondition:** Network conditions or test-environment support allow the earlier search response to arrive after the latest search response.<br>1. Enter Lon under conditions that delay its response.<br>2. Replace the search input with Tok before the earlier response completes.<br>3. Observe the suggestions when the Tok response arrives.<br>4. Observe the suggestion list after the delayed Lon response arrives. | 1. Search input is accepted while the response is pending.<br>2. Search field displays Tok.<br>3. Suggestions correspond to Tok and include Tokyo.<br>4. The delayed response does not overwrite the latest suggestions with London results. | Android<br>iOS | Manual Only |
| TC033 | FR01<br>FR02 | Verify application behaviour without internet connectivity | P1 | Error Handling | London<br>Offline network | 1. Disable Wi-Fi and mobile data.<br>2. Enter London in the city search field.<br>3. Wait for the search operation to complete or time out.<br>4. Restore connectivity and repeat the search. | 1. Device has no internet connectivity.<br>2. Search input is accepted.<br>3. Appropriate connectivity-related feedback is displayed and the application does not crash or remain indefinitely in a loading state.<br>4. Matching city suggestions are displayed after connectivity is restored. | Android<br>iOS | Manual Only |
| TC034 | FR04<br>FR06 | Verify network interruption during activity ranking retrieval | P1 | Error Handling | London, UK<br>Network interruption | **Precondition:** Network conditions allow sufficient time to interrupt an active ranking request.<br>1. Search for London while connected to the internet.<br>2. Select London.<br>3. Disable internet connectivity while ranking results are being retrieved.<br>4. Wait for the operation to complete or time out. | 1. Matching city suggestions are displayed.<br>2. Ranking retrieval is initiated.<br>3. Network connectivity is interrupted during retrieval.<br>4. Appropriate failure feedback is displayed without presenting incomplete results as a successful forecast. The application remains responsive. | Android<br>iOS | Manual Only |
| TC035 | FR04<br>FR06 | Verify retry and recovery after network failure | P1 | Recovery | London, UK<br>Restored connectivity | **Precondition:** A previous activity ranking request has failed because of a network interruption.<br>1. Observe the application after the failed ranking request.<br>2. Restore internet connectivity.<br>3. Use the available retry option or repeat the city selection.<br>4. Wait for the ranking results. | 1. Failure feedback is displayed.<br>2. Internet connectivity is restored.<br>3. A new ranking retrieval is initiated.<br>4. Seven-day ranking results are displayed and previous failure or loading feedback is cleared. | Android<br>iOS | Manual Only |
| TC037 | FR04<br>FR06 | Verify application behaviour when no activity ranking data is available | P2 | Edge Case | Valid city<br>Successful response with empty ranking data | **Precondition:** A known test city or controlled test environment returns an empty ranking dataset.<br>1. Search for the configured city.<br>2. Select the city from the suggestions.<br>3. Wait for activity ranking retrieval to complete.<br>4. Observe the ranking screen. | 1. Matching city suggestions are displayed.<br>2. The intended city is selected.<br>3. The request completes without a network failure.<br>4. An appropriate empty-data state is displayed without misleading ranking information or an application crash. | Android<br>iOS | Manual Only |

### Notes

- TC030 includes delayed response behaviour (TC036).
- TC032 requires controlled response ordering, distinct from TC011.
- TC033 and TC034 cover connectivity loss before and during a request.
- TC035 does not assume a dedicated retry button.
- TC037 requires an empty successful response, not a failed network request.
- Controlled response delays and empty datasets require test-environment support.

## 5. Mobile Usability and App Lifecycle

### Common Preconditions

1. Application is installed on an Android or iOS device.
2. Internet connectivity is available.
3. Application is launched and the city search screen is accessible.
4. City search and activity ranking services are available.
5. Device supports the required keyboard, gestures and application lifecycle operations.

### Test Cases

| Test Case ID | Requirement ID | Test Case Name | Priority | Testing Type | Test Data | Test Steps | Expected Results | Platform | Coverage |
|:---|:---|:---|:---:|:---|:---|:---|:---|:---:|:---|
| TC039 | FR01<br>FR02 | Verify keyboard dismissal | P1 | Mobile Usability | London<br>Native keyboard | 1. Tap the city search field.<br>2. Enter London and wait for suggestions.<br>3. Dismiss the keyboard using the supported platform action.<br>4. Observe the search field and application screen. | 1. Native keyboard is displayed.<br>2. Search text and matching suggestions are displayed.<br>3. Keyboard is dismissed successfully.<br>4. Entered search text is retained and the application remains usable. | Android<br>iOS | Automated + Manual |
| TC040<br>Includes TC038 | FR01<br>FR02<br>FR03 | Verify city selection while the keyboard is visible | P0 | Mobile Usability | Lon<br>London, UK | 1. Tap the city search field.<br>2. Enter Lon.<br>3. Wait for matching suggestions while the keyboard remains visible.<br>4. Select London from the visible suggestions.<br>5. Wait for activity ranking results. | 1. Native keyboard is displayed.<br>2. Search field displays Lon.<br>3. Matching suggestions are accessible while the keyboard is visible.<br>4. London is selected and the keyboard is dismissed.<br>5. Activity ranking results are displayed. | Android<br>iOS | Automated + Manual |
| TC041 | AR02<br>AR03 | Verify platform-specific back navigation | P1 | Navigation | London, UK<br>Android Back action<br>iOS navigation control or supported gesture | **Precondition:** Use the navigation mechanism supported by the application and operating system.<br>1. Search for and select London.<br>2. Wait for activity ranking results.<br>3. Perform the supported back navigation action.<br>4. Observe the application screen.<br>5. Search for and select another city if required. | 1. London is selected.<br>2. Activity ranking results are displayed.<br>3. The application responds to the supported navigation action.<br>4. The expected previous application state is accessible without an unexpected crash or exit.<br>5. City search and selection remain functional. | Android<br>iOS | Manual Only |
| TC043 | AR02<br>AR03<br>FR06 | Verify application background and foreground transitions | P2 | App Lifecycle | London, UK<br>Device Home action<br>App foreground action | 1. Search for and select London.<br>2. Wait for activity ranking results.<br>3. Move the application to the background using the supported device action.<br>4. Bring the application back to the foreground.<br>5. Observe the restored application state. | 1. London is selected.<br>2. Activity ranking results are displayed.<br>3. Application moves to the background.<br>4. Application returns to the foreground without crashing.<br>5. Previously selected city and ranking results are retained or restored correctly, and the application remains responsive. | Android<br>iOS | Manual Only |
| TC044 | FR01<br>FR02<br>FR03<br>FR04 | Verify repeated city searches | P1 | Functional | London, UK<br>Pune, India<br>Tokyo, Japan<br>London, UK | 1. Search for and select London.<br>2. Wait for activity ranking results.<br>3. Search for and select Pune, then wait for results.<br>4. Repeat the search and selection for Tokyo.<br>5. Search for and select London again.<br>6. Observe the application after all search cycles. | 1. London is selected.<br>2. London ranking results are displayed.<br>3. Pune is selected and its ranking results are displayed.<br>4. Tokyo is selected and its ranking results are displayed.<br>5. London can be selected again and its ranking results are displayed.<br>6. Search and ranking functionality remain responsive without stale city information or accumulated forecast sections. | Android<br>iOS | Automated + Manual |
| TC045 | AR02<br>AR03<br>FR01<br>FR03 | Verify application behaviour after relaunch | P2 | App Lifecycle | London, UK<br>Pune, India | 1. Launch the application and select London.<br>2. Wait for activity ranking results.<br>3. Terminate the application using the supported platform action.<br>4. Relaunch the application.<br>5. Access the city search field and select Pune.<br>6. Wait for activity ranking results. | 1. London is selected.<br>2. Activity ranking results are displayed.<br>3. Application process is terminated.<br>4. Application launches successfully without crashing and presents a valid application state.<br>5. City search is accessible and Pune can be selected.<br>6. Activity ranking results for Pune are displayed. | Android<br>iOS | Manual Only |

### Notes

- TC039 and TC040 use platform-aware keyboard operations; TC040 includes TC038.
- TC041 uses the supported navigation mechanism for each platform.
- TC043 verifies a usable restored application state.
- TC044 verifies repeated search cycles rather than a single city change.
- TC045 does not assume selected-city persistence.
- TC042 is covered under TC016 and TC027.

## Consolidated Conditions

| Condition ID | Covered Under |
|---|---|
| TC031 | TC013 |
| TC036 | TC030 |
| TC038 | TC040 |
| TC042 | TC016, TC027 |

Direct API validation, Open-Meteo integration checks, and scientific ranking correctness are outside the current scope.
