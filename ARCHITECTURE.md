# Cucumber RealTime Framework - Architecture Documentation

**Author:** Hitesh Paliwal  
**Email:** paliwal.hitesh93@gmail.com  
**Date:** February 14, 2026

## 🏗️ System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        EXECUTION LAYER (TestNG)                         │
│                          ↓                                              │
│  ┌───────────────────────────────────────────────────────────────────┐  │
│  │ TestRunner (CucumberOptions)                                      │  │
│  │  ├─ Feature Files (Gherkin)                                       │  │
│  │  ├─ Step Glue (org.example.steps)                                 │  │
│  │  └─ Hooks Glue (org.example.hooks)                                │  │
│  └───────────────────────────────────────────────────────────────────┘  │
│                                  ↓                                      │
├─────────────────────────────────────────────────────────────────────────┤
│                      HOOKS LAYER (Lifecycle)                            │
│                          ↓                                              │
│  @BeforeAll                                                             │
│  ├─ ExecutionContext.initialize()  ┐                                    │
│  │                                  ├─ Create Report Dirs               │
│  └─ ExtentService.getInstance()     ┘                                   │
│                                                                         │
│  @Before (Per Scenario)                                                 │
│  ├─ MDC.put(testId, scenarioName)                                       │
│  ├─ WebDriver created via DriverManager                                 │
│  ├─ Navigate to base URL                                                │
│  └─ Report test node created                                            │
│                                                                         │
│  @After (Per Scenario)                                                  │
│  ├─ Capture Screenshot (on failure)                                     │
│  ├─ WebDriver.quit()                                                    │
│  └─ Report test node closed                                             │
│                                                                         │
│  @AfterAll                                                              │
│  └─ ReporterManager.flush() (Write HTML)                                │
├─────────────────────────────────────────────────────────────────────────┤
│                      CORE FRAMEWORK LAYER                               │
│                                                                         │
│  ┌────────────────┐    ┌────────────────┐    ┌────────────────┐        │
│  │  ConfigManager │    │  DriverManager │    │ ExtentService  │        │
│  │   (Singleton)  │    │   (ThreadLocal)│    │  (Singleton)   │        │
│  └────────────────┘    └────────────────┘    └────────────────┘        │
│         ↓                       ↓                      ↓                │
│  Properties Loading    WebDriver Lifecycle    Report Generation        │
│                                                                         │
│  ConfigKey → ConfigManager:                                             │
│  ├─ Load config-{env}.properties                                        │
│  ├─ Validate required keys                                              │
│  └─ Provide type-safe access                                            │
│                                                                         │
│  DriverManager → DriverFactory:                                         │
│  ├─ DriverFactory.create(browser, mode)                                 │
│  ├─ Configure WebDriver options                                         │
│  └─ Register event listeners                                            │
│                                                                         │
│  ExtentService:                                                         │
│  ├─ Create report instance                                              │
│  ├─ Add test nodes                                                      │
│  └─ Log steps and screenshots                                           │
├─────────────────────────────────────────────────────────────────────────┤
│                  TEST IMPLEMENTATION LAYER                              │
│                                                                         │
│  ┌──────────────┐    ┌──────────────┐    ┌────────────────┐            │
│  │ Feature File │    │    Steps     │    │ Page Objects   │            │
│  │  (.feature)  │    │(.java)       │    │ (.java)        │            │
│  └──────────────┘    └──────────────┘    └────────────────┘            │
│        ↓                     ↓                     ↓                     │
│    Gherkin Steps    → Step Methods      → BrowserActions                │
│                                                                         │
│  Scenario → @When/@Then/@Given                                          │
│         ↓                                                               │
│    AmazonSteps class                                                    │
│    ├─ userEntersInSearchBox(product)                                    │
│    ├─ userClicksOnSearchButton()                                        │
│    └─ searchResultsShouldBeDisplayed()                                  │
│         ↓                                                               │
│    AmazonHomePage (POM)                                                 │
│    ├─ enterSearchText(String)                                           │
│    ├─ clickSearchButton()                                               │
│    └─ isResultDisplayed()                                               │
│         ↓                                                               │
│    BrowserActions (Selenium Wrapper)                                    │
│    ├─ type(By, String)   [with explicit wait]                           │
│    ├─ click(By)          [with explicit wait]                           │
│    └─ isElementDisplayed(By)                                            │
│         ↓                                                               │
│    WebDriver (Selenium)                                                 │
├─────────────────────────────────────────────────────────────────────────┤
│                  SERVICE & UTILITY LAYER                                │
│                                                                         │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │ Services                                                         │   │
│  │ ├─ LogService          → Structured logging via SLF4J           │   │
│  │ ├─ ScreenshotService   → Capture and save screenshots           │   │
│  │ ├─ FailureHandler      → Capture failure context                │   │
│  │ ├─ ReportingService    → Report management                      │   │
│  │ └─ RetryTransformer    → Retry failed tests                     │   │
│  │                                                                  │   │
│  │ Utilities                                                        │   │
│  │ ├─ ScreenshotUtil      → Screenshot file operations             │   │
│  │ └─ Environment Enums   → Type-safe environment handling         │   │
│  └──────────────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────────────┤
│                    INFRASTRUCTURE LAYER                                 │
│                                                                         │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │ Selenium WebDriver                                               │   │
│  │ ├─ Chrome/Firefox/Edge (LOCAL)                                   │   │
│  │ ├─ Selenium Grid (GRID)                                          │   │
│  │ └─ Cloud Providers (CLOUD)                                       │   │
│  │                                                                  │   │
│  │ TestNG Framework                                                 │   │
│  │ ├─ Test execution engine                                         │   │
│  │ ├─ Listener support (RetryTransformer)                           │   │
│  │ └─ Parallel execution                                            │   │
│  │                                                                  │   │
│  │ Cucumber                                                         │   │
│  │ ├─ Scenario parsing                                              │   │
│  │ ├─ Step execution                                                │   │
│  │ └─ Report plugins                                                │   │
│  │                                                                  │   │
│  │ Extent Reports                                                   │   │
│  │ ├─ HTML report generation                                        │   │
│  │ ├─ Dashboard                                                     │   │
│  │ └─ Screenshot attachment                                         │   │
│  └──────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Core Components Architecture

