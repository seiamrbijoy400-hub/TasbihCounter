package bd.orgs.tasbihonline.app.data.local

import android.content.Context
import bd.orgs.tasbihonline.app.domain.model.OfflineQuranBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Loads the bundled offline 114-Surah index and essential Surahs from app assets.
 */
class OfflineQuranRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cached: OfflineQuranBundle? = null

    suspend fun loadBundle(): OfflineQuranBundle = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }
        val raw = context.assets.open("offline_quran.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val decoded = json.decodeFromString<OfflineQuranBundle>(raw)
        cached = decoded
        decoded
    }
}
