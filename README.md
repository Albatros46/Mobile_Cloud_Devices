# Mobile Cloud Devices · Cucumber and Appium on BrowserStack

[![workflow](https://github.com/Albatros46/Mobile_Cloud_Devices/actions/workflows/mobile-cloud.yml/badge.svg)](https://github.com/Albatros46/Mobile_Cloud_Devices/actions/workflows/mobile-cloud.yml)
![Java 21](https://img.shields.io/badge/Java-21-blue)
![Cucumber 8.0](https://img.shields.io/badge/Cucumber-8.0-green)
![Appium 3.9](https://img.shields.io/badge/Appium-3.9-purple)
![BrowserStack App Automate](https://img.shields.io/badge/BrowserStack-App%20Automate-orange)

The same Cucumber scenarios run on a local Android emulator or on BrowserStack real devices, chosen with `-Dtarget=local` or `-Dtarget=browserstack`. This builds on my parallel-devices project: one device per scenario from a pool, and parallelism equals the device count.

## Local or cloud

| option | local | browserstack |
| --- | --- | --- |
| device source | adb serials, systemPort 8200+i | `-Dbrowserstack.devices`, default `Samsung Galaxy S23:13.0,Google Pixel 8:14.0` |
| parallelism | device count | min(devices, `-Dbrowserstack.parallel`, default 2 for a free trial) |
| app | `apps/mda-2.3.0-27.apk` installed by Appium | uploaded once per run to BrowserStack with `custom_id`, or reused with `-Dbrowserstack.app=bs://...` |
| server | Appium on `127.0.0.1:4723` | `https://hub.browserstack.com/wd/hub` |
| result | Cucumber report | Cucumber report + session marked passed/failed in the BrowserStack dashboard via `setSessionStatus` |

## Credentials

Credentials come only from the environment variables `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY`. A missing variable stops the run before any upload and names only the variable. `toString` of the configuration and the capabilities prints `***` for both. Upload errors show the HTTP status only. The session-status reason has credentials stripped and is capped at 250 characters. Never commit them. In CI they come from repository secrets.

## CI

- unit job
- emulator job (Android 15, all scenarios)
- gate job that only writes `run=true` or `run=false` depending on whether both secrets exist (values never printed)
- browserstack job runs `@smoke` only when the gate says true; otherwise it is skipped instead of failing (forks and repos without secrets stay green)

The BrowserStack dashboard needs a login. The job summary shows the build name.

## Status

- Unit tests: 48 green.
- 11 scenarios green on a local Android 15 emulator with `-Dtarget=local`.
- The BrowserStack path is covered by unit tests (capabilities, masking, upload parsing against a local HTTP server, status JSON) but has not yet run against real BrowserStack devices. It runs as soon as the account secrets are added.

## Unit tests

48 tests, tag `unit`:

- RunConfig (9): target parsing, fail-fast on missing env, masking
- CloudDevice (5): device list parsing
- AppUploader (7): response parsing from a fixture, reuse of `bs://` apps, upload against a loopback `HttpServer`, HTTP status-only errors
- SessionStatus (4): JSON escaping, credential stripping, length cap
- CloudCapabilities (2): `bstack:options` content, masking
- local device-pool tests (15): adb parsing, systemPorts, 8 threads on 3 devices, parallelism listener
- Secrets (3): both credentials removed from any text, null or blank input safe, text without secrets unchanged; used for session errors, startup logs and the session-status reason
- DriverFactory (3): a failed cloud session start is reported without the cause chain, with both credentials masked, on one line and without capabilities (a control run without the masking turned all three red)

## Run it

Local:

1. `npm ci`
2. `scripts\download-apps.ps1`
3. Start the emulator.
4. `npm run appium`
5. `mvn test -DexcludedGroups=unit -Dtarget=local`

Cloud (PowerShell). Placeholders only, not real values:

~~~powershell
$env:BROWSERSTACK_USERNAME="<user>"
$env:BROWSERSTACK_ACCESS_KEY="<key>"
mvn test -DexcludedGroups=unit -Dtarget=browserstack -Dcucumber.filter.tags=@smoke
~~~

Unit only: `mvn test -Dgroups=unit`.

Free-trial minutes are limited: the cloud job runs `@smoke` only.

## App and licence

Sauce Labs My Demo App 2.3.0 is a third-party app owned by Sauce Labs. It is not included in this repository and is downloaded from the official release page at test time, for testing purposes only. No licence file is published in its repository, so no redistribution rights are assumed. This project is not affiliated with Sauce Labs. "Sauce Labs" and "My Demo App" are trademarks of Sauce Labs, Inc.

BrowserStack is a trademark of BrowserStack Inc.; this project is not affiliated with or endorsed by BrowserStack.

For cloud runs the APK is uploaded to the user's own private BrowserStack account for testing only; it is not shared or redistributed. Use only an app you are entitled to test, keep the returned app id and custom id private, and follow the BrowserStack Terms of Service; free-trial minutes are limited. BrowserStack may also keep screenshots, logs or videos of each session in its dashboard: check them before publishing anything from there.

When a scenario fails, the report contains a screenshot and the page source of the app, for test diagnosis only.

## Structure

Code comments are in Turkish.

    src/test/java/com/servet/mobilebdd/
      RunCucumberTest.java
      cloud/AppUploader.java
      cloud/AppUploaderTest.java
      cloud/CloudCapabilities.java
      cloud/CloudCapabilitiesTest.java
      cloud/SessionStatus.java
      cloud/SessionStatusTest.java
      config/CloudDevice.java
      config/CloudDeviceTest.java
      config/RunConfig.java
      config/RunConfigTest.java
      config/Target.java
      device/AdbDevices.java
      device/AdbDevicesTest.java
      device/DeviceDiscovery.java
      device/DeviceParallelism.java
      device/DeviceParallelismTest.java
      device/DevicePool.java
      device/DevicePoolTest.java
      device/DeviceSlot.java
      driver/DriverFactory.java
      driver/World.java
      hooks/Hooks.java
      pages/AndroidIds.java
      pages/BasePage.java
      pages/CartPage.java
      pages/CatalogPage.java
      pages/LoginPage.java
      pages/ProductPage.java
      steps/LoginSteps.java
      steps/ShopSteps.java
    src/test/resources/features
    src/test/resources/fixtures/upload-response.json
    src/test/resources/junit-platform.properties
    scripts/
    .github/workflows/mobile-cloud.yml

## Next steps

A mobile framework that combines the POM, hybrid, parallel and cloud parts.
