package bd.orgs.tasbihonline.app.security

import java.net.URI

/** Navigation decision enforced by the hardened Quran WebView. */
sealed interface NavigationPolicy {
    data object AllowInApp : NavigationPolicy
    data class OpenExternalBrowser(val url: String) : NavigationPolicy
    data object Block : NavigationPolicy
}

/**
 * Strict URL allowlist and scheme validator preventing open redirects,
 * credential-userinfo host spoofing, cleartext HTTP, and script/file URI injection.
 */
object UrlGuard {

    const val ALLOWED_HOST = "tasbih-online.orgs.bd"
    private val TRUSTED_EXTERNAL_HOSTS = setOf(
        "sunnah.com",
        "tanzil.net",
        "quranenc.com",
        "github.com",
    )

    fun evaluateWebViewNavigation(rawUrl: String?): NavigationPolicy {
        val uri = parseSafeHttpsUri(rawUrl) ?: return NavigationPolicy.Block
        val host = uri.host?.lowercase() ?: return NavigationPolicy.Block
        return if (host == ALLOWED_HOST) {
            NavigationPolicy.AllowInApp
        } else {
            NavigationPolicy.OpenExternalBrowser(uri.toASCIIString())
        }
    }

    fun isAllowedWebViewSubresource(rawUrl: String?): Boolean {
        val uri = parseSafeHttpsUri(rawUrl) ?: return false
        val host = uri.host?.lowercase() ?: return false
        return host == ALLOWED_HOST ||
            host == "fonts.googleapis.com" ||
            host == "fonts.gstatic.com"
    }

    fun isSafeExternalUri(rawUrl: String?): Boolean {
        return parseSafeHttpsUri(rawUrl) != null
    }

    fun isKnownSourceHost(rawUrl: String?): Boolean {
        val uri = parseSafeHttpsUri(rawUrl) ?: return false
        val host = uri.host?.lowercase() ?: return false
        return host == ALLOWED_HOST || TRUSTED_EXTERNAL_HOSTS.any {
            host == it || host.endsWith(".$it")
        }
    }

    private fun parseSafeHttpsUri(rawUrl: String?): URI? {
        if (rawUrl.isNullOrBlank() || rawUrl.length > 2048) return null
        val trimmed = rawUrl.trim()
        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return null
        }
        if (!uri.scheme.equals("https", ignoreCase = true)) return null
        if (!uri.userInfo.isNullOrEmpty()) return null
        if (uri.port != -1 && uri.port != 443) return null
        val host = uri.host ?: return null
        if (host.isBlank() || host.contains(" ")) return null
        return uri
    }
}
