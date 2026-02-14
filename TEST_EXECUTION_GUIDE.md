# Test Execution Steps Guide

**Author:** Hitesh Paliwal  
**Email:** paliwal.hitesh93@gmail.com  
**Date:** February 14, 2026

## 📋 Complete Test Execution Lifecycle

This document provides step-by-step guidance for running tests using the Cucumber RealTime framework.

---

## 🚀 Execution Methods Overview

| Method         | Use Case          | Complexity | Parallelization |
|----------------|-------------------|------------|-----------------|
| Maven CLI      | Local/CI/CD       | Easy       | ✅ Supported     |
| TestNG XML     | Batch execution   | Medium     | ✅ Supported     |
| IDE (IntelliJ) | Development       | Easy       | ✅ Supported     |
| TestNG Runner  | Programmatic      | Medium     | ✅ Supported     |
| Docker         | Containerized     | Hard       | ✅ Supported     |
| CI/CD Pipeline | Automated testing | Complex    | ✅ Supported     |

---

## 📌 Method 1: Maven Command Line Execution

### Prerequisites

```bash
# Verify Maven installation
mvn --version

# Expected output:
# Apache Maven 3.8.1 (or higher)
# Java version: 25 (or higher)
```

### Step 1: Navigate to Project Directory

```bash
cd C:\Users\LENOVO\Desktop\Demo\Cucumber_Demo\Cucumber_RealTime_1
```

### Step 2: Clean Build

```bash
mvn clean
```

**What happens**:

- ✅ Removes target/ directory
- ✅ Clears compiled classes
- ✅ Resets build state

### Step 3: Run All Tests

```bash
mvn test
```

**Detailed execution flow**:

```
1. Maven reads pom.xml
2. Downloads dependencies (if needed)
3. Compiles src/main/java → target/classes
4. Compiles src/test/java → target/test-classes
5. Copies resources (properties, features)
6. Executes Maven Surefire Plugin
7. Runs TestRunner class
8. Loads all feature files from src/test/resources/features
9. Matches steps to step definitions
10. Creates WebDriver instances
11. Executes scenarios
12. Generates Extent Reports
13. Test summary printed to console
```

**Console Output**:

```
[INFO] Scanning for projects...
[INFO] Building Cucumber_RealTime_1 1.0-SNAPSHOT
[INFO] 
[INFO] --- maven-clean-plugin:3.1.0:clean (default-clean) @ Cucumber_RealTime_1 ---
[INFO] Deleting C:\...\target
[INFO] 
[INFO] --- maven-compiler-plugin:3.11.0:compile (default-compile) @ ... ---
[INFO] Compiling 10 source files to C:\...\target\classes
[INFO] 
[INFO] --- maven-compiler-plugin:3.11.0:testCompile (default-testCompile) @ ... ---
[INFO] Compiling 5 source files to C:\...\target\test-classes
[INFO] 
[INFO] --- maven-surefire-plugin:3.1.2:test (default-test) @ ... ---
[INFO] Running org.example.runner.TestRunner
===== EXECUTION STARTED =====
===== EXECUTION FINISHED =====
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Step 4: Run with Specific Environment

```bash
mvn clean test -Denv=qa
```

**Configuration applied**:

- Loads `config-qa.properties`
- Base URL: `https://www.amazon.in/`
- Browser: Chrome
- Execution Mode: LOCAL

### Step 5: Run with Specific Browser

```bash
# Chrome
mvn clean test -Dbrowser=chrome

# Firefox
mvn clean test -Dbrowser=firefox

# Edge
mvn clean test -Dbrowser=edge
```

**Each browser**:

- Has its own WebDriver instance
- Uses independent configuration
- Creates separate browser window

### Step 6: Run with Specific Execution Mode

```bash
# Local execution (on your machine)
mvn clean test -Dexecution.mode=LOCAL

# Selenium Grid (requires grid running on localhost:4444)
mvn clean test -Dexecution.mode=GRID

# Cloud provider (requires configuration)
mvn clean test -Dexecution.mode=CLOUD
```

### Step 7: Combine Multiple Properties

```bash
mvn clean test \
  -Denv=qa \
  -Dbrowser=firefox \
  -Dexecution.mode=LOCAL \
  -Dimplicit.wait=10 \
  -Dexplicit.wait=15
```

### Step 8: Skip Test (Build Only)

```bash
mvn clean install -DskipTests
```

**Use cases**:

- Build artifact without testing
- Fix compilation errors first
- Prepare for manual testing

### Step 9: Verify Reports Generated

```bash
# On Windows, navigate to reports
cd Reports/qa/2026/02/14/14_30_45/Reports
start index.html

# Or use PowerShell
Invoke-Item "Reports/qa/2026/02/14/14_30_45/Reports/index.html"
```

