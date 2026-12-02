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

## Requirements

- JDK 21
- Android Studio with the Kotlin Multiplatform plugin, for Android
- Xcode 16 or later on macOS, for iOS

## Build and run

Android, on a running emulator or a connected device:

```sh
./gradlew :androidApp:installDebug
```

iOS: open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme on a simulator. The build
compiles the shared Kotlin code through Gradle.

## Checks

```sh
./gradlew ktlintCheck detekt                                         # code style and static analysis
./gradlew :shared:domain:jvmTest :shared:data:testAndroidHostTest    # unit tests on the JVM
./gradlew :designsystem:verifyRoborazziAndroidHostTest               # screenshot tests against the references
./gradlew :architecture-tests:test                                   # dependency rules between layers
./gradlew iosSimulatorArm64Test                                      # unit tests on the iOS simulator (macOS only)
```

After an intended visual change, record new reference screenshots with
`./gradlew :designsystem:recordRoborazziAndroidHostTest` and commit them.

Continuous integration runs the same checks on Linux and builds and tests the iOS app on macOS.
