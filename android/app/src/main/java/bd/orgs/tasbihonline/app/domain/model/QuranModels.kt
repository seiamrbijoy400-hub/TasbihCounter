package bd.orgs.tasbihonline.app.domain.model

import kotlinx.serialization.Serializable

/** Metadata for one of the 114 Surahs bundled for offline directory navigation. */
@Serializable
data class SurahSummary(
    val id: Int,
    val slug: String,
    val arabicName: String,
    val transliteration: String,
    val translation: String,
    val type: String,
    val totalVerses: Int,
)

/** Bundled offline Ayah with Arabic text and English + Bengali translations. */
@Serializable
data class OfflineAyah(
    val verse: Int,
    val arabic: String,
    val en: String,
    val bn: String,
)

/** Root JSON payload bundled in assets/offline_quran.json. */
@Serializable
data class OfflineQuranBundle(
    val surahs: List<SurahSummary>,
    val essentialSurahs: Map<String, List<OfflineAyah>>,
)