---

## 📌 Method 2: TestNG XML Suite Execution

### Step 1: Verify TestNG Suite

**File**: `suites/testng.xml`

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Automation Suite" verbose="1">
    <test name="Cucumber Sequential Execution">
        <classes>
            <class name="org.example.runner.TestRunner"/>
        </classes>
    </test>
</suite>
```

### Step 2: Run with TestNG Suite

```bash
mvn clean test -Dsurefire.suiteXmlFiles=suites/testng.xml
```

### Step 3: Parallel Execution Setup

Modify `suites/testng.xml`:

```xml

<suite name="Automation Suite" parallel="tests" thread-count="4" verbose="1">
    <test name="Scenario Thread 1">
        <classes>
            <class name="org.example.runner.TestRunner"/>
        </classes>
    </test>
    <test name="Scenario Thread 2">
        <classes>
            <class name="org.example.runner.TestRunner"/>
        </classes>
    </test>
</suite>
```

**Run parallel suite**:

```bash
mvn clean test -Dsurefire.suiteXmlFiles=suites/testng.xml
```

### Step 4: Multiple Test Suites

Create `suites/smoke.xml`:

```xml

<suite name="Smoke Tests" verbose="1">
    <test name="Smoke">
        <classes>
            <class name="org.example.runner.TestRunner"/>
        </classes>
    </test>
</suite>
```

Run specific suite:

```bash
mvn clean test -Dsurefire.suiteXmlFiles=suites/smoke.xml
```

---

## 📌 Method 3: IDE Integration (IntelliJ IDEA)

### Step 1: Open Project in IntelliJ

```
File → Open → Select project directory
```

### Step 2: Index Project

IntelliJ automatically indexes:

- Java source files
- Resources
- Maven dependencies

### Step 3: Run All Tests

```
Right-click on TestRunner.java → Run 'TestRunner'
```

**Keyboard shortcut**: `Ctrl + Shift + F10`

### Step 4: Run Feature File

```
Right-click on amazon_search.feature → Run 'amazon_search.feature'
```

### Step 5: Run Single Scenario

```
Right-click on specific Scenario → Run 'Scenario Outline: Search...'
```

### Step 6: Debug Test

```
Right-click on TestRunner.java → Debug 'TestRunner'
```

**Features**:

- Set breakpoints in step definitions
- Inspect variables
- Step through code
- Watch expressions

### Step 7: Run with Configuration

Create Run Configuration:

```
Run → Edit Configurations → Click + → TestNG
```

**Setup**:

- Test class: org.example.runner.TestRunner
- VM options: -Denv=qa -Dbrowser=firefox
- Environment variables: JAVA_TOOL_OPTIONS=-Xmx1024m

**Run**: `Shift + F10`

### Step 8: Filter Tests by Tag

In IntelliJ, Cucumber supports tag filtering:

```
Right-click feature → Run with tags: @regression
```

---

## 📌 Method 4: Cucumber CLI Direct Execution

### Prerequisites

Maven Exec Plugin (already in pom.xml)

### Step 1: Run Cucumber CLI

```bash
mvn exec:java -Dexec.mainClass="io.cucumber.core.cli.Main" \
  -Dexec.args="src/test/resources/features \
              -g org.example.steps \
              -g org.example.hooks \
              --plugin pretty"
```

### Step 2: Run Specific Feature

```bash
mvn exec:java -Dexec.mainClass="io.cucumber.core.cli.Main" \
  -Dexec.args="src/test/resources/features/amazon_search.feature \
              -g org.example.steps \
              -g org.example.hooks"
```

### Step 3: Run with Tags

```bash
mvn exec:java -Dexec.mainClass="io.cucumber.core.cli.Main" \
  -Dexec.args="src/test/resources/features \
              -g org.example.steps \
              -g org.example.hooks \
              --tags '@regression and not @skip'"
```

---

## 📌 Method 5: Docker Container Execution

### Step 1: Create Dockerfile

**File**: `Dockerfile`

```dockerfile
FROM maven:3.9.5-eclipse-temurin-25

WORKDIR /app

# Copy entire project
COPY . .

