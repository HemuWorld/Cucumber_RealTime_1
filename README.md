# Cucumber RealTime Automation Framework

**Author:** Hitesh Paliwal  
**Email:** paliwal.hitesh93@gmail.com  
**Date:** February 14, 2026

## 📋 Project Overview

**Cucumber_RealTime_1** is an enterprise-grade BDD (Behavior-Driven Development) test automation framework built with:

- **Cucumber 7.34.2** - BDD test specification language
- **Selenium 4.40.0** - Web browser automation
- **TestNG 7.8.0** - Test execution and reporting
- **Extent Reports 5.1.2** - Rich HTML reporting
- **Java 25** - Programming language

### Key Features

✅ **BDD-Driven Testing** - Write tests in Gherkin language that business stakeholders can understand  
✅ **Multi-Browser Support** - Chrome, Firefox, Edge execution  
✅ **Multi-Execution Mode** - LOCAL, GRID (Selenium Grid), CLOUD (Remote Cloud)  
✅ **Enterprise Reporting** - Extent Reports with screenshots and logs  
✅ **Automatic Retry** - Failed tests automatically retry with configurable attempts  
✅ **Configuration Management** - Environment-based configuration (QA, UAT, PROD)  
✅ **Screenshot Capture** - Automatic screenshots on failure with timestamp  
✅ **Logging & MDC** - SLF4J logging with Logback, MDC for test traceability  
✅ **Parallel Execution** - Built-in support for parallel test execution

---

## 📁 Project Structure

```
Cucumber_RealTime_1/
│
├── pom.xml                          # Maven configuration and dependencies
│
├── src/main/java/org/example/core/  # Framework Core
│   ├── config/
│   │   ├── ConfigKey.java           # Enum of all config keys (type-safe)
│   │   └── ConfigManager.java       # Singleton config manager
│   │
│   ├── constants/
│   │   ├── Environment.java         # Environment enum (QA, UAT, PROD)
│   │   ├── ExecutionMode.java       # Execution modes (LOCAL, GRID, CLOUD)
│   │   └── FrameworkConstants.java  # Framework-level constants
│   │
│   ├── driver/
│   │   ├── BrowserActions.java      # Wrapper for Selenium WebDriver actions
│   │   ├── DriverFactory.java       # Factory to create WebDriver instances
│   │   └── DriverManager.java       # ThreadLocal WebDriver management
│   │
│   ├── execution/
│   │   └── ExecutionContext.java    # Manages execution paths and folders
│   │
│   ├── listener/
│   │   └── BrowserEventListener.java# WebDriver event listener
│   │
│   ├── reporting/
│   │   ├── ExtentContext.java       # Extent Reports context
│   │   ├── ExtentService.java       # Extent Reports service
│   │   └── ReporterManager.java     # Report generation and flushing
│   │
│   ├── retry/
│   │   ├── RetryAnalyzer.java       # Analyzes failed tests for retry
│   │   ├── RetryState.java          # Manages retry state
│   │   └── RetryTransformer.java    # TestNG transformer for retry logic
│   │
│   ├── services/
│   │   ├── FailureContext.java      # Context for failure info
│   │   ├── FailureHandler.java      # Handles test failures
│   │   ├── LogService.java          # Logging service
│   │   ├── ReportingService.java    # Report generation service
│   │   └── ScreenshotService.java   # Screenshot capture service
│   │
│   └── utils/
│       └── ScreenshotUtil.java      # Utility for screenshot operations
│
├── src/main/resources/
│   ├── logback.xml                  # Logback configuration
│   └── config/
│       └── config-qa.properties     # QA environment config
│
├── src/test/java/org/example/       # Test Implementation
│   ├── hooks/
│   │   ├── Hooks.java               # Cucumber @Before/@After hooks
│   │   └── CucumberStepListener.java# Custom Cucumber event listener
│   │
│   ├── pages/
│   │   └── AmazonHomePage.java      # Page Object Model for Amazon
│   │
│   ├── runner/
│   │   └── TestRunner.java          # Cucumber TestNG runner
│   │
│   └── steps/
│       └── AmazonSteps.java         # Step definitions for scenarios
│
├── src/test/resources/
│   └── features/
│       └── amazon_search.feature    # Gherkin feature files
│
├── suites/
│   └── testng.xml                   # TestNG execution suite
│
└── target/                          # Build output directory
```

