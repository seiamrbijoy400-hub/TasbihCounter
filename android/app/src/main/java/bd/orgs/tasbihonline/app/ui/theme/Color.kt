package bd.orgs.tasbihonline.app.ui.theme

import androidx.compose.ui.graphics.Color

/** Official color palette tokens aligned with https://tasbih-online.orgs.bd/ */
object SanctuaryColors {
    // Dark Sanctuary Palette
    val DarkBackground = Color(0xFF06140F)
    val DarkCard = Color(0xFF0A1E16)
    val DarkSecondary = Color(0xFF10281E)
    val DarkAccent = Color(0xFF143426)
    val DarkPrimary = Color(0xFF16D6A0)
    val DarkOnPrimary = Color(0xFF04140D)
    val DarkForeground = Color(0xFFF2F0E7)
    val DarkMuted = Color(0xFFA3B4A8)
    val DarkBorder = Color(0xFF1C382C)
    val DarkGold = Color(0xFFC9A76B)
    val DarkDestructive = Color(0xFFF07167)

    // Light Sanctuary Palette
    val LightBackground = Color(0xFFF5F6F1)
    val LightCard = Color(0xFFFFFFFF)
    val LightSecondary = Color(0xFFE9F0E9)
    val LightAccent = Color(0xFFDFEAE1)
    val LightPrimary = Color(0xFF087F5B)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightForeground = Color(0xFF17231C)
    val LightMuted = Color(0xFF59695E)
    val LightBorder = Color(0xFFDCE5DD)
    val LightGold = Color(0xFF8A6A2F)
    val LightDestructive = Color(0xFFB42318)

    // Lap / Round progression colors matching tasbih-online.orgs.bd
    val DarkLapColors = listOf(
        DarkPrimary,
        Color(0xFFFBBF24),
        Color(0xFFFB923C),
        Color(0xFFF87171),
        Color(0xFFC084FC),
        Color(0xFF818CF8),
        Color(0xFF38BDF8),
    )

    val LightLapColors = listOf(
        LightPrimary,
        Color(0xFF8A6500),
        Color(0xFFA04705),
        Color(0xFFB42318),
        Color(0xFF7842A8),
        Color(0xFF4C51B6),
        Color(0xFF087DA1),
    )
}