### 1. **ConfigManager** (Singleton)

```java
ConfigManager
    ↓
            ├─
Loads config-{env}.properties
    ├─
Validates required
keys
    ├─
Resolves system
properties override
    └─
Provides type-

safe get(ConfigKey)

Properties:
env=qa
base.url=https://amazon.in
browser=chrome
execution.mode=LOCAL
implicit.wait=5
explicit.wait=10
retry.count=2
```

**Key Features**:

- 🔒 **Singleton Pattern** - Single instance per JVM
- 🔐 **Type-Safe** - ConfigKey enum prevents string typos
- 🔄 **Environment-Based** - Different configs per environment
- ✅ **Validation** - Ensures required keys exist

**Thread Safety**: Initialized during class loading (thread-safe)

---

### 2. **DriverManager** (ThreadLocal)

```java
DriverManager
    ↓
            ├─
Create driver
via DriverFactory
    ├─
Store in
ThreadLocal<WebDriver>
    ├─
Register BrowserEventListener
    └─
Manage driver
lifecycle

ThreadLocal<WebDriver> ={
Thread-1:
ChromeDriver instance,
Thread-2:
FirefoxDriver instance,
Thread-N:
EdgeDriver instance
}
```

**Key Features**:

- 🧵 **ThreadLocal** - Each thread has own driver
- 🔄 **Lazy Initialization** - Driver created on first access
- 🎛️ **Multi-Mode Support** - LOCAL, GRID, CLOUD
- 🌐 **Multi-Browser Support** - Chrome, Firefox, Edge
- 🧹 **Cleanup** - Automatic WebDriver quit

**Thread Safety**: ThreadLocal ensures isolation in parallel execution

---

### 3. **DriverFactory** (Factory Pattern)

