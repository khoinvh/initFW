# BaseFW – Selenium Java test automation framework

UI test framework built on **Selenium 4, Java 11+, TestNG, AssertJ and Allure**, using the Page Object Model.

- One browser per test, so tests run **in parallel** safely (ThreadLocal driver)
- **Chrome, Firefox, Edge, Safari**, local or on **Selenium Grid**; headless for CI
- Smart elements (`BaseElement`) that wait, re-find stale elements and log every action, so there is **no `Thread.sleep`**
- **Allure report** with steps, plus a **screenshot on every failure**
- Automatic **retry** of failed tests (configurable)
- Ready-made **CI**: GitHub Actions, GitLab CI and Jenkins

## Requirements

- JDK 11 or newer
- A browser (Chrome by default). Drivers are downloaded automatically by Selenium Manager.
- Maven is optional: use the bundled wrapper `./mvnw` (Windows: `mvnw.cmd`).

## Run

```bash
./run-tests.sh                                # regression + Allure report with History (recommended)
./run-tests.sh --open -Dsuite=testng-smoke.xml  # any -D option passes through; --open shows the report
./mvnw test                                   # full regression (testng.xml), no report step
./mvnw test -Dsuite=testng-smoke.xml          # smoke tests only
./mvnw test -Dbrowser=firefox -Dheadless=true # other browser, no window
./mvnw test -Dbase.url=https://staging.example.com
./mvnw test -Dtest=LoginTest                  # one class
```

Open the report:

- **`reports/<run-id>/index.html`**, made by `run-tests.sh` for every run (the last 20 are kept), with a
  copy of the latest at `target/allure-report/index.html`. Each is a single self-contained HTML file:
  double-click it, e-mail it or attach it to a ticket; no server needed.
- `./mvnw allure:serve`: builds the report and serves it on a local port.

Use `clean` (run-tests.sh does) so results of an earlier run are not mixed into the report.

### History: when did a test start failing?

Open a test, then the **History** tab: every earlier run is listed with its status and time.
Click a run to open **that run's report on the same test**, with its steps, error, screenshot and log.
Walk back until it turns green to find the first failing run.

How it works: `scripts/make-report.sh` (called by `run-tests.sh` and by CI) keeps the history data in
`./allure-history` (outside `target/`, so `clean` does not delete it), names each run and stores the link
to its report in Allure's `executor.json`. Links are relative (`../<run-id>/index.html`), so the whole
`reports/` folder can be zipped, moved or put on a web server and the links still work.

To try it: `./run-tests.sh` twice, then `./run-tests.sh -Ddemo.fail=true` (FailDemoTest starts failing).

Each test in the report has its own **Execution log**, and failed tests also get a **screenshot**,
both in the test body. The **Environment** box shows browser, base URL, Grid and OS.
Other outputs: screenshots of failures in `target/screenshots`, the full debug log in `target/logs/test.log`.

## Configuration

Defaults live in `src/test/resources/config.properties`. Any key can be overridden with `-Dkey=value` or an environment variable (upper case, dots become underscores: `BASE_URL`, `REMOTE_URL`).

| Key | Default | Meaning |
|---|---|---|
| `base.url` | the-internet demo | Application under test |
| `browser` | `chrome` | `chrome`, `firefox`, `edge`, `safari` |
| `headless` | `false` | Run without a visible window |
| `window.size` | `1920,1080` | Browser size |
| `remote.url` | empty | Selenium Grid URL; empty = local browser |
| `timeout.explicit` | `20` | Seconds to wait for elements |
| `timeout.pageload` | `60` | Seconds to wait for a page load |
| `retry.count` | `1` | Re-runs of a failed test before it counts as failed |

## Suites

| File | What it runs |
|---|---|
| `testng.xml` | Group `regression` (every test unless tagged `wip`), methods in parallel (4 threads) |
| `testng-smoke.xml` | Group `smoke` |
| `testng-cross-browser.xml` | Smoke on Chrome, Firefox and Edge at the same time |

Change parallelism with `thread-count` in the suite file.

## Selenium Grid (Docker)

```bash
docker compose up -d                                  # hub + Chrome, Firefox, Edge nodes
./mvnw test -Dremote.url=http://localhost:4444
./mvnw test -Dsuite=testng-cross-browser.xml -Dremote.url=http://localhost:4444
docker compose down
```

Watch the browsers live at http://localhost:4444.

## File upload

```java
fileInput.uploadFile(FileHelper.testFile("invoice.pdf"));          // file in src/test/resources/files
fileInput.uploadFile(FileHelper.createTempFile("a.csv", "id\n1"));  // generated file
fileInput.uploadFile(fileA, fileB);                                 // several files (input with "multiple")
```

