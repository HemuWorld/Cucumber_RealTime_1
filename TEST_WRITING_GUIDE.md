# Test Writing & Different Ways of Execution

**Author:** Hitesh Paliwal  
**Email:** paliwal.hitesh93@gmail.com  
**Date:** February 14, 2026

## 📝 Complete Guide to Writing Tests in Cucumber Framework

This document covers everything about writing tests using Gherkin scenarios, step definitions, page objects, and the
various execution patterns supported by the framework.

---

## 🎯 BDD Testing Approach

### What is BDD?

**BDD (Behavior-Driven Development)** is a software development methodology that focuses on:

1. **Specification** - Tests written before code
2. **Communication** - Non-technical stakeholders can read tests
3. **Collaboration** - QA, Dev, Business work together
4. **Verification** - Tests verify behavior, not just code

### BDD Triangle

```
         ┌────────────────┐
         │   Business     │
         │   Stakeholders │
         └────────────────┘
                 ▲
                 │
                 │ Communicate behavior
                 │
         ┌───────┴────────┐
         │                │
    ┌────▼─────┐    ┌────▼─────┐
    │   QA     │    │   Dev     │
    │ (Tests)  │    │ (Code)    │
    └──────────┘    └───────────┘
         
         → Gherkin (Plain English)
         → Easy to understand
         → Living documentation
```

---

## 📖 Feature File Structure

### Basic Feature File

**File**: `src/test/resources/features/amazon_search.feature`

```gherkin
# =====================================================
# Feature Header
# =====================================================

@ui @regression @search  # Tags for filtering
Feature: Amazon product search
  
  # Description for stakeholders
  As a user
  I want to search for products
  So that I can see relevant results
  
  # Background: Steps run before each scenario
  Background:
    Given user is on Amazon home page

  # =====================================================
  # Scenario: Single test case
  # =====================================================

  Scenario: Search for a single product
    When user enters "laptop" in search box
    And user clicks on search button
    Then search results should be displayed
    And results page should contain "laptop"

  # =====================================================
  # Scenario Outline: Parameterized test
  # =====================================================

  Scenario Outline: Search for multiple products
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

### Feature File Best Practices

| Practice           | ✅ Good                               | ❌ Bad           |
|--------------------|--------------------------------------|-----------------|
| **Naming**         | `amazon_search.feature`              | `test1.feature` |
| **Tags**           | `@regression @ui`                    | `@test`         |
| **Scenario Names** | "Search for a product"               | "Test search"   |
| **Steps**          | "user enters 'laptop' in search box" | "enter laptop"  |
| **Assertions**     | "Then results contain 'laptop'"      | "Then it works" |

---

## 🔑 Step Definition Keywords

### Available Keywords

| Keyword | Usage                     | When to Use     |
|---------|---------------------------|-----------------|
| `Given` | Precondition/Setup        | Initial state   |
| `When`  | Action/Trigger            | User action     |
| `Then`  | Assertion/Expected result | Verify behavior |
| `And`   | Additional step           | Continue flow   |
| `But`   | Negative/Alternative flow | Exception case  |

### Step Definition Syntax

```gherkin
# Simple step
Given user is on home page

# Step with string parameter
When user enters "laptop" in search box

# Step with string in quotes
And user clicks on "<button>"

# Step with number parameter
And user waits for 5 seconds

# Step with table parameter
And user enters following details:
| field     | value       |
| username  | john_doe    |
| password  | secure123   |

# Step with doc string
And user enters the following code:
"""
  function test() {
    return true;
  }
  """

# Step with pipe-delimited list
And following products are displayed:
| laptop | desktop | tablet |

