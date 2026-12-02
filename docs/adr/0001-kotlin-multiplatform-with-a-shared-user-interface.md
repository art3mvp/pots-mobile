# ADR-0001: One Kotlin Multiplatform app with a shared user interface

Status: Accepted

## Context

The app has to run on Android and iOS. It is a client of an existing REST API: forms, lists,
money formatting and a few rules such as the dealing cut-off. It uses no camera, maps, widgets or
other feature where the two platforms differ much. One person builds and maintains it.

## Options considered

1. **Two native apps**, Kotlin with Jetpack Compose and Swift with SwiftUI. The best fit with each
   platform, and every rule, screen and test written twice.
2. **Kotlin Multiplatform for the logic, native user interfaces.** Models, repositories and view
   models are shared; each platform draws its own screens. The rules exist once, the screens twice.
3. **Kotlin Multiplatform with Compose Multiplatform.** Screens are shared too. Android runs them
   as ordinary Compose; iOS draws them with Skia inside a SwiftUI host.
4. **A cross-platform framework in another language** (Flutter, React Native). Shared screens as
   well, but nothing is shared with the backend's JVM world and the Android side is not native code.

## Decision

Option 3. Everything except the two entry points is shared: `shared/domain`, `shared/data`,
`designsystem` and `composeApp`. Platform code is limited to `expect`/`actual` declarations for
what only a platform knows: the HTTP engine, the address of the host machine, the folder of the
preferences file, and how test tags become ids.

## Consequences

- One implementation and one test suite for each rule and each screen. Most tests run on the JVM
  in seconds, without an emulator.
- On Android the result is a normal Compose app. On iOS the screens do not use the system's own
  controls: scrolling, text fields and accessibility are implemented by Compose and can differ in
  detail from a SwiftUI app. For a form-and-list app that is acceptable; for an app built around
  platform conventions it would not be.
- The iOS binary carries the Compose runtime and Skia, so it is larger than a SwiftUI app.
- iOS builds need a Mac and are slow in continuous integration, so that job only tests the two
  modules without user interface and builds the app once.
- The layering keeps option 2 open: `shared/domain` and `shared/data` do not know Compose, so a
  SwiftUI front end could replace `composeApp` on iOS without touching them.