# Install Chrome (for LOCAL execution)
RUN apt-get update && \
    apt-get install -y chromium-browser && \
    rm -rf /var/lib/apt/lists/*

# Build and run tests
RUN mvn clean test -Denv=qa -Dbrowser=chrome -Dexecution.mode=LOCAL

# Extract reports (optional)
CMD ["sh", "-c", "if [ -d 'Reports' ]; then cp -r Reports /output/; fi"]
```

### Step 2: Build Docker Image

```bash
docker build -t cucumber-automation:1.0 .
```

### Step 3: Run Docker Container

```bash
docker run \
  --name test-execution \
  -e ENV=qa \
  -e BROWSER=chrome \
  -v C:/reports:/output \
  cucumber-automation:1.0
```

### Step 4: Check Container Logs

```bash
docker logs test-execution
```

### Step 5: Copy Reports from Container

```bash
docker cp test-execution:/app/Reports ./reports
```

### Step 6: Clean Up

```bash
docker rm test-execution
```

---

## 📌 Method 6: CI/CD Pipeline Execution

### GitHub Actions

**File**: `.github/workflows/automation-tests.yml`

```yaml
name: Automation Tests

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]
  schedule:
    - cron: '0 2 * * *'  # Daily at 2 AM

jobs:
  test:
    runs-on: ubuntu-latest

    strategy:
      matrix:
        env: [ qa, uat ]
        browser: [ chrome, firefox ]
        exclude:
          - env: uat
            browser: firefox  # Skip UAT Firefox for speed

    steps:
      - uses: actions/checkout@v3

      - name: Set up Java
        uses: actions/setup-java@v3
        with:
          java-version: '25'
          distribution: 'temurin'

      - name: Cache Maven Dependencies
        uses: actions/cache@v3
        with:
          path: ~/.m2/repository
          key: ${{ runner.os }}-maven-${{ hashFiles('**/pom.xml') }}

      - name: Run Tests
        run: |
          mvn clean test \
            -Denv=${{ matrix.env }} \
            -Dbrowser=${{ matrix.browser }}

      - name: Upload Reports
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: test-reports-${{ matrix.env }}-${{ matrix.browser }}
          path: Reports/

      - name: Publish Report
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: extent-report
          path: Reports/**/Reports/index.html
```

**Run workflow**:

```
Push code → GitHub Actions triggers → Runs tests in parallel → Reports published
```

### Jenkins Pipeline

**File**: `Jenkinsfile`

```groovy
pipeline {
    agent any

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['qa', 'uat', 'prod'], description: 'Environment')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser')
        booleanParam(name: 'PARALLEL', defaultValue: true, description: 'Parallel Execution')
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-25-openjdk'
        MAVEN_HOME = '/usr/share/maven'
    }

    stages {
        stage('Checkout') {
            steps {
                git 'https://github.com/your-repo/cucumber-automation.git'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean install -DskipTests'
            }
        }

        stage('Run Tests') {
            steps {
                sh '''
                    mvn test \
                      -Denv=${ENVIRONMENT} \
                      -Dbrowser=${BROWSER}
                '''
            }
        }

        stage('Archive Reports') {
            steps {
                archiveArtifacts artifacts: 'Reports/**', allowEmptyArchive: true
            }
        }
    }

    post {
        always {
            junit testResults: '**/surefire-reports/**/*.xml', allowEmptyResults: true

            publishHTML([
                    reportDir  : "Reports/${ENVIRONMENT}",
                    reportFiles: 'Reports/index.html',
                    reportName : 'Extent Report'
            ])
        }

        success {
            echo "✅ Tests Passed!"
        }

        failure {
            echo "❌ Tests Failed!"
            emailext(
                    subject: "Test Failure - ${env.BUILD_NUMBER}",
                    body: "Check Jenkins for details",
                    to: "${TEST_EMAIL}"
            )
        }
    }
}
```

---

## 📌 Method 7: Command Chaining & Advanced Scenarios

### Run Tests & Generate Report Together

```bash
mvn clean test && \
  echo "Tests completed" && \
  start Reports\qa\2026\02\14\*/Reports\index.html
```

### Run Tests for Multiple Environments in Sequence

```bash
for /l %%i in (1,1,3) do (
  mvn clean test -Denv=qa
  mvn clean test -Denv=uat
  mvn clean test -Denv=prod
)
```

### Conditional Execution

```bash
mvn clean test -Denv=qa && (
  echo "QA tests passed"
  mvn clean test -Denv=uat
) || (
  echo "QA tests failed - stopping"
  exit 1
)
```

### Parallel Execution of Multiple Configurations

```bash
# Run 4 jobs in parallel
start mvn clean test -Denv=qa -Dbrowser=chrome
start mvn clean test -Denv=qa -Dbrowser=firefox
start mvn clean test -Denv=uat -Dbrowser=chrome
start mvn clean test -Denv=uat -Dbrowser=firefox
```

---

## 🔍 Execution Status Codes & Troubleshooting

### Maven Exit Codes

| Code | Meaning            | Action                   |
|------|--------------------|--------------------------|
| 0    | ✅ Success          | Tests passed             |
| 1    | ❌ Build failure    | Check compilation errors |
| 2    | ❌ Test failure     | Check test assertions    |
| 3    | ⚠️ Partial failure | Some tests failed        |

### Common Issues & Solutions

#### Issue 1: Chrome Driver Not Found

```
ERROR: driver.get(): org.openqa.selenium.SessionNotCreatedException
```

**Solution**:

```bash
# Download matching ChromeDriver from
# https://chromedriver.chromium.org/downloads