---

## 🔧 Configuration Management

### Environment-Based Configuration

The framework supports multiple environments via `ConfigKey` enum and `ConfigManager` singleton:

**File**: `src/main/resources/config/config-qa.properties`

```properties
env=qa
base.url=https://www.amazon.in/
browser=chrome
execution.mode=LOCAL
implicit.wait=5
explicit.wait=10
screenshot.dir=ReportsAndLoggers/Screenshots
report.dir=ReportsAndLoggers/Reports
log.dir=ReportsAndLoggers/Logs
retry.count=2
screenshot.format=.png
```

### How to Add New Configuration Keys

1. **Add to ConfigKey enum** (`src/main/java/org/example/core/config/ConfigKey.java`):
   ```java
   MY_NEW_KEY("my.new.key", "default_value"),
   ```

2. **Add to property files** (e.g., `config-qa.properties`):
   ```properties
   my.new.key=qa_specific_value
   ```

3. **Access in code**:
   ```java
   String value = ConfigManager.getInstance().get(ConfigKey.MY_NEW_KEY);
   ```

---

## 🚗 Driver Management

### Execution Modes

| Mode      | Usage                       | Details                                                            |
|-----------|-----------------------------|--------------------------------------------------------------------|
| **LOCAL** | Development & local testing | Drivers run on local machine                                       |
| **GRID**  | On-premises scalability     | Uses Selenium Grid (default: localhost:4444)                       |
| **CLOUD** | Cloud-based testing         | Supports BrowserStack, LambdaTest (configure URL in DriverFactory) |

### Multi-Browser Support

The framework supports:

- 🌐 **Chrome** (Default)
- 🦊 **Firefox**
- 🔵 **Edge**

**Set browser via property**:

```properties
browser=chrome  # or firefox, edge
```

**Or via system property**:

```bash
-Dbrowser=firefox
```

---

## 📊 Architecture Patterns

### 1. **Singleton Pattern**

- `ConfigManager` - Single instance for configuration
- `DriverManager` - Manages WebDriver lifecycle
- `ExtentService` - Single report instance

### 2. **Factory Pattern**

- `DriverFactory` - Creates WebDriver instances based on mode/browser

### 3. **ThreadLocal Pattern**

- `DriverManager` uses ThreadLocal to support parallel execution

### 4. **Page Object Model (POM)**

- `AmazonHomePage` encapsulates page elements and interactions
- `BrowserActions` provides reusable Selenium wrappers

### 5. **Builder/DSL Pattern**

- Fluent method chains for test readability

---

## 🎯 Test Execution Flow

```
1. JVM Start
   ↓
2. TestNG loads testng.xml
   ↓
3. TestRunner instantiated
   ↓
4. @BeforeAll hook executed
   ├─ ExecutionContext initialized
   ├─ Report directories created
   ├─ Extent Report service started
   ↓
5. For each Scenario:
   ├─ @Before hook (per scenario)
   │  ├─ MDC initialized (test ID, scenario name)
   │  ├─ WebDriver created
   │  ├─ Navigated to base URL
   │  └─ Report test node created
   ├─ Step 1 → Execute → Log → Report
   ├─ Step 2 → Execute → Log → Report
   ├─ Step N → Execute → Log → Report
   ├─ @After hook (per scenario)
   │  ├─ Screenshot on failure (if applicable)
   │  ├─ Test status logged
   │  ├─ WebDriver quit
   │  └─ Report test node closed
   ├─ Retry logic (if failed and retry.count > 0)
   ↓
6. @AfterAll hook
   ├─ Report flushed to HTML
   └─ Execution finished log
```

---

## 📝 Test Writing Guide

### Basic Feature File Structure

**File**: `src/test/resources/features/amazon_search.feature`

```gherkin
@ui @regression @search
Feature: Amazon product search

  As a user
  I want to search for products
  So that I can see relevant results

  Scenario Outline: Search for a product
    When user enters "<product>" in search box
    And user clicks on search button
    Then search results should be displayed
    And results page should contain "<product>"

    Examples:
      | product    |
      | laptop     |
      | phone      |
      | headphones |
```

### Writing Step Definitions

**File**: `src/test/java/org/example/steps/AmazonSteps.java`