# Step with regex pattern
When user clicks on the <element> button
```

---

## 🔄 Step Definition Implementation

### Creating Step Definitions

**File**: `src/test/java/org/example/steps/AmazonSteps.java`

```java
package org.example.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import org.example.pages.AmazonHomePage;
import org.testng.Assert;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AmazonSteps {

    // =====================================================
    // Page Object Initialization
    // =====================================================

    private final AmazonHomePage homePage = new AmazonHomePage();

    // =====================================================
    // GIVEN Steps (Setup/Preconditions)
    // =====================================================

    @Given("user is on Amazon home page")
    public void userIsOnAmazonHomePage() {
        log.info("Setting up precondition: Navigating to Amazon home page");
        homePage.navigateToHomePage();
        Assert.assertTrue(
                homePage.isHomePageLoaded(),
                "Failed to load Amazon home page"
        );
    }

    @Given("user is logged in with username {string}")
    public void userIsLoggedInWithUsername(String username) {
        log.info("User logging in with: {}", username);
        homePage.login(username, "password123");
        Assert.assertTrue(
                homePage.isLoggedIn(),
                "Failed to login with username: " + username
        );
    }

    // =====================================================
    // WHEN Steps (Actions)
    // =====================================================

    @When("user enters {string} in search box")
    public void userEntersInSearchBox(String product) {
        log.info("Entering product in search box: {}", product);
        homePage.enterSearchText(product);
    }

    @When("user clicks on search button")
    public void userClicksOnSearchButton() {
        log.info("Clicking search button");
        homePage.clickSearchButton();
        // Wait for results to load
        homePage.waitForResultsToLoad();
    }

    @When("user filters results by price between {string} and {string}")
    public void userFiltersResultsByPrice(String minPrice, String maxPrice) {
        log.info("Filtering results by price: {} - {}", minPrice, maxPrice);
        homePage.filterByPrice(minPrice, maxPrice);
    }

    @And("user scrolls down to see more products")
    public void userScrollsDownToSeeMoreProducts() {
        log.info("Scrolling down to load more products");
        homePage.scrollDown();
    }

    // =====================================================
    // THEN Steps (Assertions/Verification)
    // =====================================================

    @Then("search results should be displayed")
    public void searchResultsShouldBeDisplayed() {
        log.info("Verifying search results are displayed");
        boolean resultsDisplayed = homePage.isResultDisplayed();
        Assert.assertTrue(
                resultsDisplayed,
                "Search results are not displayed on the page"
        );
    }

    @Then("results page should contain {string}")
    public void resultsPageShouldContain(String text) {
        log.info("Verifying page contains: {}", text);
        String pageSource = homePage.getPageSource();
        Assert.assertTrue(
                pageSource.toLowerCase().contains(text.toLowerCase()),
                "Results page does not contain: " + text
        );
    }

    @Then("number of results should be greater than {int}")
    public void numberOfResultsShouldBeGreaterThan(int expectedCount) {
        log.info("Verifying results count > {}", expectedCount);
        int actualCount = homePage.getResultsCount();
        Assert.assertTrue(
                actualCount > expectedCount,
                "Expected > " + expectedCount + " results, but got " + actualCount
        );
    }

    @Then("user should see error message {string}")
    public void userShouldSeeErrorMessage(String expectedMessage) {
        log.info("Verifying error message: {}", expectedMessage);
        String actualError = homePage.getErrorMessage();
        Assert.assertEquals(
                actualError,
                expectedMessage,
                "Error message mismatch"
        );
    }

    // =====================================================
    // Data Table Steps
    // =====================================================

    @When("user enters the following search terms:")
    public void userEntersFollowingSearchTerms(io.cucumber.datatable.DataTable dataTable) {
        log.info("Entering multiple search terms");

        // Convert table to list of maps
        var searchTerms = dataTable.asMaps(String.class, String.class);

        for (var row : searchTerms) {
            String product = row.get("product");
            String category = row.get("category");
            log.info("Searching: {} in {}", product, category);
            homePage.searchInCategory(product, category);
        }
    }

    // =====================================================
    // Parameterized Steps (from Scenario Outline)
    // =====================================================

    @When("user adds {int} of product {string} to cart")
    public void userAddsProductToCart(int quantity, String product) {
        log.info("Adding {} x {} to cart", quantity, product);
        homePage.addToCart(product, quantity);
    }
}
```

### Step Definition Annotations

| Annotation | Usage                | Example                        |
|------------|----------------------|--------------------------------|
| `@Given`   | Setup/Precondition   | `@Given("user is logged in")`  |
| `@When`    | Action/Trigger       | `@When("user clicks button")`  |
| `@Then`    | Assertion            | `@Then("result is displayed")` |
| `@And`     | Continuation         | `@And("additional step")`      |
| `@But`     | Alternative          | `@But("error occurs")`         |
| `@Before`  | Hook before scenario | `@Before public void setup()`  |
| `@After`   | Hook after scenario  | `@After public void cleanup()` |

---

## 📄 Page Object Model (POM)

### Creating Page Objects

**File**: `src/test/java/org/example/pages/AmazonHomePage.java`

```java
package org.example.pages;

