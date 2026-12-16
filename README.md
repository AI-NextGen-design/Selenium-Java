# Selenium Java Automation Framework

An evolving, community-driven test automation framework built with Selenium WebDriver and Java. The goal is to develop a practical, maintainable foundation for browser automation and demonstrate real-world automation engineering practices.

> **Project status:** In active development. Features and setup instructions may evolve as the framework grows.

## Technology stack

- Java 17
- Selenium WebDriver 4 (Java)
- Maven
- Cucumber (BDD)
- TestNG
- PicoContainer for scenario-scoped dependency injection
- Allure reporting
- Azure DevOps pipeline integration

## Current capabilities

The framework is being developed to support:

- Thread-safe WebDriver management (Chrome, Firefox, Edge, Safari)
- Page and scenario context management
- Cucumber-based test scenarios
- TestNG-based test execution
- Parallel scenario execution (being implemented and validated)
- Allure result generation
- Failure evidence: full-page screenshot, page source and MP4 video (Chrome/Edge)
- CI execution through Azure DevOps

Only consider a capability production-ready once it has been implemented and verified in the current repository.

## Prerequisites

- JDK 17
- Maven 3.8+
- Git
- A locally installed browser (Chrome by default). Selenium Manager downloads the matching driver automatically

## Getting started

1. Clone the repository:

   ```bash
   git clone https://github.com/AI-NextGen-design/Selenium-Java.git
   cd Selenium-Java
   ```

2. Confirm Java and Maven are available:

   ```bash
   java -version
   mvn -version
   ```

3. Run the test suite:

   ```bash
   mvn clean verify
   ```

   If any scenario fails, Maven stops before the `verify` phase and the Allure report is **not** regenerated (you would keep seeing the previous report). To always get a fresh report:

   ```bash
   mvn clean test; mvn io.qameta.allure:allure-maven:2.15.2:report
   # or: mvn clean verify -Dmaven.test.failure.ignore=true
   ```

## Reports and test evidence

The project is configured to use Allure. After a successful Maven verification run, check the configured report output under:

```text
target/allure-report/
```

Raw Allure results are written to the configured results directory (`target/allure-results/`, so `mvn clean` always removes stale results). The same location is used when you run from the IDE, via `src/test/resources/allure.properties`. IDE runs only write results; run `mvn allure:report` (or `mvn verify`) afterwards to refresh `target/allure-report/`.

Failure evidence is attached to the Allure report and also saved under `target/screenshots/` (PNG) and `target/failure-videos/` (MP4, recorded through the Chrome DevTools screencast, so Chrome and Edge only, headless or headed). Videos are recorded for every scenario but only kept when it fails. These generated files are not source code and should generally not be committed.

## Configuration

Review `pom.xml` and the framework configuration classes before running tests. Environment-specific values, credentials, URLs and other secrets should be supplied through local configuration or CI secret variables; do not commit credentials or tokens.

If the project uses a CI flag, for example:

```bash
mvn clean verify -Dci=true
```

use it only where the framework's browser configuration expects it.

## Contributing

Contributions, issue reports, suggestions and code reviews are welcome.

Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening an issue or pull request. By submitting a contribution, you retain copyright in your original contribution and agree that it is offered to the project under the MIT License, subject to the terms of that licence.

## Code of conduct

We aim to maintain a welcoming and respectful community. Please read [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).

## Copyright and licence

Copyright (c) 2026 Avishek Kumar Jha.

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for the complete licence text.

The copyright notice identifies the copyright holder of the original project material; it does not transfer ownership of contributors' original contributions.

## Useful references

- [Selenium documentation](https://www.selenium.dev/documentation/)
- [Cucumber documentation](https://cucumber.io/docs/)
- [TestNG documentation](https://testng.org/)
- [Allure documentation](https://allurereport.org/docs/)