`uploadFile` types the absolute path into the `<input type="file">`, so no OS file dialog opens.
A hidden input (custom upload buttons) is made visible first. On a Grid, the file is sent from the test
machine to the node automatically (DriverFactory sets a `LocalFileDetector`).
Example: `UploadPage` / `UploadTest`.

## 100 sample tests

`scripts/generate_sample_tests.py` generates 100 tests in `com.demo.generated` (10 classes of different
sizes, durations from about 3 s to 45 s, about 10% failing: 8 with a wrong value, 2 with a missing
element). Use them to try sharding, the Grid and the report at scale:

    ./run-tests.sh -Dsuite=testng-sample.xml -Dheadless=true
    ./run-tests.sh -Dsuite=testng-sample.xml -Dshard=1/3

Change the count, fail rate or seed: `python3 scripts/generate_sample_tests.py --count 200 --fail-rate 0.05`.
They are not part of `testng.xml`; delete the package and the suite before delivering to a client.

## Splitting tests over several machines

`-Dshard=<n>/<total>` makes a run keep only its share of the tests. Run the same command on every
machine with 1/3, 2/3, 3/3: each test class runs on exactly one machine (classes are spread so each
machine gets about the same number of tests). Merge the machines' `target/allure-results` folders and
build one report with `RESULTS=<merged-folder> scripts/make-report.sh`.

The GitHub Actions workflow does exactly this on 3 VMs, each with its own Grid (hub + 2 Chrome nodes),
then merges the results into one report. To use more machines, change `SHARDS` and the matrix.

## Project structure

```
src/main/java/com/basefw/         framework (reusable across projects)
  config/Configuration            reads config.properties + overrides
  driver/BrowserType              browser options (headless, size...)
  driver/DriverFactory            local or remote WebDriver
  driver/DriverManager            one driver per thread
  core/BaseElement                waits, re-finds, logs every action
  pages/BasePage                  parent of all page objects
  tests/BaseTest                  opens/closes the browser, screenshot on failure
  listeners/                      default group + retry, Allure log/screenshot, environment
  utils/                          logging, waits, JS, screenshots
src/test/java/com/demo/           example project
  pages/                          LoginPage, SecureAreaPage, DynamicLoadingPage
  tests/                          LoginTest, DynamicLoadingTest
src/test/resources/config.properties
```

## Adding a test

1. **Page object** in `src/test/java/.../pages`: declare elements, expose user actions.

```java
public class SearchPage extends BasePage {
    private final BaseElement searchBox = new BaseElement(By.name("q")).setName("Search box");
    private final BaseElement results   = new BaseElement(By.id("results")).setName("Results");

    @Step("Search for {text}")
    public SearchPage search(String text) {
        open("/search");
        searchBox.setText(text);
        searchBox.sendKeys(Keys.ENTER);
        results.waitLib().waitForDisplay();
        return this;
    }

    public String getResultsText() {
        return results.getText();
    }
}
```

2. **Test** extending `BaseTest`. Every test is in **regression** automatically, so a plain `@Test`
   is enough; tag only extra groups such as `smoke`:

```java
public class SearchTest extends BaseTest {
    @Test(groups = "smoke")   // smoke + regression; plain @Test = regression only
    public void searchShowsResults() {
        String text = new SearchPage().search("selenium").getResultsText();
        assertThat(text).contains("selenium");
    }
}
```

   A test you are still writing can be kept out of regression with `@Test(groups = "wip")`.

3. Put the test's package in the suite file (`<package name="..."/>`) if it is a new package.

### Tips

- Never use `Thread.sleep`. Use `element.waitLib().waitForDisplay()`, `waitForNotDisplay()`, `waitContainsText(...)`, or `waitForSpinning(appear, disappear)` for loaders.
- `isDisplayed()` / `isDisplayed(seconds)` return `false` instead of throwing, so they are safe in `if` checks.
- Prefer `id`, `name`, `data-testid` or short CSS selectors over long XPaths.
- Each test must be independent: it gets a fresh browser and should create its own data.

## CI

| System | File | Notes |
|---|---|---|
| GitHub Actions | `.github/workflows/ui-tests.yml` | Runs on push to master, PRs, or the "Run workflow" button (pick suite, make the demo test fail). 3 VMs, each starts a Grid and runs 1/3 of the tests; a last job merges the results into one Allure report. Download the `allure-reports` artifact and open `index.html`; History links to the last 20 runs. |
| GitLab CI | `.gitlab-ci.yml` | Uses a Selenium standalone Chrome service. JUnit results show in merge requests. |
| Jenkins | `Jenkinsfile` | Parameters for suite, browser, Grid URL and base URL. Publishes JUnit results and an Allure report if the Allure plugin is installed. |