import org.example.core.driver.BrowserActions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class AmazonHomePage extends BrowserActions {

    // =====================================================
    // Element Locators (Private)
    // =====================================================

    private final By searchBox = By.id("twotabsearchtextbox");
    private final By searchButton = By.id("nav-search-submit-button");
    private final By searchResults = By.cssSelector("div.s-result-item");
    private final By priceMinInput = By.name("min-price");
    private final By priceMaxInput = By.name("max-price");
    private final By applyFilterButton = By.xpath("//button[text()='Go']");
    private final By homePageLogo = By.id("nav-logo-sprites");
    private final By resultCount = By.cssSelector("h1 .a-color-state");

    // =====================================================
    // Navigation Methods
    // =====================================================

    public void navigateToHomePage() {
        String baseUrl = "https://www.amazon.in/";
        log.info("Navigating to: {}", baseUrl);
        navigateTo(baseUrl, true);  // true = maximize window
    }

    public boolean isHomePageLoaded() {
        try {
            return isElementDisplayed(homePageLogo);
        } catch (Exception e) {
            log.error("Home page not loaded", e);
            return false;
        }
    }

    // =====================================================
    // Search Functionality
    // =====================================================

    public void enterSearchText(String product) {
        log.info("Entering search text: {}", product);
        type(searchBox, product);
    }

    public void clickSearchButton() {
        log.info("Clicking search button");
        click(searchButton);
        waitForElementsToAppear(searchResults, 10);  // Wait for results
    }

    public boolean isResultDisplayed() {
        log.info("Checking if results are displayed");
        return isElementDisplayed(searchResults);
    }

    public int getResultsCount() {
        List<WebElement> results = getDriver().findElements(searchResults);
        log.info("Total results found: {}", results.size());
        return results.size();
    }

    // =====================================================
    // Filter Functionality
    // =====================================================

    public void filterByPrice(String minPrice, String maxPrice) {
        log.info("Filtering by price: {} - {}", minPrice, maxPrice);

        type(priceMinInput, minPrice);
        type(priceMaxInput, maxPrice);
        click(applyFilterButton);

        // Wait for filter to apply
        Thread.sleep(2000);
    }

    // =====================================================
    // Page Assertions
    // =====================================================

    public boolean pageContainsText(String text) {
        String pageSource = getPageSource();
        boolean contains = pageSource.toLowerCase().contains(text.toLowerCase());
        log.info("Page contains '{}': {}", text, contains);
        return contains;
    }

    // =====================================================
    // Helper Methods
    // =====================================================

    public void scrollDown() {
        log.info("Scrolling down");
        getDriver().executeScript("window.scrollBy(0, 1000);");
    }

    private WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    private void waitForElementsToAppear(By locator, int seconds) {
        WebDriverWait wait = new WebDriverWait(
                getDriver(),
                Duration.ofSeconds(seconds)
        );
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }
}
```

### POM Best Practices

| Practice                  | ✅ Good                           | ❌ Bad                        |
|---------------------------|----------------------------------|------------------------------|
| **Naming**                | `searchBox`, `getProductPrice()` | `element1`, `e()`            |
| **Encapsulation**         | Private locators, public methods | Public locators              |
| **Single Responsibility** | Each method does one thing       | Methods do multiple things   |
| **No Logic**              | Pure page interactions           | Business logic in page class |
| **Inheritance**           | Extend BrowserActions            | Duplicate code               |

---

## 🪝 Hooks (Setup & Teardown)

### Scenario-Level Hooks

**File**: `src/test/java/org/example/hooks/Hooks.java`

```java
package org.example.hooks;

