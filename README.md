# Calley Teams Full Setup — Selenium + TestNG Automation

Automation project for the **Calley Teams machine test**, covering four
end-to-end scenarios with Page Object Model, data-driven inputs, and
ExtentReports HTML reporting.

---

## Project Structure

```
CalleyTeamsFullSetup/
├── src/
│   ├── main/
│   │   ├── java/pompages/
│   │   │   ├── BaseClass.java          ← WebDriver setup, helpers, ExtentReports
│   │   │   ├── RegistrationPage.java   ← POM: Registration page
│   │   │   ├── LoginPage.java          ← POM: Login page
│   │   │   ├── AgentPage.java          ← POM: Add-Agent page
│   │   │   ├── CSVUploadPage.java      ← POM: Power Import / CSV upload
│   │   │   └── DashboardPage.java      ← POM: Post-login dashboard
│   │   └── resources/
│   │       └── data.properties         ← All test data (URLs, credentials, etc.)
│   └── test/
│       ├── java/
│       │   ├── RegistrationTest.java   ← TC_REG_01
│       │   └── FullSetupTest.java      ← TC_LOGIN_01, TC_AGENT_01, TC_CSV_01
│       └── resources/
│           └── sample_contacts.csv     ← Sample CSV used in Power Import test
├── testng.xml                          ← TestNG suite definition
├── pom.xml                             ← Maven dependencies
└── README.md
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 11 or higher |
| Maven | 3.6+ |
| Google Chrome | Latest stable |
| IDE (optional) | IntelliJ IDEA / Eclipse |

> **WebDriverManager** is included as a dependency — it downloads the correct
> ChromeDriver automatically. No manual driver setup needed.

---

## Configuration

Edit **`src/main/resources/data.properties`** before running:

```properties
# Change these to a real test account
reg.email=your_test_email@mailinator.com
reg.password=YourPassword@123
login.email=your_test_email@mailinator.com
login.password=YourPassword@123
```

Set `headless=true` if you want to run without a visible browser window.

---

## Running the Tests

### Option 1 – Maven (recommended)
```bash
cd CalleyTeamsFullSetup
mvn clean test
```

### Option 2 – TestNG XML directly
```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

### Option 3 – IDE
1. Import as **Maven project**
2. Right-click `testng.xml` → **Run**

---

## Test Scenarios

| ID | Class | Description |
|----|-------|-------------|
| TC_REG_01 | `RegistrationTest` | Register new user + select Calley Teams plan |
| TC_LOGIN_01 | `FullSetupTest` | Login with valid credentials |
| TC_AGENT_01 | `FullSetupTest` | Add a new agent |
| TC_CSV_01 | `FullSetupTest` | Upload CSV via Call List > Power Import |

---

## Reports & Screenshots

- **HTML Report**: `test-output/ExtentReports/CalleyReport_<timestamp>.html`
- **Screenshots** (on failure): `test-output/screenshots/<TestName>_<timestamp>.png`

---

## Notes for Locator Updates

The XPath locators in each Page Object are **best-effort estimates** based on
common ASP.NET WebForms patterns. After inspecting the live DOM with browser
DevTools (`F12`), update any `By.*` locator that doesn't match.

Typical places to check:
- `BaseClass.java` — implicit/explicit wait timeouts
- `data.properties` — registration email (must be unique per run)
- Page Object `By` locators — match against live DOM IDs/XPaths
