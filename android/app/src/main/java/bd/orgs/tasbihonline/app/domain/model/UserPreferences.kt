package bd.orgs.tasbihonline.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Preferred display theme matching tasbih-online.orgs.bd options. */
@Serializable
enum class ThemeMode {
    @SerialName("dark")
    DARK,

    @SerialName("light")
    LIGHT,

    @SerialName("system")
    SYSTEM,
}

/** Supported application languages. */
@Serializable
enum class LanguageMode {
    @SerialName("en")
    EN,

    @SerialName("bn")
    BN,
}

/** Persisted user preferences stored locally via Jetpack DataStore. */
@Serializable
data class UserPreferences(
    val theme: ThemeMode = ThemeMode.LIGHT,
    val lang: LanguageMode = LanguageMode.EN,
    val defaultIncrement: Int = 1,
    val defaultTarget: Int = 33,
    val autoSave: Boolean = true,
    val showTransliteration: Boolean = true,
    val showTranslation: Boolean = true,
    val vibration: Boolean = true,
    val sound: Boolean = false,
    val wakeLock: Boolean = false,
    val volumeButtonCounting: Boolean = false,
    val counterScale: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val highContrast: Boolean = false,
)

/**
 * Backup JSON schema v1 interoperable with https://tasbih-online.orgs.bd/.
 */
@Serializable
data class TasbihBackupV1(
    val app: String = "tasbih-online",
    val version: Int = 1,
    val counter: CounterState,
    val sessions: List<TasbihSession> = emptyList(),
    val custom: List<CustomDhikrDto> = emptyList(),
    val prefs: UserPreferences? = null,
)
