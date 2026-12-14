package bd.orgs.tasbihonline.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.domain.model.ThemeMode
import bd.orgs.tasbihonline.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.tasbihDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasbih_prefs")

/**
 * Local DataStore repository managing user display, ergonomics, and accessibility settings.
 */
class PreferencesRepository(private val context: Context) {

    val preferencesFlow: Flow<UserPreferences> = context.tasbihDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { it.toUserPreferences() }

    suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        context.tasbihDataStore.edit { prefs ->
            val updated = transform(prefs.toUserPreferences())
            prefs[KEY_THEME] = updated.theme.name
            prefs[KEY_LANG] = updated.lang.name
            prefs[KEY_DEFAULT_INCREMENT] = if (updated.defaultIncrement in setOf(1, 5, 10)) updated.defaultIncrement else 1
            prefs[KEY_DEFAULT_TARGET] = updated.defaultTarget.coerceIn(1, 1_000_000)
            prefs[KEY_AUTO_SAVE] = updated.autoSave
            prefs[KEY_SHOW_TRANSLIT] = updated.showTransliteration
            prefs[KEY_SHOW_TRANSLATION] = updated.showTranslation
            prefs[KEY_VIBRATION] = updated.vibration
            prefs[KEY_SOUND] = updated.sound
            prefs[KEY_WAKE_LOCK] = updated.wakeLock
            prefs[KEY_VOLUME_COUNT] = updated.volumeButtonCounting
            prefs[KEY_COUNTER_SCALE] = updated.counterScale.coerceIn(0.8f, 1.3f)
            prefs[KEY_REDUCED_MOTION] = updated.reducedMotion
            prefs[KEY_HIGH_CONTRAST] = updated.highContrast
        }
    }

    private fun Preferences.toUserPreferences(): UserPreferences {
        return UserPreferences(
            theme = ThemeMode.entries.firstOrNull { it.name == this[KEY_THEME] } ?: ThemeMode.LIGHT,
            lang = LanguageMode.entries.firstOrNull { it.name == this[KEY_LANG] } ?: LanguageMode.EN,
            defaultIncrement = (this[KEY_DEFAULT_INCREMENT] ?: 1).let { if (it in setOf(1, 5, 10)) it else 1 },
            defaultTarget = (this[KEY_DEFAULT_TARGET] ?: 33).coerceIn(1, 1_000_000),
            autoSave = this[KEY_AUTO_SAVE] ?: true,
            showTransliteration = this[KEY_SHOW_TRANSLIT] ?: true,
            showTranslation = this[KEY_SHOW_TRANSLATION] ?: true,
            vibration = this[KEY_VIBRATION] ?: true,
            sound = this[KEY_SOUND] ?: false,
            wakeLock = this[KEY_WAKE_LOCK] ?: false,
            volumeButtonCounting = this[KEY_VOLUME_COUNT] ?: false,
            counterScale = (this[KEY_COUNTER_SCALE] ?: 1.0f).coerceIn(0.8f, 1.3f),
            reducedMotion = this[KEY_REDUCED_MOTION] ?: false,
            highContrast = this[KEY_HIGH_CONTRAST] ?: false,
        )
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme")
        val KEY_LANG = stringPreferencesKey("lang")
        val KEY_DEFAULT_INCREMENT = intPreferencesKey("default_increment")
        val KEY_DEFAULT_TARGET = intPreferencesKey("default_target")
        val KEY_AUTO_SAVE = booleanPreferencesKey("auto_save")
        val KEY_SHOW_TRANSLIT = booleanPreferencesKey("show_transliteration")
        val KEY_SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val KEY_VIBRATION = booleanPreferencesKey("vibration")
        val KEY_SOUND = booleanPreferencesKey("sound")
        val KEY_WAKE_LOCK = booleanPreferencesKey("wake_lock")
        val KEY_VOLUME_COUNT = booleanPreferencesKey("volume_button_counting")
        val KEY_COUNTER_SCALE = floatPreferencesKey("counter_scale")
        val KEY_REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val KEY_HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
    }
}
