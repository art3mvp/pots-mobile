package dev.pots.mobile.data

import dev.pots.mobile.domain.BackendEnvironment

/** Port the platform's API gateway listens on when it runs with Docker Compose. */
private const val GATEWAY_PORT = 8080

/**
 * Host name under which a backend running on the developer's machine is reachable from the device.
 * The Android emulator and the iOS simulator route to the host machine differently.
 */
internal expect val localBackendHost: String

/** The backend running on the developer's machine. */
fun localBackendEnvironment(): BackendEnvironment =
    BackendEnvironment(
        name = "Local",
        baseUrl = "http://$localBackendHost:$GATEWAY_PORT",
    )