import io.cucumber.java.*;
import org.example.core.driver.DriverManager;
import org.example.core.config.ConfigManager;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

@Slf4j
public class Hooks {

    // =====================================================
    // Execution-Level Setup/Teardown
    // =====================================================

    @BeforeAll
    public static void beforeAll() {
        log.info("===== EXECUTION STARTED =====");

        // Initialize execution context (creates report directories)
        ExecutionContext.initialize();

        // Initialize report service
        ExtentService.getInstance();
    }

    @AfterAll
    public static void afterAll() {
        log.info("===== EXECUTION FINISHED =====");

        // Flush all reports to disk
        ReporterManager.flush();
    }

    // =====================================================
    // Scenario-Level Setup
    // =====================================================

    @Before
    public void beforeScenario(Scenario scenario) {
        log.info("========== SCENARIO START: {} ==========", scenario.getName());

        // MDC (Mapped Diagnostic Context) for traceability
        MDC.put("testId", UUID.randomUUID().toString());
        MDC.put("scenarioName", scenario.getName());

        try {
            // Initialize WebDriver for this scenario
            DriverManager.initializeDriver();

            // Navigate to base URL
            String baseUrl = ConfigManager.getInstance()
                    .get(ConfigKey.BASE_URL);
            DriverManager.getDriver().navigate().to(baseUrl);

            // Create test node in report
            ExtentService.getInstance().createTest(scenario.getName());

            log.info("WebDriver initialized and ready");

        } catch (Exception e) {
            log.error("Setup failed: {}", e.getMessage(), e);
            throw e;
        }
    }

    // =====================================================
    // Scenario-Level Teardown
    // =====================================================

    @After
    public void afterScenario(Scenario scenario) {
        try {
            // Get scenario result
            boolean passed = scenario.getStatus().isOk();
            log.info("Scenario Status: {}", scenario.getStatus());

            // Capture screenshot on failure
            if (!passed) {
                ScreenshotService.captureScreenshot(scenario.getName());
                log.error("Screenshot captured for failed scenario");
            }

            // Close WebDriver
            DriverManager.quitDriver();
            log.info("WebDriver closed");

        } finally {
            // Clear MDC
            MDC.clear();

            log.info("========== SCENARIO END: {} ==========", scenario.getName());
        }
    }

    // =====================================================
    // Conditional Hooks (Based on Tags)
    // =====================================================

    @Before("@database")
    public void setupDatabase() {
        log.info("Setting up test database");
        // Database initialization code
    }

    @After("@database")
    public void teardownDatabase() {
        log.info("Tearing down test database");
        // Database cleanup code
    }

    @Before("@api")
    public void setupAPI() {
        log.info("Setting up API mock server");
        // API setup code
    }
}
```

### Hook Execution Order

```
@BeforeAll (once per execution)
    ↓
For each Scenario:
    ├─ @Before (per scenario)
    │  └─ @Before("@tag") (tag-specific)
    ├─ Run steps
    └─ @After (per scenario)
       └─ @After("@tag") (tag-specific)
    ↓
@AfterAll (once per execution)
```

---

## 🏷️ Tags & Filtering

### Using Tags in Feature Files

```gherkin
# Feature-level tag
@ui @regression @high-priority
Feature: Amazon search

  @smoke @critical
  Scenario: Basic search
    # Runs when: @smoke, @critical, @ui, @regression, @high-priority
    Given user is on Amazon
    When user searches for "laptop"
    Then results are displayed

  @ui @edge-case
  Scenario: Search with special characters
    # Runs when: @ui, @edge-case, @ui, @regression, @high-priority
    Given user is on Amazon
    When user searches for "laptop @#$"
    Then special characters handled