```java
public class AmazonSteps {

    private final AmazonHomePage homePage = new AmazonHomePage();

    @When("user enters {string} in search box")
    public void userEntersInSearchBox(String product) {
        homePage.enterSearchText(product);
    }

    @Then("search results should be displayed")
    public void searchResultsShouldBeDisplayed() {
        Assert.assertTrue(
                homePage.isResultDisplayed(),
                "Search results are not displayed."
        );
    }
}
```

### Creating Page Objects

**File**: `src/test/java/org/example/pages/AmazonHomePage.java`

```java
public class AmazonHomePage extends BrowserActions {

    private final By searchBox = By.id("twotabsearchtextbox");
    private final By searchButton = By.id("nav-search-submit-button");

    public void enterSearchText(String product) {
        type(searchBox, product);
    }

    public void clickSearchButton() {
        click(searchButton);
    }
}
```

### Available BrowserActions Methods

| Method                        | Purpose                     |
|-------------------------------|-----------------------------|
| `click(By)`                   | Click an element with wait  |
| `type(By, String)`            | Enter text in an element    |
| `isElementDisplayed(By)`      | Check if element is visible |
| `getPageSource()`             | Get entire page HTML        |
| `navigateTo(String, boolean)` | Navigate to URL             |

---

## 🔄 Different Ways of Execution

### 1. **Maven Command Line**

#### Run All Tests

```bash
mvn clean test
```

#### Run with Specific Environment

```bash
mvn clean test -Denv=qa
```

#### Run with Specific Browser

```bash
mvn clean test -Dbrowser=firefox
```

#### Run with Specific Execution Mode

```bash
mvn clean test -Dexecution.mode=GRID
```

#### Combine Multiple Properties

```bash
mvn clean test -Denv=qa -Dbrowser=edge -Dexecution.mode=LOCAL
```

---

### 2. **TestNG Execution**

#### Using TestNG XML Suite

```bash
mvn clean test -Dsurefire.suiteXmlFiles=suites/testng.xml
```

#### From IDE (Right-click on testng.xml → Run)

- IntelliJ IDEA automatically runs with testng.xml

#### Parallel Execution

TestNG XML configuration for parallel scenarios:

```xml

<suite name="Automation Suite" parallel="tests" thread-count="4">
```

---

### 3. **IDE Integration**

#### IntelliJ IDEA

1. Right-click on `TestRunner.java` → Run 'TestRunner'
2. Right-click on Feature file → Run feature
3. Right-click on Scenario → Run scenario
4. Ctrl+Shift+F10 → Run file

#### Eclipse

1. Right-click on `TestRunner.java` → Run As → TestNG Test
2. Create TestNG launch configuration for parallel execution

---

### 4. **Cucumber CLI (if configured)**

```bash
mvn exec:java -Dexec.mainClass="io.cucumber.core.cli.Main" -Dexec.args="src/test/resources/features -g org.example.steps org.example.hooks"
```

---

### 5. **Docker Execution**

Create `Dockerfile`:

```dockerfile
FROM maven:3.9.5-eclipse-temurin-25
WORKDIR /app
COPY . .
RUN mvn clean test -Denv=qa
```

Build and run:

```bash
docker build -t cucumber-automation .
docker run cucumber-automation
```

---

### 6. **CI/CD Pipeline (GitHub Actions Example)**

Create `.github/workflows/test.yml`:

```yaml
name: Automation Tests
on: [ push, pull_request ]

jobs:
  test:
    runs-on: ubuntu-latest
    strategy:
      matrix:
        env: [ qa, uat ]
        browser: [ chrome, firefox ]
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '25'
      - run: mvn clean test -Denv=${{ matrix.env }} -Dbrowser=${{ matrix.browser }}
```

---

### 7. **Jenkins Pipeline**

```groovy
pipeline {
    agent any

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['qa', 'uat', 'prod'], description: 'Test Environment')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser')
    }

    stages {
        stage('Run Tests') {
            steps {
                sh "mvn clean test -Denv=${params.ENVIRONMENT} -Dbrowser=${params.BROWSER}"
            }
        }
    }

    post {
        always {
            publishHTML([
                    reportDir  : "Reports/${params.ENVIRONMENT}",
                    reportFiles: "index.html",
                    reportName : "Extent Report"
            ])
        }
    }
}
```

---

