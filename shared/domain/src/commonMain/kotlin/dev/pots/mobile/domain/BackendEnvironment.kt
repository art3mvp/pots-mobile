package dev.pots.mobile.domain

/**
 * A backend the app can talk to, identified by the single base URL of its API gateway.
 *
 * @property name label shown to the user, for example "Local".
 * @property baseUrl absolute `http` or `https` URL without a trailing slash.
 */
data class BackendEnvironment(
    val name: String,
    val baseUrl: String,
) {
    init {
        require(name.isNotBlank()) { "name must not be blank" }
        require(baseUrl.startsWith("http://") || baseUrl.startsWith("https://")) {
            "baseUrl must be an absolute http(s) URL: $baseUrl"
        }
        require(!baseUrl.endsWith("/")) { "baseUrl must not end with a slash: $baseUrl" }
    }
}