```

### Filtering Tests with Tags

**Run specific tag**:

```bash
mvn test -Dcucumber.filter.tags="@regression"
```

**Run multiple tags (AND)**:

```bash
mvn test -Dcucumber.filter.tags="@regression and @ui"
```

**Run multiple tags (OR)**:

```bash
mvn test -Dcucumber.filter.tags="@smoke or @critical"
```

**Exclude tags**:

```bash
mvn test -Dcucumber.filter.tags="@regression and not @skip"
```

**Complex tag expressions**:

```bash
mvn test -Dcucumber.filter.tags="(@ui or @api) and not @skip"
```

### Tag Naming Conventions

| Tag           | Meaning               | Run Frequency  |
|---------------|-----------------------|----------------|
| `@smoke`      | Sanity checks         | Every build    |
| `@regression` | Full regression suite | Nightly        |
| `@critical`   | Must pass always      | All runs       |
| `@wip`        | Work in progress      | Manual only    |
| `@skip`       | Temporarily disable   | Never auto-run |
| `@slow`       | Takes >5 seconds      | Weekend runs   |
| `@ui`         | UI testing            | UI suite       |
| `@api`        | API testing           | API suite      |

---

## 📊 Data-Driven Testing

### Using Scenario Outline with Examples

```gherkin
Scenario Outline: Search for multiple products
When user enters "<product>" in search box
And user clicks on search button
Then search results should contain "<product>"
And results should show price between "<minPrice>" and "<maxPrice>"

Examples:
| product    | minPrice | maxPrice |
| laptop     | 20000    | 100000   |
| phone      | 10000    | 50000    |
| headphones | 1000     | 10000    |
```

**Execution**:

- 3 scenarios created (one per example row)
- Each scenario runs with different data
- Report shows all 3 executions

### Using Data Tables in Steps

```gherkin
Scenario: Create multiple users
Given user creates following accounts:
| username | email          | role  |
| john     | john@example   | admin |
| jane     | jane@example   | user  |
| bob      | bob@example    | user  |
```

**Step Implementation**:

```java

@Given("user creates following accounts:")
public void createAccounts(DataTable dataTable) {
    List<Map<String, String>> users = dataTable.asMaps();

    for (Map<String, String> user : users) {
        String username = user.get("username");
        String email = user.get("email");
        String role = user.get("role");

        log.info("Creating user: {} - {}", username, email);
        // Create user logic
    }
}
```

---

## 🔁 Different Ways of Execution

### 1. **Sequential Execution**

```bash
# All scenarios run one after another
mvn clean test
```

**Flow**:

```
Scenario 1 → Scenario 2 → Scenario 3 → Scenario 4
↓           ↓           ↓           ↓
Pass        Pass        Fail        Pass
```

### 2. **Parallel Execution (DataProvider)**

```java

@DataProvider(parallel = true)
public Object[][] scenarios() {
    return super.scenarios();
}
```

**Run parallel**:

```bash
mvn clean test -Dsurefire.reportsDirectory=target/surefire-reports
```

**Flow**:

```
Thread-1: Scenario 1 → Scenario 3
Thread-2: Scenario 2 → Scenario 4

Execution time: ~50% of sequential
```

### 3. **Tagged Execution**

```bash
# Run only @regression tests
mvn clean test -Dcucumber.filter.tags="@regression"

# Run @ui tests on Chrome
mvn clean test -Dcucumber.filter.tags="@ui" -Dbrowser=chrome

# Run @smoke tests on multiple browsers
mvn clean test -Dcucumber.filter.tags="@smoke"
```

### 4. **Feature-File Specific Execution**

```bash
# Run specific feature file
mvn clean test -Dcucumber.features="src/test/resources/features/amazon_search.feature"

# Run all features in a directory
mvn clean test -Dcucumber.features="src/test/resources/features/search"
```

### 5. **Browser-Specific Execution**

```bash
# Chrome
mvn clean test -Dbrowser=chrome

# Firefox
mvn clean test -Dbrowser=firefox

# Edge
mvn clean test -Dbrowser=edge

# All browsers (sequential)
mvn clean test -Dbrowser=chrome && \
mvn clean test -Dbrowser=firefox && \
mvn clean test -Dbrowser=edge
```

### 6. **Environment-Specific Execution**

```bash
# QA Environment
mvn clean test -Denv=qa