# Verify browser version
google-chrome --version

# Run with matching driver version
mvn clean test -Dbrowser=chrome
```

#### Issue 2: Explicit Wait Timeout

```
org.openqa.selenium.TimeoutException: Expected condition failed
```

**Solution**:

```bash
# Increase explicit wait
mvn clean test -Dexplicit.wait=20

# Or update config:
# src/main/resources/config/config-qa.properties
explicit.wait=20
```

#### Issue 3: WebDriver Already in Use

```
ERROR: Address already in use
```

**Solution**:

```bash
# Kill existing Java processes
taskkill /F /IM java.exe

# Or use specific port
mvn clean test -Dwebdriver.chrome.port=9999
```

#### Issue 4: Report Directory Permission Denied

```
java.nio.file.AccessDeniedException: Reports
```

**Solution**:

```bash
# Run as Administrator
# Or change report directory to user's temp folder
mvn clean test -Dreport.dir=%TEMP%/cucumber-reports
```

#### Issue 5: Feature File Not Found

```
io.cucumber.core.feature.AmbiguousFeatureRequest: 
No features found at [path]
```

**Solution**:

```bash
# Verify feature file exists
dir src\test\resources\features\*.feature

# Check feature file name has .feature extension
# Ensure path is correct in CucumberOptions
```

---

## 📊 Performance & Optimization

### Measure Execution Time

```bash
# Unix/PowerShell
Measure-Command {mvn clean test} | Select-Object TotalSeconds

# Expected: 30-60 seconds for full run
```

### Optimize Execution

**1. Skip TestNG Compilation**:

```bash
mvn test -DskipCompile
```

**2. Run Only Compiled Tests**:

```bash
mvn surefire:test
```

**3. Skip Network Calls (if using mock data)**:

```bash
mvn test -Dskip.network=true
```

**4. Parallel Execution Tuning**:

```xml

<suite parallel="tests" thread-count="4">
```

**5. Skip Screenshot on Pass**:

```bash
mvn test -Dscreenshot.on.pass=false
```

---

## 📈 Monitoring & Reporting

### Console Output Analysis

```bash
mvn clean test | tee test-output.log
```

**Key logs to look for**:

```
[INFO] Running org.example.runner.TestRunner
===== EXECUTION STARTED =====
[INFO] Tests run: 3
[INFO] Failures: 0
===== EXECUTION FINISHED =====
[INFO] BUILD SUCCESS
```

### Report Locations

```
Reports/
├─ qa/
│  └─ 2026/02/14/14_30_45/
│     ├─ Reports/index.html          ← Main report
│     ├─ Screenshots/*.png           ← Failure screenshots
│     └─ Logs/                       ← Execution logs
```

### Access Report

```bash
# Windows
explorer "Reports\qa\2026\02\14\14_30_45\Reports\index.html"

# PowerShell
Invoke-Item "Reports/qa/2026/02/14/14_30_45/Reports/index.html"

# Command line
cd Reports
dir /s *.html
```

---

## ✅ Best Practices for Test Execution

1. ✅ **Always run `mvn clean`** - Ensures fresh compilation
2. ✅ **Use meaningful property names** - Document what you're running
3. ✅ **Review reports after execution** - Check for hidden failures
4. ✅ **Run locally before CI/CD** - Catch issues early
5. ✅ **Parallel execution carefully** - Not all tests can run in parallel
6. ✅ **Monitor logs** - Early warning signs of issues
7. ✅ **Version control property changes** - Track configuration history
8. ✅ **Backup reports** - Archive important execution results

---

## 🎯 Execution Checklist

### Pre-Execution

- [ ] Java 25+ installed
- [ ] Maven 3.8+ installed
- [ ] Project imported in IDE
- [ ] Dependencies downloaded (`mvn install`)
- [ ] Browser installed locally
- [ ] Network connectivity verified
- [ ] Report directory writable

### Execution

- [ ] Run `mvn clean` first
- [ ] Verify build success
- [ ] Monitor console output
- [ ] Wait for completion
- [ ] Check reports generated

### Post-Execution

- [ ] Review Extent Reports
- [ ] Check screenshot captures
- [ ] Analyze logs for errors
- [ ] Archive results
- [ ] Clean up temporary files
- [ ] Document any issues

---

**Document Version**: 1.0  
**Last Updated**: February 2026

