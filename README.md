# ParaBank Automation

UI regression suite for the [ParaBank](https://parabank.parasoft.com/parabank/index.htm) demo banking application, built with Selenium 4, TestNG and the page object model.

18 tests across login, registration, accounts, transfers, bill pay and transaction search. The whole suite runs headless in about a minute with one command.

![Maven console output showing 18 tests passing](docs/images/test-run.png)

## What this is

ParaBank is a public demo site, so the tests never depend on a fixed balance or a fixed account number. They check relationships instead: that the Total row equals the sum of the listed balances, that an account row and its detail page show the same number, that the transfer confirmation names the amount and both accounts that were chosen, that a transfer just made can be found again by its exact amount.

That makes the suite stable against a site whose data other people are changing at the same time.

## Requirements

| Tool | Version used |
| --- | --- |
| JDK | 21 (the build targets `--release 21`) |
| Maven | 3.9.9 |
| Chrome | current stable, headless supported |
| Firefox | optional, set `-Dbrowser=firefox`; wired in `DriverFactory`, not exercised in CI |

No driver binaries are committed and no `webdrivermanager` dependency is needed: Selenium 4 resolves the correct driver through Selenium Manager on first run.

## Run it

```bash
mvn test
```

That is the whole setup. The suite runs headless Chrome by default and writes its report to `target/reports/ParaBank-Test-Report.html`.

Common variations:

```bash
mvn test -Dheadless=false        # watch the browser
mvn test -Dbrowser=firefox       # switch the driver
mvn test -Dsuite.file=smoke.xml  # point at another TestNG suite file
```

## What is covered

| Area | Tests | What is asserted |
| --- | --- | --- |
| Login and session | 4 | valid login lands on Accounts Overview; empty credentials show the exact documented message; a wrong password is rejected, reported on the page and creates no session; after logging out a protected page no longer serves account data |
| Registration | 3 | a new customer registers with generated data and is logged in straight away; mismatched confirmation password is rejected; a taken username is rejected |
| Accounts overview | 3 | every row holds a real account number and a parseable balance, with no duplicates; an account row opens the detail page with the same number and balance; the overview and the transfer page list exactly the same accounts; the Total row equals the sum of the balances |
| Transfers | 2 | a transfer between two of the customer's own accounts confirms the amount and both account numbers; a transfer with no amount creates nothing and leaves the balance unchanged |
| Bill pay | 3 | a payment completes and the confirmation names the payee, the amount and the source account; a missing payee name and mismatched account numbers are rejected with field-level messages |
| Transaction search | 2 | a transfer made during the test is found again by its exact amount, with a matching debit row; a date range search returns the transactions in that range |

Each test gets its own browser session and its own test data, so any test can run alone, in any order, and more than once.

### Deliberately not covered

- Visual regression and screenshot diffing.
- API-level tests. ParaBank exposes a REST layer under `services_proxy`, which is a separate project.
- Mobile viewports and responsive layout.
- Accessibility and performance.
- Open New Account, Request Loan, Update Contact Info and the forgot-login flow. They are reachable in the app but do not carry a behaviour the current tests do not already exercise.
- Cross-browser matrix in CI. `DriverFactory` builds Firefox too, but every run recorded here, and the CI job, is Chrome.

## Results

![Extent report showing all tests passed](docs/images/extent-report.png)

Every test writes a row into the Extent report with its class, the browser, the application URL, a screenshot of the final state and the outcome. Screenshots are also written to `target/reports/screenshots/` so they outlive the browser session.

A few of those screenshots, taken during the run:

| Accounts overview | Transfer confirmation |
| --- | --- |
| ![Accounts overview](docs/images/accounts-overview.png) | ![Transfer confirmation](docs/images/transfer-confirmation.png) |

| Bill payment confirmation | Find transactions by amount |
| --- | --- |
| ![Bill payment confirmation](docs/images/bill-payment-confirmation.png) | ![Find transactions](docs/images/find-transactions.png) |

## How the framework is put together

```
src/main/java/com/parabank/
  config/Config.java           reads config.properties, overridden by -D or env vars
  driver/DriverFactory.java    builds a configured browser per test
  model/                       Account, Customer, Money parsing
  pages/                       page objects, one per screen
    BasePage.java              explicit waits live here, and only here
src/main/resources/
  config.properties            base URL, browser, headless, timeouts, seeded account
src/test/java/com/parabank/
  base/BaseTest.java           one browser per test method, no shared state
  data/TestDataFactory.java    unique test data per run
  listeners/TestListener.java  writes real outcomes and screenshots into the report
  reporting/                   ExtentReports wiring and screenshot capture
  tests/                       the six test classes
testng.xml                     the suite, with the listener registered
```

### Decisions worth explaining

**No implicit wait, no `Thread.sleep`.** Every wait is an explicit condition on the thing the test needs next. The ParaBank screens fill their tables and drop-downs through AJAX after the HTML arrives, so waiting for a heading is not enough: `AccountsOverviewPage.waitUntilLoaded()` waits for the account rows, and `TransferFundsPage.waitUntilLoaded()` waits until both account drop-downs actually hold the customer's accounts.

**Locators use ids, names and visible text, never positions.** Where the app has a stable id (`#amount`, `#customer.username`) the page object uses it. Where it does not, it uses the field name (`By.name("payee.name")`). The bill pay phone field has a random id on every page load (`id="c7e9d1a3-..."`), which is exactly the case where an id-based locator breaks the next day.

**Test data is generated per run.** `TestDataFactory` builds a fresh username, SSN and amount for every run. The seeded `john` / `demo` account is used for login so that the login tests do not depend on the registration test having run first.

**Fresh browser per test method.** Slower, but a failure cannot contaminate the next test, and the suite can be split or parallelised later without rewriting anything.

**The suite is wired in the pom.** `maven-surefire-plugin` points at `testng.xml`. Without that block, `mvn test` finishes with `BUILD SUCCESS` and runs zero tests, because the class names do not match Surefire's default patterns. This project also keeps the class names in the `*Test` convention as a second line of defence.

**One report per run, one node per test.** `ReportManager` creates the Extent instance once and flushes it once, in the listener's `onFinish`. Each test's report node is held in a ThreadLocal, so a log line or a failure can never land on another test's node.

## Continuous integration

`.github/workflows/tests.yml` runs the suite on every push and pull request to `master` or `main`, on JDK 21 with a Maven cache, and uploads `target/reports` as a build artifact whether the run passed or failed.

The suite depends on the live public demo at `parabank.parasoft.com`, so a red build can mean the demo is down rather than that the code is broken. The job keeps the report artifact for exactly that reason. No secrets or environment variables are required.

## Known issues in the demo application

Found while writing the suite, reproduced on the public demo:

1. **A transfer with an empty amount returns the internal error page.** Submitting the transfer form with no amount shows `Error! An internal error has occurred and has been logged.` instead of the field-level message the same page already contains in its markup. The transfer is not created and the balance does not change, which is what `transferWithoutAmountCreatesNoTransfer` asserts.
2. **A protected page does not redirect after logout.** The session is invalidated correctly, but opening `overview.htm` afterwards returns an error page rather than sending the visitor back to the login form. The test asserts the part that matters, that no account data is served.
3. **The registration form can return a server error page.** Posting the registration form with several required fields empty returns `Error!` rather than field-level validation. The suite does not assert on this path.
4. **A rejected login returns the application error page.** Since December 2026 the demo answers a wrong username or password with HTTP 500 and `Error! An internal error has occurred and has been logged.` instead of the message `The username and password could not be verified.` that its own markup documents. The login test accepts exactly those two outcomes and fails on any other wording, so a further change is still caught.

## Notes on the demo data

The public demo is shared. Accounts carry balances left behind by other people, including some that are clearly nonsense, and booking ids change when the demo is reset. That is why no test asserts an absolute balance, and why the suite reads its own state before it acts on it.
