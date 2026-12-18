# Logistics API Automation (REST Assured + Java, Cucumber BDD)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for a freight REST API: rate quotes
by weight and zone, shipment creation with tracking numbers, the CREATED to IN_TRANSIT to DELIVERED
status lifecycle with invalid-transition handling, tracking events, validation, not-found and
unauthorised paths.

There is no public demo freight API, so the API contract is implemented as a **WireMock stub** that
ships inside the repository (`src/test/resources/wiremock/mappings`). The stub starts on a random
port at the beginning of the test run and the suite runs against it, which makes the build
self-contained and deterministic on CI. Point `base.url` at a real deployment to run the same
scenarios against it. The stub uses WireMock scenario states for the shipment lifecycle and response
templating to echo request values and compute prices.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call a service
class (the API equivalent of a page object) and share a per-scenario `ScenarioContext` through
PicoContainer. Every scenario's HTTP transcript is attached to the Cucumber report.

Matching UI frameworks for the logistics domain: `logistics-selenium-java` and `logistics-playwright-dotnet`.

## Features and scenarios (23)

| Feature (tag) | Scenario |
|---|---|
| rates (`@rates`) | A domestic quote is priced per kilogram |
| rates | An international quote uses the international rate |
| rates | A quote without a weight is rejected |
| rates | Calls without an API key are rejected |
| shipments (`@shipments`) | Creating a shipment returns a tracking number |
| shipments | Creating a shipment without a recipient is rejected |
| shipments | A shipment can be tracked by its number |
| shipments | An unknown tracking number returns 404 |
| shipments | A created shipment can be marked in transit and then delivered |
| shipments | A shipment cannot be delivered before it is in transit |
| shipments | Tracking events are listed in order |
| pickups (`@pickups`) | Scheduling a pickup returns a pickup id and a SCHEDULED status |
| pickups | A pickup in the past is rejected |
| pickups | A scheduled pickup can be cancelled |
| pickups | A collected pickup cannot be cancelled |
| pickups | An unknown pickup returns 404 |
| returns (`@returns`) | Requesting a return for a delivered shipment issues an RMA with a label |
| returns | A return cannot be requested before the shipment is delivered |
| returns | A return without a reason is rejected |
| returns | A return is fetched by its RMA number |
| returns | The warehouse receives a returned parcel only once |
| returns | A return for an unknown shipment returns 404 |
| returns | An unknown RMA number returns 404 |

Responses are also validated against JSON schemas in `src/test/resources/schemas`.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@shipments"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `embedded` (start the WireMock stub); any `https://...` targets a deployment |
| API key | `-Dapi.key` / `API_KEY` | `portfolio-demo-key` (what the stub expects in `X-Api-Key`) |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `30` |

Reports: `target/cucumber-reports/cucumber.html` (with the HTTP transcript per scenario) and
`cucumber.json`; TestNG output under `target/surefire-reports`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main` and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/freight/api/
  config/ConfigReader.java        config.properties + system property / env overrides
  client/ApiClient.java           base request specification (base URL, JSON, API key, log filter)
  client/TrafficLogFilter.java    records requests and responses for the report
  services/FreightService.java    rates, shipments, status updates, events
src/test/java/com/freight/api/bdd/
  hooks/Hooks.java                WireMock lifecycle, state reset, transcript attachment
  steps/                          CommonSteps, FreightSteps, PickupSteps
  support/ScenarioContext.java    per-scenario state (service, last response, remembered values)
  runners/TestRunner.java         Cucumber + TestNG runner
src/test/resources/
  features/                       rates, shipments, pickups
  schemas/                        rate, shipment, pickup, error
  wiremock/mappings/              the API stub (rates-shipments, shipment-lifecycle, pickups, unauthorized)
  config.properties
```
