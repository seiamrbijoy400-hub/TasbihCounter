package bd.orgs.tasbihonline.app.ui

import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import bd.orgs.tasbihonline.app.MainActivity
import org.junit.Rule
import org.junit.Test

class TasbihCounterUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun offlineMode_tapDialIncrementsAndNavigatesTabs() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            MainActivity::class.java,
        ).apply {
            action = MainActivity.ACTION_OFFLINE_COUNTER
        }

        ActivityScenario.launch<MainActivity>(intent).use {
            composeRule.onNodeWithText("SubhanAllah").assertIsDisplayed()
            composeRule.onNodeWithContentDescription("0 of 33, Round 1").performClick()
            composeRule.onNodeWithContentDescription("1 of 33, Round 1").assertIsDisplayed()

            composeRule.onNodeWithText("Dhikr").performClick()
            composeRule.onNodeWithText("Alhamdulillah").assertIsDisplayed()

            composeRule.onNodeWithText("Settings").performClick()
            composeRule.onNodeWithText("Appearance & Language").assertIsDisplayed()
        }
    }
}
