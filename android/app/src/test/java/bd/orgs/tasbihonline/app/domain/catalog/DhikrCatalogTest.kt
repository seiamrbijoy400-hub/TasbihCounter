package bd.orgs.tasbihonline.app.domain.catalog

import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrCatalogTest {

    @Test
    fun builtInItems_allHaveUniqueIdsArabicAndBilingualMeanings() {
        val items = DhikrCatalog.builtInItems
        assertTrue(items.isNotEmpty())
        assertEquals(items.size, items.map { it.id }.toSet().size)

        items.forEach { item ->
            assertTrue("Missing Arabic for ${item.id}", item.arabic.isNotBlank())
            assertTrue("Missing EN name for ${item.id}", item.nameEn.isNotBlank())
            assertTrue("Missing BN name for ${item.id}", item.nameBn.isNotBlank())
            assertTrue("Missing EN meaning for ${item.id}", item.meaningEn.isNotBlank())
            assertTrue("Missing BN meaning for ${item.id}", item.meaningBn.isNotBlank())
            assertTrue("Missing reference for ${item.id}", item.localizedReference(LanguageMode.EN).isNotBlank())
            assertTrue("Invalid target for ${item.id}", item.suggestedTarget > 0)
        }
    }

    @Test
    fun findById_fallsBackGracefullyWhenMissing() {
        val fallback = DhikrCatalog.findById("non-existent-id")
        assertEquals("subhanallah", fallback.id)
    }
}
