# Mobile Activity Ranking – QA Automation

Mobile automation framework for testing city autocomplete, city selection and seven-day activity rankings on Android and iOS.

The framework uses Appium, Java, Cucumber, TestNG and the Page Object Model. Shared scenarios run on either platform using platform-specific locators and driver capabilities.

## 1. Tech Stack

- Java 17 (JDK 17 or 21)
- Appium
- Cucumber
- TestNG
- Maven
- Log4j2

## 2. Test Coverage

| Test Area | Manual Test Cases | Planned Automation | Demo Candidates |
|---|---:|---:|---:|
| City Search and Autocomplete | 12 | 11 | 6 |
| City Selection | 5 | 4 | 3 |
| Activity Ranking | 12 | 12 | 11 |
| Network and Error Handling | 6 | 0 | 0 |
| Mobile Usability and App Lifecycle | 6 | 3 | 3 |
| **Total** | **41** | **30** | **23** |

The test design covers 45 original conditions through 41 standalone manual test cases. The demo is limited to 14 Gherkin scenario definitions covering 23 of the 30 planned automation candidates. Seven candidates are deferred; 11 cases remain manual-only.

The demo contains 23 scenario executions per platform (46 across Android and iOS). Local Maven compilation and the 46-scenario dry run passed before the comment-only review. No actual application tests have been executed.

## 3. Project Structure

```text
src/
├── main/java/com/activityranking/
│   ├── config/
│   ├── driver/
│   ├── enums/
│   ├── models/
│   ├── pages/
│   └── utilities/
└── test/
    ├── java/com/activityranking/
    │   ├── hooks/
    │   ├── runners/
    │   └── steps/
    └── resources/
        ├── config/
        ├── features/
        └── log4j2.xml
```

## 4. Prerequisites

- JDK 17 or 21 and Maven.
- Node.js, Appium and the required UiAutomator2 and/or XCUITest drivers on the Appium host for device runs.
- Android SDK and configured Android devices or emulators.
- macOS and Xcode on the Appium host for iOS execution.
- Application build or installed application identifiers.

Verify Java and Maven installation:

```powershell
java -version
mvn -version
```

## 5. Configuration

Properties are located in `src/test/resources/config/`.

| File | Configuration |
|---|---|
| `config.properties` | Platform, parallel execution, server mode, URL and timeouts |
| `android.properties` | Device UDIDs, system ports and application details |
| `ios.properties` | Device UDIDs, WDA ports, MJPEG ports, derived data paths and application details |

The defaults select both platforms, parallel execution and four requested workers.

Replace placeholder device UDIDs and application identifiers before device execution. Keep comma-separated device, port and path entries aligned.

Configure `app.path` or the installed Android package/activity or iOS bundle ID.

### Local Appium Server

```properties
appium.server.mode=local
appium.server.url=http://127.0.0.1:4723
```

The framework starts and stops its own local Appium services. The configured port must be free.

### Remote Appium Server

```properties
appium.server.mode=remote
appium.server.url=http://server-host:4723
```

The framework connects to the existing Appium server without managing its lifecycle. Application paths must be accessible to the remote server.

Platform-specific JVM properties can override global settings, allowing Android execution locally and iOS execution through a remote macOS host.

## 6. Execution

Run the following commands from the project root.

### Compile Framework

```powershell
mvn clean test-compile
```

### Dry Run — Without Application

```powershell
mvn clean test "-Dplatform=both" "-Dcucumber.execution.dry-run=true"
```

The dry run validates Gherkin scenario discovery and step-definition mappings without starting Appium or creating device sessions.

### Android Execution

```powershell
mvn test "-Dplatform=android"
```

### iOS Execution

```powershell
mvn test "-Dplatform=ios"
```

### Mixed-Platform Parallel Execution

```powershell
mvn test "-Dplatform=both" "-Dparallel.execution=true" "-Dthread.count=4"
```

### Sequential Execution

```powershell
mvn test "-Dplatform=android" "-Dparallel.execution=false"
```

### Tag-Based Execution

```powershell
mvn test "-Dplatform=android" "-Dcucumber.filter.tags=@smoke"
```

For device execution, the runner caps parallel workers at configured device capacity. Device allocation and thread-local driver sessions keep concurrent scenarios isolated.

## 7. Reports and Logs

| Report | Location |
|---|---|
| Android HTML report | `target/cucumber/android/report.html` |
| Android JSON report | `target/cucumber/android/report.json` |
| iOS HTML report | `target/cucumber/ios/report.html` |
| iOS JSON report | `target/cucumber/ios/report.json` |
| Execution logs | `target/logs/execution.log` |
| Maven test results | `target/surefire-reports/` |

The failure hook attempts to attach screenshots before closing the device session.

## 8. Documentation

| Document | Description |
|---|---|
| [ASSUMPTIONS.md](docs/ASSUMPTIONS.md) | Application assumptions and constraints |
| [TEST_STRATEGY.md](docs/TEST_STRATEGY.md) | Testing approach and coverage |
| [MANUAL_TEST_CASES.md](docs/MANUAL_TEST_CASES.md) | Manual test scripts |
| [TRACEABILITY_MATRIX.md](docs/TRACEABILITY_MATRIX.md) | Requirement and test case mapping |
| [ARCHITECTURE.md](docs/ARCHITECTURE.md) | Framework design and execution flow |
| [FUTURE_SCOPE.md](docs/FUTURE_SCOPE.md) | Planned API-related enhancements |

## 9. Limitations

Application builds are not available for this assignment. Locators, application configuration and expected behaviour are based on documented assumptions.

End-to-end execution, including locator validation, device sessions and parallel execution on actual devices, remains pending.

Direct API automation and Open-Meteo integration validation are retained in future scope.
