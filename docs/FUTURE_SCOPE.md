# Future Scope

The following enhancements are outside the current mobile automation assignment scope.

## 1. Open-Meteo Integration Validation

- City-to-coordinate mapping.
- Weather forecast data and date ranges.
- Weather data mapping used for activity rankings.
- Handling unavailable, incomplete or unexpected weather data.
- Ranking calculations once business rules are available.

## 2. REST Assured API Automation

- City search and autocomplete API validation.
- Activity Ranking API request and response validation.
- HTTP status codes and response schemas.
- Forecast dates, activity names, rank values and reasoning.
- Error responses and boundary conditions.

Actual endpoints, request parameters and API contracts are required.

## 3. WireMock Integration

- Delayed API responses.
- Empty or incomplete responses.
- Service errors and timeouts.
- Out-of-order autocomplete responses.
- Deterministic network recovery scenarios.

The test environment must allow the application or backend to communicate with controlled service endpoints.

## 4. Dedicated API Automation Framework

- Reusable request specifications and API clients.
- Request and response models.
- Test data and environment configuration.
- Schema and business rule validations.
- Independent execution and reporting.

The mobile framework remains focused on UI behaviour and end-to-end user journeys.