```java
DriverFactory.create(browser, mode)
    ↓
            ├─
Switch on
ExecutionMode
    │  ├─LOCAL →

createLocal(browser)
    │  ├─GRID →

createRemote("http://localhost:4444")
    │  └─CLOUD →

createRemote("https://cloud-url")
    │
            ├─
Configure browser
options
    │  ├─Chrome:
        Add logging, disable
notifications,etc .
    │  ├─Firefox:
Same customizations
    │  └─Edge:
Same customizations
    │
            ├─
Register BrowserEventListener
    │  └─
Capture WebDriver
events
    │
            └─
Wrap with
EventFiringDecorator
        └─
Enhance with
event handling
```

**Browser Options Configuration**:

```java
ChromeOptions:
        ├─

LoggingPreferences(BROWSER level logs)
  ├─
Disable notifications
  ├─
Disable popups
  └─
Add arguments for

headless(if needed)
```

---

### 4. **ExtentService** (Singleton + Builder)

```java
ExtentService
    ↓
            ├─
Create ExtentReports
instance
    ├─
Configure HTML
reporter
    ├─
Setup with
ExecutionContext paths
    └─

Provide getInstance() for access

Report Structure:
Reports/
        ├─qa/2026/02/14/14_30_45/
        │  ├─Reports/
        │  │  ├─ index.

html(Main report)
    │  │  └─report-timestamp.html
    │  ├─Screenshots/
        │  │  └─screenshot-1-timestamp.png
    │  └─Logs/
        │     └─test-logs.log
```

**Test Node Creation Flow**:

```
@Before Hook
    ↓
Test.createTest(scenarioName)
    ↓
@When/@Then steps
    ↓
log(message, status)
    ↓
On failure: attachScreenshot()
    ↓
@After Hook
    ↓
test.assignStatus()
```

---

### 5. **ExecutionContext** (Singleton)

```java
ExecutionContext.initialize()
    ↓
            ├─
Generate path
structure:Reports/{env}/{year}/{month}/{day}/{time}
        ├─
Create directories if
not exist
    └─
Store paths
in static fields

Provides:
        ├─runRoot      →
Base execution
directory
    ├─reportsDir   →
Report HTML
location
    └─screenshotsDir →
Screenshot location
```

**Directory Creation**:

```
Reports/
├─ qa/
│  ├─ 2026/
│  │  ├─ 02/
│  │  │  ├─ 14/
│  │  │  │  ├─ 14_30_45/  ← Current execution
│  │  │  │  │  ├─ Reports/
│  │  │  │  │  ├─ Screenshots/
│  │  │  │  │  └─ Logs/
│  │  │  │  └─ 14_31_00/
│  │  │  └─ 15/
```

---

## 🔌 Design Patterns Used

### 1. **Singleton Pattern**

**Classes**: ConfigManager, DriverManager (thread-safe), ExtentService

```java
private static final ConfigManager INSTANCE = new ConfigManager();

public static ConfigManager getInstance() {
    return INSTANCE;
}

private ConfigManager() {
    // Initialization
}
```

**Benefits**:

- ✅ Single source of truth
- ✅ Memory efficient
- ✅ Thread-safe initialization

---

### 2. **ThreadLocal Pattern**

**Used in**: DriverManager for parallel execution

```java
private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

public static void setDriver(WebDriver webDriver) {
    driver.set(webDriver);
}

public static WebDriver getDriver() {
    return driver.get();
}
```

**Benefits**:

- ✅ Isolates data per thread
- ✅ Enables parallel test execution
- ✅ Prevents driver interference between threads

---

### 3. **Factory Pattern**

**Used in**: DriverFactory

```java
public static WebDriver create(String browser, ExecutionMode mode) {
    return switch (mode) {
        case LOCAL -> createLocal(browser);
        case GRID -> createRemote(browser, gridUrl);
        case CLOUD -> createRemote(browser, cloudUrl);
    };
}
```

**Benefits**:

- ✅ Encapsulates driver creation logic
- ✅ Supports multiple execution modes
- ✅ Easy to extend with new modes/browsers

---

### 4. **Page Object Model (POM)**

**Used in**: Page classes (AmazonHomePage)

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

**Benefits**:

- ✅ Decouples tests from UI elements
- ✅ Easy maintenance of element locators
- ✅ Reusable page interactions

---

### 5. **Decorator Pattern**

**Used in**: EventFiringDecorator (WebDriver wrapping)

