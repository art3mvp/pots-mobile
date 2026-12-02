# Pots mobile

Android and iOS app for [pots-platform](https://github.com/art3mvp/pots-platform), a goal-based
investing platform. The app is written once in Kotlin Multiplatform, with the user interface shared
through Compose Multiplatform.

This is a personal learning project. It is not a real financial product.

## Modules

| Module | Contents |
| --- | --- |
| `androidApp` | Android entry point: the application and its single activity. |
| `iosApp` | Xcode project: a SwiftUI app that hosts the shared user interface. |
| `composeApp` | Shared screens, view models and navigation. Builds the `ComposeApp` framework for iOS. |
| `designsystem` | Theme (colours, typography, shapes), reusable components and their screenshot tests. |
| `shared/domain` | Models (`Money`, `Pot`, `Deposit`, `Order`, `Portfolio`), repository interfaces and rules in plain Kotlin. |
| `shared/data` | Repository implementations over the backend's REST API with Ktor: DTOs, mapping, errors, retries. |
| `architecture-tests` | Konsist tests that check the dependency rules between the modules above. |

`composeApp` depends on `designsystem`, `shared/domain` and `shared/data`. `shared/data` depends on
`shared/domain`, which depends on nothing.

## Talking to the backend

The app reaches every service of pots-platform through its API gateway, so it is configured with
one base URL. Three things about the backend shape the client:

- **Money is never a floating point number.** The backend sends amounts as decimal text. `Money`
  holds them as whole minor units (pence), the same way the backend stores them.
- **Writes are idempotent.** Every `POST` that creates something carries an `Idempotency-Key`.
  The key is created once per form, so a retry after a timeout or a double tap cannot create a
  duplicate. That also makes it safe for the HTTP client to repeat a failed request by itself.
- **Deposits and orders complete in the background.** The backend answers `202 Accepted` and
  finishes the work through events. `pollUntil` asks again, 1 s apart at first and up to 5 s,
  until the status is final or the screen goes away.

Errors arrive as problem details (RFC 9457) and are turned into a small set of domain errors
(`BackendException`), so no screen ever sees an HTTP status or a class of the HTTP library.

## Design system

The look is defined once in `designsystem` and used by every screen: a warm palette (cream
background, dark brown text, soft green for the main action), serif headings over sans-serif body
text, and a dark variant built from the same colours. A test checks that every text and background
pair meets the WCAG AA contrast ratio.

| Light | Dark |
| --- | --- |
| <img src="designsystem/src/androidHostTest/screenshots/gallery_light.png" width="260" alt="Component gallery, light theme"> | <img src="designsystem/src/androidHostTest/screenshots/gallery_dark.png" width="260" alt="Component gallery, dark theme"> |

The bundled fonts, Source Serif 4 and Open Sans, are used under the SIL Open Font License; the
licence texts are in `designsystem/licenses`.

## Screens

Every screen is a stateless composable that draws a state object, plus a view model that produces
it (`Loading`, `Content` or `Error`) from the domain's repositories. Dependencies are wired with
Koin in the `di` package, the only part of the app that knows the data layer.

| Welcome | Home | Create a pot | Pot | Pot, dark |
| --- | --- | --- | --- | --- |
| <img src="composeApp/src/androidHostTest/screenshots/welcome_light.png" width="200" alt="Welcome screen with the two account types"> | <img src="composeApp/src/androidHostTest/screenshots/home_pots_light.png" width="200" alt="Home screen with the total value and two pots"> | <img src="composeApp/src/androidHostTest/screenshots/create_pot_light.png" width="200" alt="Form to create a pot"> | <img src="composeApp/src/androidHostTest/screenshots/pot_detail_light.png" width="200" alt="Pot screen with value, investments and activity"> | <img src="composeApp/src/androidHostTest/screenshots/pot_detail_dark.png" width="200" alt="Pot screen in the dark theme"> |

### Paying money in

A deposit is the first journey that the backend finishes in the background, so its screen is a
small state machine: amount, bank approval, waiting, result.

| Amount | Bank approval | Result |
| --- | --- | --- |
| <img src="composeApp/src/androidHostTest/screenshots/deposit_amount_light.png" width="200" alt="Form asking how much to pay in, with the ISA allowance that is left"> | <img src="composeApp/src/androidHostTest/screenshots/deposit_bank_light.png" width="200" alt="Demo Bank asking to approve or decline the payment"> | <img src="composeApp/src/androidHostTest/screenshots/deposit_settled_light.png" width="200" alt="Confirmation that the money is in the pot"> |

- The app asks the backend for the deposit, then polls until the bank has a payment to approve.
- With a real bank the approval happens in the bank's own app. Here a "Demo Bank" step stands in
  for it and calls the simulated bank of pots-platform.
- After the answer the app polls until the deposit is settled or failed. If that takes longer than
  a minute, or the connection drops, the app stops watching and says the payment is still on its
  way: the deposit completes on the backend either way and shows up on the pot.
- For an ISA the form shows what is left of the yearly allowance and stops an amount over it before
  anything is sent. The backend checks again on every deposit, which is the check that counts.

### Investing

| Order | Sell, dark | Confirmation |
| --- | --- | --- |
| <img src="composeApp/src/androidHostTest/screenshots/invest_buy_light.png" width="200" alt="Order form: buy or sell, the fund, the number of units, an estimate and the dealing date"> | <img src="composeApp/src/androidHostTest/screenshots/invest_sell_error_dark.png" width="200" alt="Order form in the dark theme, refusing to sell more units than the pot holds"> | <img src="composeApp/src/androidHostTest/screenshots/invest_placed_light.png" width="200" alt="Confirmation of an order with its dealing date"> |

- Orders deal once per working day, at 14:00 London time. The form says when an order placed now
  would deal, with the same rule as the backend (`DealingCalendar`); the confirmation shows the
  date the backend gave it.
- The price of an order is only known when it deals, so the form shows an estimate at the latest
  price and says so.
- The backend takes any well-formed order. The form checks what the pot can cover first: a buy
  against its cash at the latest price, a sell against the units it holds.
- An order can wait hours for its window, so the form does not wait for it. The pot screen does:
  while a deposit or an order is unfinished it fetches the pot again, 2 s apart at first and up to
  15 s, and stops when the screen goes out of view.

### Settings

| Settings | Another backend, dark |
| --- | --- |
| <img src="composeApp/src/androidHostTest/screenshots/settings_light.png" width="200" alt="Settings: appearance, backend and start over"> | <img src="composeApp/src/androidHostTest/screenshots/settings_backend_dark.png" width="200" alt="Settings in the dark theme with the address of another backend"> |

- **Appearance**: the device's theme, light or dark.
- **Backend**: the gateway on the development machine by default, or another address. The address
  is asked before every request, so a change applies at once.
- **Start over**: forgets the account on the device. Nothing is deleted on the backend.

The settings are reachable from the welcome screen and from the home screen in every state, so a
backend that cannot be reached can always be changed.

There is no sign-in yet. Opening the demo account generates a customer id on the device and stores
it, with the account id, in a DataStore file. The same file holds the settings; nothing else is
kept on the device. An account lives on one backend, so changing the backend also forgets it.

## Accessibility

- Every text and background pair of the palette meets WCAG AA contrast, checked by a test.
- Headings are marked as headings, a pot on the home screen is read as one sentence, and results
  that appear by themselves (an error, an estimate, the end of a deposit) are announced.
- An input box is named by its label and says its error to a screen reader.
- Everything that can be tapped is at least 48 dp high.
- Screens are captured at the largest text size Android offers (200%) as well; the home screen
  stacks a pot's name and value when they no longer fit side by side.

| Home, largest text | Pot, largest text |
| --- | --- |
| <img src="composeApp/src/androidHostTest/screenshots/home_pots_large_text.png" width="200" alt="Home screen at the largest text size, with each pot's name above its value"> | <img src="composeApp/src/androidHostTest/screenshots/pot_detail_large_text.png" width="200" alt="Pot screen at the largest text size"> |

## Decisions

The reasons behind the main choices are written down as architecture decision records:

| Record | Decision |
| --- | --- |
| [ADR-0001](docs/adr/0001-kotlin-multiplatform-with-a-shared-user-interface.md) | One Kotlin Multiplatform app with a shared user interface |
| [ADR-0002](docs/adr/0002-mvvm-with-one-state-object-per-screen.md) | MVVM with one state object per screen |
| [ADR-0003](docs/adr/0003-polling-for-background-work.md) | Follow deposits and orders by polling |
| [ADR-0004](docs/adr/0004-one-gateway-as-the-backend-address.md) | Talk to the backend through its gateway only |
| [ADR-0005](docs/adr/0005-a-demo-session-instead-of-sign-in.md) | A demo session instead of sign-in |

## Requirements

- JDK 21
- Android Studio with the Kotlin Multiplatform plugin, for Android
- Xcode 16 or later on macOS, for iOS

## Build and run

Android, on a running emulator or a connected device:

```sh
./gradlew :androidApp:installDebug
```

The app expects the backend's gateway on port 8080 of the development machine. In
[pots-platform](https://github.com/art3mvp/pots-platform), `deploy/run-local.sh start` starts it.
Plain HTTP is allowed only in debug builds on Android, and only to the local network on iOS.

On a real phone the development machine is not `localhost`. Start the app, open Settings, choose
"Another address" and enter the machine's address on the local network, for example
`192.168.1.20:8080`.

iOS: open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme on a simulator. The build
compiles the shared Kotlin code through Gradle.

## Checks

```sh
./gradlew ktlintCheck detekt                                         # code style and static analysis
./gradlew :shared:domain:jvmTest :shared:data:testAndroidHostTest    # unit tests on the JVM
./gradlew :designsystem:verifyRoborazziAndroidHostTest               # component screenshots against the references
./gradlew :composeApp:verifyRoborazziAndroidHostTest                 # view model, screen and screen screenshot tests
./gradlew :architecture-tests:test                                   # dependency rules between layers
./gradlew iosSimulatorArm64Test                                      # unit tests on the iOS simulator (macOS only)
```

### End-to-end flows

The `maestro` folder holds [Maestro](https://maestro.mobile.dev) flows that drive the installed app
against the real backend, the same on Android and iOS:

| Flow | What it covers |
| --- | --- |
| `journey.yaml` | Open an account, create a pot, pay money in with the bank's approval, buy units of a fund and see the order complete. |
| `declined-deposit.yaml` | A payment declined at the bank: the app says so and no money arrives. |

```sh
# in pots-platform
deploy/run-local.sh start

# in this repository, with one emulator or simulator running and the app installed on it
maestro test maestro/journey.yaml maestro/declined-deposit.yaml
```

The flows find everything by the text a user reads; only the input boxes have ids. Each flow
starts from a clean install state, so it opens its own account. An order normally waits for the
14:00 dealing window: `journey.yaml` closes the window itself through the dealing service, then
watches the pot screen pick the result up.

They are not part of continuous integration, because they need the whole backend running.

After an intended visual change, record new reference screenshots with
`./gradlew :designsystem:recordRoborazziAndroidHostTest :composeApp:recordRoborazziAndroidHostTest`
and commit them.

Continuous integration runs the same checks on Linux and builds and tests the iOS app on macOS.
