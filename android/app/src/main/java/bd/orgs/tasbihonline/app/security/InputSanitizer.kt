package bd.orgs.tasbihonline.app.security

/**
 * Sanitizes untrusted strings from user inputs and imported JSON backups
 * to strip control characters and HTML tags while preserving Arabic and Bengali scripts.
 */
object InputSanitizer {

    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val CONTROL_CHAR_REGEX = Regex("[\\p{Cc}\\p{Cf}&&[^\\n\\t]]")

    fun sanitizeText(raw: String, maxLength: Int = 200): String {
        val noTags = HTML_TAG_REGEX.replace(raw, "")
        val noCtrl = CONTROL_CHAR_REGEX.replace(noTags, "")
        return noCtrl.trim().take(maxLength)
    }

    fun sanitizeIdentifier(raw: String, maxLength: Int = 64): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "")
        return cleaned.take(maxLength)
    }
}
