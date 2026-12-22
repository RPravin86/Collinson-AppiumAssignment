# Framework Architecture

## 1. Framework Overview

The framework uses Java 17, Appium, Cucumber and TestNG with Maven and the Page Object Model. It supports Android and iOS through shared business scenarios, with UiAutomator2 and XCUITest respectively. Log4j2 provides logging and Cucumber provides reports. Dependency versions are maintained in the POM.

## 2. Architecture

```mermaid
flowchart TD
    F[Gherkin feature files] --> R[Cucumber and TestNG runner]
    R --> H[Hooks]
    R --> S[Step definitions and assertions]
    H --> D[Driver and device management]
    S --> P[Page Objects and utilities]
    P --> M[Data models]
    D --> A[Appium driver sessions]
    P --> A
    A --> L[Local Appium server]
    A --> E[Remote Appium server]
    L --> AND[Android devices]
    L --> IOS[iOS devices]
    E --> AND
    E --> IOS
    R --> O[Reports, logs and screenshots]
```

## 3. Framework Components

| Class | Responsibility |
|---|---|
| ConfigManager | Loads configuration and execution parameters |
| DriverFactory | Creates the platform-specific Appium driver |
| DriverManager | Maintains thread-local driver instances |
| DeviceManager | Allocates and releases configured devices safely |
| AppiumServerManager | Manages owned local servers and supports remote endpoints |
| BasePage | Shared page operations and utility access |
| CitySearchPage | City search, suggestions and selection |
| ActivityRankingPage | Forecast dates, activities, ranks, reasoning and navigation |
| WaitUtils | Explicit waits and asynchronous UI conditions |
| MobileActions | Reusable element interactions |
| GestureUtils | Scrolling and swipe operations |
| ScreenshotUtils | Failure screenshots |
| DateTimeUtils | Date parsing, comparison and time-zone handling |
| KeyboardUtils | Platform-aware keyboard operations |
| ActivityResult | Java record for activity name, rank and reasoning |
| DailyForecast | Java record for forecast date and activities |
| Platform | Supported mobile platforms |
| Direction | Supported gesture directions |
| ActivityType | Supported business activity types |
| TestRunner | Configures Cucumber and TestNG execution |
| Hooks | Scenario setup, failure handling and teardown |
| City autocomplete step definitions | Search and suggestion validation |
| City selection step definitions | Selection and synchronization validation |
| Activity ranking step definitions | Date, activity, rank and reasoning assertions |
| Mobile interaction step definitions | Keyboard and repeated-search validation |

19 main-source types and 6 test-source types.

## 4. Execution Flow

1. Load configuration.
2. Start required local servers or connect to remote endpoints.
3. Select scenarios using configured tags.
4. Allocate an available device for the required platform.
5. Create an Appium driver session.
6. Launch the application and establish its initial state.
7. Execute scenario steps through Page Objects and utilities.
8. Perform assertions and record results.
9. Capture failure screenshots when possible.
10. Quit the driver and release the allocated device.
11. Generate reports and stop framework-owned local servers.

Driver and device cleanup also applies when setup or execution fails.

## 5. Parallel Execution

```mermaid
flowchart TD
    MVN[Maven and TestNG] --> AP[Android execution pool]
    MVN --> IP[iOS execution pool]
    AP --> A1[Worker 1 - Android device 1]
    AP --> A2[Worker 2 - Android device 2]
    IP --> I1[Worker 3 - iOS device 1]
    IP --> I2[Worker 4 - iOS device 2]
    A1 --> AR[Android reports]
    A2 --> AR
    I1 --> IR[iOS reports]
    I2 --> IR
```

- Common scenarios run on both selected platforms in a single Maven invocation.
- Scenarios are distributed among available devices within each platform.
- One active session per device; thread-safe device allocation and release.
- Thread-local driver instances and unique session ports where required.
- Independent output paths prevent report and screenshot conflicts.

## 6. Appium Server Management

| Mode | Behaviour |
|---|---|
| Local | Framework starts, checks and stops local servers it owns at suite level |
| Remote | Framework uses configured external endpoints without managing process lifecycle |

## 7. Locator and Synchronization Strategy

Prefer stable accessibility IDs, Android resource IDs and iOS-specific identifiers. Maintain platform-specific locators in Page Objects and use XPath only where a more stable option is unavailable.

Use explicit waits for interactions, updated suggestions, ranking results and the latest selected city. Avoid fixed-duration sleeps during normal synchronization.

Locators and screen interactions are based on documented assumptions until actual builds can be inspected.

## 8. Logging and Reporting

- Log4j2 framework and execution logs.
- Cucumber scenario reports.
- Failure screenshots attached when available.
- Platform and device identification in execution evidence.
- Independent report output paths for parallel execution.

## 9. Key Design Decisions

| Decision | Reason |
|---|---|
| Page Object Model | Separates screen interactions from test logic |
| Shared Android and iOS scenarios | Reduces duplicate business tests |
| Platform-specific locators | Handles differences in native UI elements |
| Thread-local drivers | Independent driver references during parallel execution |
| DeviceManager | Prevents concurrent allocation of a device |
| AppiumServerManager | Supports local and remote environments |
| Java records | Concise read-only ranking data models |
| UI-focused automation | Meets the current mobile assignment scope |

## 10. Limitations

No application build or actual locators are available. Driver execution and UI interactions cannot be verified end to end until a build is supplied. Open-Meteo, REST Assured and WireMock validation remain future scope.
