package dev.pots.mobile.domain.model

/** Which colours the app uses. */
enum class ThemeChoice {
    /** Whatever the device is set to. */
    SYSTEM,
    LIGHT,
    DARK,
}

/**
 * What the user chose about the app itself, kept on the device.
 *
 * @property backendUrl base URL of the backend to talk to, or null for the one on the
 * developer's machine. Needed to run the app on a real phone, which cannot reach that machine
 * under the address an emulator uses.
 */
data class Settings(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val backendUrl: String? = null,
)
