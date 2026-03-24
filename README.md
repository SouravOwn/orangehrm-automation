# OrangeHRM UI Automation — QA Assignment

> **Login & Dashboard Verification** using Selenium Java with POM, Allure, and HTML/PDF Reporting

---

## 📋 Assignment Summary

| Attribute | Details |
|-----------|---------|
| **Application Under Test** | [OrangeHRM Demo](https://opensource-demo.orangehrmlive.com) |
| **Credentials** | Admin / admin123 |
| **Framework** | Selenium WebDriver 4.x + TestNG |
| **Architecture** | Page Object Model (POM) |
| **Reports** | Allure + ExtentReports (HTML) + iText (PDF) |

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| **Java JDK** | 11 or above |
| **Maven** | 3.8+ |
| **Chrome Browser** | Latest stable |
| **Allure CLI** (optional, for HTML report) | 2.x |

### Install Allure CLI (optional)
```bash
# macOS
brew install allure

# Windows (Scoop)
scoop install allure

# Linux
sudo apt-get install allure
```

---

## 🗂️ Project Structure

```
orangehrm-automation/
├── src/
│   ├── main/java/com/orangehrm/
│   │   ├── base/
│   │   │   └── BaseTest.java          ← WebDriver setup, teardown, screenshot on failure
│   │   ├── pages/
│   │   │   ├── LoginPage.java         ← All login locators and actions
│   │   │   └── DashboardPage.java     ← Widget locators and verification methods
│   │   └── utils/
│   │       ├── ConfigReader.java      ← Reads URL and credentials from config.properties
│   │       ├── ExtentReportManager.java ← ExtentReports lifecycle manager
│   │       ├── PdfReportGenerator.java  ← HTML-to-PDF using iText
│   │       └── ScreenshotUtil.java    ← Capture and attach screenshots on failure
│   └── test/
│       ├── java/com/orangehrm/tests/
│       │   └── LoginTest.java         ← TestNG test class (no locators here)
│       └── resources/
│           ├── config.properties      ← URL, credentials, timeouts
│           ├── allure.properties      ← Allure output directory
│           └── log4j2.xml             ← Logging configuration
├── allure-results/                    ← Allure raw results (commit this)
├── reports/
│   ├── extent-report.html             ← ExtentReports HTML (commit this)
│   └── test-report.pdf                ← PDF report (commit this)
├── screenshots/                       ← Failure screenshots
├── logs/                              ← automation.log
├── testng.xml                         ← TestNG suite (runnable from root)
└── pom.xml                            ← Maven build file
```

---

## 🧪 Test Cases

| # | Test | Description | Assertions |
|---|------|-------------|-----------|
| TC-01 | Login Page Title & Logo | Verify page loads correctly | Title = "OrangeHRM", logo visible, form visible |
| TC-02 | Successful Login | Admin login → dashboard redirect | URL contains `/dashboard`, top nav visible |
| TC-03 | Dashboard Widgets | All 5 widgets present | Time at Work, My Actions, Quick Launch, Buzz Latest Posts, Employees on Leave |
| TC-04 | Invalid Credentials | Error message verification | Error = "Invalid credentials", user stays on login page |
| TC-05 | Blank Credentials | Field validation messages | "Required" shown below both fields, no server redirect |

---

## 🚀 Running Tests

### 1. Run All Tests
```bash
mvn clean test
```

### 2. Run with Specific Browser
```bash
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge
```

### 3. Run Headless
Set `headless=true` in `src/test/resources/config.properties`, then:
```bash
mvn clean test
```

### 4. Run Specific Test Method
```bash
mvn clean test -Dtest=LoginTest#TC01_verifyLoginPageTitleAndLogo
```

---

## 📊 Generating Reports

### Allure Report (HTML)
```bash
# Option A: Via Maven plugin (generates in target/site/allure-maven-plugin)
mvn allure:report

# Option B: Serve locally (auto-opens browser)
allure serve allure-results/

# Option C: Generate static report from allure-results/
allure generate allure-results/ --clean -o allure-report/
allure open allure-report/
```

### ExtentReports HTML
Generated **automatically** at `reports/extent-report.html` after test run.

### PDF Report
Generated **automatically** at `reports/test-report.pdf` after test run (converted from HTML).

### Full Pipeline (run tests + all reports)
```bash
mvn clean test && mvn allure:report
```

---

## 📁 Deliverables (Committed to Repo)

- [x] `allure-results/` — raw Allure result files
- [x] `reports/extent-report.html` — ExtentReports HTML
- [x] `reports/test-report.pdf` — PDF report
- [x] `testng.xml` — runnable suite from root
- [x] `screenshots/` — failure screenshots (if any)
- [x] `README.md` — this file

---

## 🔧 Configuration

Edit `src/test/resources/config.properties`:

```properties
app.url=https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
app.valid.username=Admin
app.valid.password=admin123
browser=chrome
headless=false
explicit.wait=20
```

---

## 📐 POM Architecture Rules

- ✅ **LoginPage.java** — all login locators and actions
- ✅ **DashboardPage.java** — widget locators and verification methods
- ✅ **LoginTest.java** — TestNG test class, **zero locators**
- ✅ **BaseTest.java** — WebDriver setup, teardown, screenshot on failure
- ✅ **ConfigReader.java** — reads URL and credentials from config.properties
- ✅ **ScreenshotUtil.java** — captures and attaches screenshots on failure
- ✅ No hardcoded URLs, credentials, or XPaths in test classes
- ✅ Explicit Waits only (no Thread.sleep in production code)

---

## 🛠️ Tech Stack

| Component | Library | Version |
|-----------|---------|---------|
| Language | Java | 11+ |
| Browser Automation | Selenium WebDriver | 4.18.1 |
| Driver Management | WebDriverManager | 5.7.0 |
| Test Framework | TestNG | 7.9.0 |
| Allure Reports | allure-testng | 2.25.0 |
| HTML Reports | ExtentReports | 5.1.1 |
| PDF Reports | iText html2pdf | 4.0.5 |
| Logging | Log4j2 | 2.22.0 |
| Build | Maven | 3.8+ |

---

## 📝 Notes

- WebDriverManager handles Chrome/Firefox/Edge driver binary downloads automatically — no manual driver setup needed.
- Screenshots are saved to `screenshots/` and attached to both Allure and Extent reports on test failure.
- The PDF report is generated from the Extent HTML report using iText's html2pdf library.
- All waits use `WebDriverWait` (Explicit Waits) — no implicit waits or `Thread.sleep` except where necessary for JavaScript rendering.
