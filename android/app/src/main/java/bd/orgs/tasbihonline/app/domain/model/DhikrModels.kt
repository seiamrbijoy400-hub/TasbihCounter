package bd.orgs.tasbihonline.app.domain.model

import kotlinx.serialization.Serializable

/** Supported categories for organizing built-in and custom dhikr phrases. */
@Serializable
enum class DhikrCategory(val id: String) {
    GENERAL("general"),
    MORNING("morning"),
    EVENING("evening"),
    AFTER_PRAYER("after-prayer"),
    ISTIGHFAR("istighfar"),
    SALAWAT("salawat");

    companion object {
        fun fromId(id: String): DhikrCategory? = entries.firstOrNull { it.id == id }
    }
}

/** Represents a built-in or user-created dhikr entry with bilingual details and source context. */
data class DhikrItem(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningBn: String,
    val categories: List<DhikrCategory>,
    val referenceEn: String,
    val referenceBn: String,
    val referenceUrl: String? = null,
    val explanationEn: String = "",
    val explanationBn: String = "",
    val contextEn: String = "",
    val contextBn: String = "",
    val suggestedTarget: Int = 33,
    val isCustom: Boolean = false,
) {
    fun localizedName(lang: LanguageMode): String =
        if (lang == LanguageMode.BN && nameBn.isNotBlank()) nameBn else nameEn

    fun localizedMeaning(lang: LanguageMode): String =
        if (lang == LanguageMode.BN && meaningBn.isNotBlank()) meaningBn else meaningEn

    fun localizedReference(lang: LanguageMode): String =
        if (lang == LanguageMode.BN && referenceBn.isNotBlank()) referenceBn else referenceEn

    fun localizedExplanation(lang: LanguageMode): String =
        if (lang == LanguageMode.BN && explanationBn.isNotBlank()) explanationBn else explanationEn

    fun localizedContext(lang: LanguageMode): String =
        if (lang == LanguageMode.BN && contextBn.isNotBlank()) contextBn else contextEn
}

/** Serializable custom dhikr payload matching the tasbih-online v1 backup schema. */
@Serializable
data class CustomDhikrDto(
    val id: String,
    val name: String,
    val arabic: String,
    val transliteration: String = "",
    val translation: String = "",
    val categories: List<String> = listOf("general"),
    val suggestedTarget: Int? = 33,
    val custom: Boolean = true,
) {
    fun toDomain(): DhikrItem {
        val parsedCategories = categories
            .mapNotNull { DhikrCategory.fromId(it) }
            .ifEmpty { listOf(DhikrCategory.GENERAL) }
        return DhikrItem(
            id = id,
            nameEn = name,
            nameBn = name,
            arabic = arabic,
            transliteration = transliteration,
            meaningEn = translation,
            meaningBn = translation,
            categories = parsedCategories,
            referenceEn = "Personal custom dhikr",
            referenceBn = "ব্যক্তিগত কাস্টম জিকির",
            suggestedTarget = (suggestedTarget ?: 33).coerceIn(1, 1_000_000),
            isCustom = true,
        )
    }
}
