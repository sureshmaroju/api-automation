# Java API Automation Pack

API automation framework built in Java using Cucumber and Rest Assured.

## Tech Stack

- Java
- Maven
- Cucumber
- Rest Assured
- JUnit Platform
- Lombok
- Logback

## Design Notes

### Sharing data between REST calls

Scenario data is stored in a scenario-scoped `TestContext`, managed through `ThreadLocal`. This allows the framework to create an item, store its `id`, and reuse that `id` in later calls in the same scenario.

### Setup and cleanup

For scenarios that require an existing item, a tagged `@Before("@requiresItem")` hook creates the prerequisite item before the test runs. Cleanup is handled in `@After`, which removes any object created by the scenario.

This keeps the feature files readable while avoiding repeated setup code in multiple step definitions.

### Parellel execution
Achieved parellel execution with the help of junit-platform.properties.

## API Configuration

Add API_KEY to .env or environmental variables.

Configuration is stored in [src/test/resources/api.properties](src/test/resources/api.properties).

Current settings include:
- base URL
- API key (for fallback)
- retry count
- retry delay

## Running the Tests

Run all tests:

```bash
mvn test
```

Run only smoke tests:

```bash
mvn test '-Dcucumber.filter.tags=@smoke'
```

Run only negative tests:

```bash
mvn test '-Dcucumber.filter.tags=@negative'
```

Run selected groups:

```bash
mvn test '-Dcucumber.filter.tags=@create or @retrieve or @delete'
```

## Reporting

The current configuration generates:
- Cucumber reports in `target/cucumber-reports`
- Cucumber HTML report in `target/cucumber-html`
- Allure results in `target/allare-results`
