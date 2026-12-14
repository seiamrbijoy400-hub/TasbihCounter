package bd.orgs.tasbihonline.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlGuardTest {

    @Test
    fun evaluateWebViewNavigation_allowsOnlyExactHttpsOriginInApp() {
        assertEquals(
            NavigationPolicy.AllowInApp,
            UrlGuard.evaluateWebViewNavigation("https://tasbih-online.orgs.bd/quran"),
        )
        assertEquals(
            NavigationPolicy.AllowInApp,
            UrlGuard.evaluateWebViewNavigation("https://tasbih-online.orgs.bd/bn/quran/al-faatiha"),
        )
    }

    @Test
    fun evaluateWebViewNavigation_blocksDangerousSchemesAndLookalikeHosts() {
        assertEquals(NavigationPolicy.Block, UrlGuard.evaluateWebViewNavigation("http://tasbih-online.orgs.bd/"))
        assertEquals(NavigationPolicy.Block, UrlGuard.evaluateWebViewNavigation("javascript:alert(1)"))
        assertEquals(NavigationPolicy.Block, UrlGuard.evaluateWebViewNavigation("file:///etc/passwd"))
        assertEquals(NavigationPolicy.Block, UrlGuard.evaluateWebViewNavigation("content://com.example/secret"))
        assertEquals(NavigationPolicy.Block, UrlGuard.evaluateWebViewNavigation("https://tasbih-online.orgs.bd@evil.com/"))

        val phishing = UrlGuard.evaluateWebViewNavigation("https://tasbih-online.orgs.bd.evil.com/")
        assertTrue(phishing is NavigationPolicy.OpenExternalBrowser)
    }

    @Test
    fun evaluateWebViewNavigation_routesTrustedExternalHttpsToBrowser() {
        val policy = UrlGuard.evaluateWebViewNavigation("https://sunnah.com/muslim:597a")
        assertTrue(policy is NavigationPolicy.OpenExternalBrowser)
    }

    @Test
    fun isAllowedWebViewSubresource_permitsSiteAndFontsOnly() {
        assertTrue(UrlGuard.isAllowedWebViewSubresource("https://tasbih-online.orgs.bd/assets/app.js"))
        assertTrue(UrlGuard.isAllowedWebViewSubresource("https://fonts.googleapis.com/css2?family=Amiri"))
        assertTrue(UrlGuard.isAllowedWebViewSubresource("https://fonts.gstatic.com/s/amiri/v27/file.woff2"))
        assertFalse(UrlGuard.isAllowedWebViewSubresource("https://evil-tracker.example.com/pixel.js"))
        assertFalse(UrlGuard.isAllowedWebViewSubresource("http://tasbih-online.orgs.bd/assets/app.js"))
    }
}