# UAT Environment
mvn clean test -Denv=uat

# Production (with care!)
mvn clean test -Denv=prod
```

### 7. **Execution Mode Variations**

```bash
# Local execution (default)
mvn clean test -Dexecution.mode=LOCAL

# Selenium Grid
mvn clean test -Dexecution.mode=GRID

# Cloud platform
mvn clean test -Dexecution.mode=CLOUD
```

### 8. **Combined Execution Patterns**

```bash
# QA environment, Chrome, parallel
mvn clean test -Denv=qa -Dbrowser=chrome -Dthread-count=4

# Regression suite on Firefox
mvn clean test -Dcucumber.filter.tags="@regression" -Dbrowser=firefox

# Smoke tests on UAT via Grid
mvn clean test \
  -Dcucumber.filter.tags="@smoke" \
  -Denv=uat \
  -Dexecution.mode=GRID
```

---

## 📝 Common Test Writing Patterns

### Pattern 1: Simple Happy Path

```gherkin
Scenario: User searches successfully
Given user is on Amazon home page
When user enters "laptop" in search box
And user clicks search button
Then search results should be displayed
```

### Pattern 2: Multiple Assertions

```gherkin
Scenario: Verify search results
Given user searches for "phone"
Then results should be displayed
And results page should contain "phone"
And number of results should be greater than 5
And price filter should be available
```

### Pattern 3: Error Handling

```gherkin
Scenario: Search with invalid input
Given user is on Amazon home page
When user enters "" in search box
And user clicks search button
Then error message "Please enter search term" should be displayed
And search results should not be displayed
```

### Pattern 4: Data-Driven

```gherkin
Scenario Outline: Search for various products
When user searches for "<product>"
Then results contain "<product>"
And price range is between ₹<min> and ₹<max>

Examples:
| product | min   | max    |
| laptop  | 20000 | 100000 |
| phone   | 5000  | 50000  |
```

### Pattern 5: State Verification

```gherkin
Scenario: Add product to cart
Given user is on product page for "laptop"
When user adds item to cart
Then cart count should increase by 1
And product should appear in cart
And total price should be updated
```

---

## ✅ Test Writing Best Practices

| ✅ Do                           | ❌ Don't                        |
|--------------------------------|--------------------------------|
| Use declarative language       | Use implementation details     |
| One business flow per scenario | Multiple unrelated steps       |
| Clear step descriptions        | Ambiguous "step 1", "step 2"   |
| Use meaningful parameters      | Magic strings/numbers          |
| Consistent step wording        | Varied terminology             |
| Page Object Model              | Direct Selenium calls in steps |
| Assertions in @Then            | Assertions in @When            |
| Retry for flaky tests          | Increase waits indefinitely    |
| Tag scenarios properly         | No organization                |
| Review test failures           | Ignore failures                |

---

## 🚀 Quick Reference: Test Writing Checklist

### Before Writing Tests

- [ ] Understand the feature/behavior
- [ ] Identify all test scenarios
- [ ] Prepare test data
- [ ] Plan UI element locators
- [ ] Review existing page objects

### Writing Feature Files

- [ ] Add appropriate tags (@ui, @regression, etc.)
- [ ] Write from user's perspective
- [ ] Use "Given-When-Then" format
- [ ] Keep steps simple and declarative
- [ ] Use Scenario Outline for data variation

### Writing Step Definitions

- [ ] Use meaningful method names
- [ ] Add logging at start of step
- [ ] Include meaningful assertions
- [ ] Handle exceptions gracefully
- [ ] Reuse common steps

### Creating Page Objects

- [ ] Private element locators
- [ ] Public business methods
- [ ] Encapsulate WebDriver details
- [ ] Add wait logic where needed
- [ ] Use descriptive method names

### Execution & Verification

- [ ] Run tests locally first
- [ ] Verify reports generated
- [ ] Check for flaky tests
- [ ] Test on different browsers
- [ ] Validate in CI/CD pipeline

---

**Document Version**: 1.0  
**Last Updated**: February 2026

