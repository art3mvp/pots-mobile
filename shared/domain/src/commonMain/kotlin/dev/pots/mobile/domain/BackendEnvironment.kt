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

    companion object {
        private val Address = Regex("""https?://[A-Za-z0-9.-]+(:\d{1,5})?""")

        /**
         * Turns an address typed by the user into a base URL, or returns null if it is not one.
         * A gateway is a host and a port, so anything after them is not accepted. The scheme may
         * be left out and is then `http`, which is what a backend on the local network speaks.
         */
        fun baseUrlOrNull(typed: String): String? {
            val trimmed = typed.trim().trimEnd('/')
            val withScheme = if ("://" in trimmed) trimmed else "http://$trimmed"
            return withScheme.takeIf { Address.matches(it) }
        }
    }
}