## 🏃 Quick Start Guide

### Prerequisites

- Java 25+ installed
- Maven 3.8+ installed
- Chrome/Firefox browser installed

### Setup Steps

1. **Clone/Navigate to project**:
   ```bash
   cd C:\Users\LENOVO\Desktop\Demo\Cucumber_Demo\Cucumber_RealTime_1
   ```

2. **Build project**:
   ```bash
   mvn clean install
   ```

3. **Run tests**:
   ```bash
   mvn clean test
   ```

4. **View report**:
    - Navigate to: `Reports/qa/YYYY/MM/DD/HH_mm_ss/Reports/index.html`

---

## 📊 Reports & Logs

### Extent Reports

- **Location**: `Reports/{ENV}/{YYYY}/{MM}/{DD}/{TIME}/Reports/index.html`
- **Features**:
    - Test status (PASS/FAIL/SKIP)
    - Step logs
    - Screenshots on failure
    - Execution timeline

### Application Logs

- **Location**: `Reports/{ENV}/{YYYY}/{MM}/{DD}/{TIME}/Logs/`
- **Format**: SLF4J with Logback
- **Includes**: Framework events, WebDriver actions, assertions

### Screenshots

- **Location**: `Reports/{ENV}/{YYYY}/{MM}/{DD}/{TIME}/Screenshots/`
- **Trigger**: Captured on test failure
- **Format**: PNG with timestamp

---

## 🔍 Failure Handling & Retry

### Automatic Retry Mechanism

**Configuration**:

```properties
retry.count=2  # Number of retry attempts
```

**How it works**:

1. Test fails
2. RetryAnalyzer checks retry count
3. If retries remaining → Test re-executed
4. Final status reported after all retries exhausted

**Implementation**:

```java

@Listeners({RetryTransformer.class})  // Enable retry
public class TestRunner extends AbstractTestNGCucumberTests {
}
```

### Failure Service

**FailureHandler** captures:

- Exception stack trace
- Test screenshot
- Browser logs
- Page DOM snapshot

---

## 🛠️ Advanced Configurations

### Multi-Environment Setup

**Add new environment**:

1. Create `config-uat.properties`:
   ```properties
   env=uat
   base.url=https://uat.amazon.in/
   browser=chrome
   ```

2. Add to `Environment.java`:
   ```java
   public enum Environment {
       QA("qa"), UAT("uat"), PROD("prod");
   }
   ```

3. Run tests:
   ```bash
   mvn clean test -Denv=uat
   ```

---

### Logging Configuration

**File**: `src/main/resources/logback.xml`

Customize log levels:

```xml

<logger name="org.example" level="DEBUG"/>
<logger name="org.seleniumhq.selenium" level="INFO"/>
```

---

## 📚 Best Practices

1. **Write Declarative Scenarios** - Focus on WHAT, not HOW
2. **Use Page Object Model** - Encapsulate element interactions
3. **Keep Steps Reusable** - Write steps for general actions
4. **Meaningful Assertions** - Include context in assertion messages
5. **Tag Scenarios** - Use @regression, @smoke, @ui for filtering
6. **Environment Parity** - Maintain similar configs across environments
7. **Failure Analysis** - Review screenshots and logs for root cause
8. **Parallel Execution** - Use ThreadLocal driver management

---

## 📞 Support & Troubleshooting

### Common Issues

| Issue                                 | Solution                                              |
|---------------------------------------|-------------------------------------------------------|
| WebDriver not found                   | Ensure browser installed, check ExecutionMode         |
| TimeoutException                      | Increase EXPLICIT_WAIT in config                      |
| NullPointerException in DriverManager | Ensure @Before hook executes before tests             |
| Report not generated                  | Check report.dir permissions                          |
| Config key not found                  | Verify key exists in ConfigKey enum AND property file |

---

## 🎓 Key Concepts

- **BDD**: Write tests in business language
- **POM**: Encapsulate UI element interactions
- **TestNG**: Enterprise test framework for organization and reporting
- **Cucumber**: Gherkin language for scenario definition
- **Extent Reports**: Rich HTML reports with visual artifacts
- **ThreadLocal**: Enables parallel test execution safely

---

## 📄 License

Internal use - Confidential

---

**Last Updated**: February 2026  
**Framework Version**: 1.0  
**Java Version**: 25

