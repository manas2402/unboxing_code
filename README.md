# Flipkart Cart Flow Automation

Java 17, Maven, Playwright, TestNG. Page Object Model with reusable components.

## Run
    mvn test
    mvn test -Dheadless=true -Dbrowser=chromium
    mvn test -Dexpected.total.results=9,664

`browser=chrome` (default) uses the installed Google Chrome. Playwright downloads its own browsers on first use.
On failure, screenshots are attached to the Allure report and a trace is saved in `target/evidence`.
Report: `allure serve target/allure-results` (needs the Allure CLI).
CI: `.github/workflows/tests.yml`. The live site may block or vary for CI machines.
View a trace: drop the zip onto https://trace.playwright.dev

## Optional login
    mvn test "-Dlogin.mobile=<your 10-digit number>"
Type the OTP in the browser within 2 minutes.

## Structure
    src/main/java/com/manas/flipkart
      config/      ConfigReader         properties + -D overrides
      factory/     PlaywrightFactory    browser lifecycle (BrowserKind: per-browser launch)
      pages/       BasePage, Home, SearchResults, Product, Cart
      components/  BaseComponent, LoginPopup, SearchBar, CompareTray, RemoveDialog
      model/       Product (record)
      utils/       TextUtils
    src/test/java/com/manas/flipkart
      base/        BaseTest             setup, teardown, failure evidence
      data/        SearchData           TestNG data provider
      tests/       CartFlowTest         the end-to-end scenario

## OOP concepts
| Concept       | Where |
|---------------|-------|
| Abstraction   | `BaseComponent`, `BasePage`, `BaseTest` |
| Inheritance   | Pages and components extend the base classes |
| Encapsulation | Locators are private; tests call intent methods |
| Composition   | `HomePage` has a `LoginPopup` and `SearchBar` |
| Polymorphism  | `BrowserKind.launch` and `BasePage.loadedIndicator` overrides |

## Scenario coverage
| Requirement | Implementation |
|-------------|----------------|
| Open site, close login popup, search | `HomePage` |
| Result count message | `SearchResultsPage.resultSummary` |
| Compare 10th and 11th phone | `addToCompare`, `CompareTray` |
| Open 10th phone, add to cart, "Going to cart" | `openProduct`, `ProductPage` |
| Item in cart, Total Amount | `CartPage` |
| Quantity +1 and message | `CartPage.increaseQuantity` |
| Remove dialog, messages, empty cart | `RemoveDialog`, `CartPage` |

## Assumptions
- The result count is live data, so the exact total is checked only when `expected.total.results` is set.
- "Total Amount" is compared with the listing price. Platform or delivery fees will make this check fail,
  which is reported as a soft assertion.
- The login popup does not always appear and is closed only when shown.