```java
EventFiringDecorator<WebDriver> decorator = new EventFiringDecorator<>(listener);
WebDriver wrappedDriver = decorator.decorate(rawDriver);
```

**Benefits**:

- ✅ Intercepts WebDriver calls
- ✅ Logs events without modifying driver
- ✅ Enables listener registration

---

### 6. **Strategy Pattern**

**Used in**: Execution modes (LOCAL, GRID, CLOUD)

```java
public static WebDriver create(String browser, ExecutionMode mode) {
    return switch (mode) {
        case LOCAL -> createLocal(browser);      // Strategy 1
        case GRID -> createRemote(browser, url); // Strategy 2
        case CLOUD -> createRemote(browser, url);// Strategy 3
    };
}
```

**Benefits**:

- ✅ Encapsulates different execution approaches
- ✅ Runtime strategy selection
- ✅ Easy to add new strategies

---

## 📊 Dependency Injection & Lifecycle

### Implicit Injection (No Framework)

The framework uses constructor-based implicit injection:

```java
public class AmazonSteps {

    private final AmazonHomePage homePage = new AmazonHomePage();

    // homePage → extends BrowserActions
    //           → constructor calls DriverManager.getDriver()
    //           → WebDriver obtained from ThreadLocal
}
```

**Lifecycle**:

```
1. TestRunner instantiated
2. @BeforeAll → @Before (per scenario)
3. DriverManager.setDriver(driver) in Hooks
4. AmazonSteps instantiated
5. AmazonHomePage instantiated
6. BrowserActions constructor runs
7. DriverManager.getDriver() called
8. driver obtained from ThreadLocal
9. WebDriver ready for use
10. @After → WebDriver cleared from ThreadLocal
```

---

## 🔄 Parallel Execution Architecture

### ThreadLocal Isolation

```
Main Thread
    ↓
DataProvider.scenarios() → Object[][]
    ↓
TestNG Thread Pool
    ├─ Thread-1: Scenario A
    │  ├─ ThreadLocal<WebDriver> = ChromeDriver-1
    │  ├─ ThreadLocal<MDC> = TestID-1
    │  └─ Independent execution
    │
    ├─ Thread-2: Scenario B
    │  ├─ ThreadLocal<WebDriver> = FirefoxDriver-2
    │  ├─ ThreadLocal<MDC> = TestID-2
    │  └─ Independent execution
    │
    └─ Thread-N: Scenario N
       ├─ ThreadLocal<WebDriver> = EdgeDriver-N
       ├─ ThreadLocal<MDC> = TestID-N
       └─ Independent execution
```

**TestNG Configuration**:

```java

@DataProvider(parallel = true)
public Object[][] scenarios() {
    return super.scenarios();
}
```

**TestNG XML**:

```xml

<suite parallel="tests" thread-count="4">
```

---

## 🎯 Event Listening & Monitoring

### BrowserEventListener

```
BrowserEventListener (implements WebDriverEventListener)
    ├─ beforeNavigateTo(url)
    ├─ afterNavigateTo(url)
    ├─ beforeClickElement(element)
    ├─ afterClickElement(element)
    ├─ beforeChangeValueOfElement(element, keysToSend)
    ├─ afterChangeValueOfElement(element, keysToSend)
    └─ onException(throwable)

→ Logs all WebDriver actions
→ Captures exceptions
→ Provides traceability
```

### CucumberStepListener

```
CucumberStepListener (implements EventListener)
    ├─ stepFinished(TestStepFinished event)
    │  ├─ Capture step result
    │  ├─ Capture timing
    │  └─ Log to report
    └─ scenarioFinished(TestCaseFinished event)
       ├─ Calculate total time
       └─ Mark scenario status
```

---

## 🚨 Error Handling & Retry Strategy

### Retry Architecture

```
Test Execution
    ↓
Test FAILS
    ↓
RetryAnalyzer.retry(ITestResult)
    ├─ Check retry.count from config
    ├─ Get current retry attempt
    ├─ If attempts remaining → return true
    └─ Else → return false
    ↓
If retry = true:
    ├─ RetryTransformer reorders test
    ├─ Test re-executed
    └─ New result recorded
    ↓
If retry = false:
    ├─ Mark as FAILED
    ├─ ScreenshotService captures screenshot
    ├─ FailureHandler logs context
    └─ Report updated
```

**Retry State Management**:

```java
RetryState
    ├─testMethodName
    ├─

retryAttempt(0,1,2,...)
    ├─

maxRetries(from config)
    └─

shouldRetry()

boolean
```

---

## 📝 Configuration & Properties Resolution

### Property Resolution Order

```
System Property (highest priority)
    ↓
    -Dconfig.key=value
    ↓
    ConfigManager checks System.getProperty()
    ↓
    ↓ if not found
    ↓
Environment File (medium priority)
    ↓
    config-{env}.properties
    ↓
    ConfigManager loads from classpath
    ↓
    ↓ if not found
    ↓
ConfigKey Default (lowest priority)
    ↓
    ConfigKey.KEY.defaultValue()
    ↓
    ↓ if still not found and required
    ↓
Validation Error Thrown
```

**Example**:

```bash
# System property overrides everything
mvn clean test -Dbase.url=https://qa.amazon.in

# Falls back to config-qa.properties
base.url=https://www.amazon.in/

# Falls back to ConfigKey default
BASE_URL("base.url", null)
```

---

## 🔐 Thread Safety Guarantees

| Component        | Pattern                  | Thread Safety | Notes                             |
|------------------|--------------------------|---------------|-----------------------------------|
| ConfigManager    | Singleton + eager init   | ✅ Safe        | Initialized at class load         |
| DriverManager    | ThreadLocal              | ✅ Safe        | Each thread gets own driver       |
| ExtentService    | Singleton                | ✅ Safe        | Report service initialized once   |
| ExecutionContext | Singleton + synchronized | ✅ Safe        | Initialization synchronized block |
| WebDriver        | ThreadLocal wrapped      | ✅ Safe        | No cross-thread access            |

---

## 📈 Scalability Features

### Horizontal Scaling

```
Local Execution (Development)
    ↓
Selenium Grid (On-premises, multi-node)
    ↓
Cloud Services (BrowserStack, LambdaTest, AWS)
    ↓
Docker Containers (CI/CD pipelines)
    ↓
Kubernetes Clusters (Large-scale testing)
```

### Configuration for Scaling

```properties
# LOCAL - Single machine
execution.mode=LOCAL
browser=chrome
# GRID - Selenium Grid
execution.mode=GRID
grid.url=http://grid-server:4444
# CLOUD - Cloud provider
execution.mode=CLOUD
cloud.url=https://cloud-provider-url
cloud.username=user
cloud.api.key=key
```

---

## 🎓 Key Architectural Decisions

| Decision                | Rationale                            | Trade-offs                          |
|-------------------------|--------------------------------------|-------------------------------------|
| Singleton ConfigManager | Single source of configuration truth | Limited to one config per JVM       |
| ThreadLocal WebDriver   | Enable parallel execution safely     | More memory per thread              |
| Page Object Model       | Maintainable test code               | Extra layer of abstraction          |
| Extent Reports          | Rich HTML reports with visuals       | Requires report generation time     |
| Retry Mechanism         | Handle flaky tests automatically     | May hide real issues                |
| Enum-based ConfigKey    | Type-safe configuration              | Requires recompilation for new keys |

---

## 🔗 Integration Points

```
┌─────────────────────────────────────┐
│  External Systems                   │
│  ├─ Selenium Grid                   │
│  ├─ Cloud Providers                 │
│  ├─ CI/CD (Jenkins, GitHub Actions) │
│  └─ Report Repositories             │
└─────────────────────────────────────┘
            ↑
            │ HTTP/REST
            ↓
┌─────────────────────────────────────┐
│  Cucumber RealTime Framework        │
│  ├─ DriverFactory (creates drivers) │
│  ├─ ReporterManager (sends reports) │
│  └─ ConfigManager (reads config)    │
└─────────────────────────────────────┘
            ↑
            │
            ↓
┌─────────────────────────────────────┐
│  Local/Remote Browser Instances     │
└─────────────────────────────────────┘
```

---

**Architecture Document Version**: 1.0  
**Last Updated**: February 2026

