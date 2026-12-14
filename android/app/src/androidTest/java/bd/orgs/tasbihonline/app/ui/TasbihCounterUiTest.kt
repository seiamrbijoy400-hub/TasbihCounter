package bd.orgs.tasbihonline.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import bd.orgs.tasbihonline.app.MainActivity
import org.junit.Rule
import org.junit.Test

class TasbihCounterUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tapDial_incrementsCounterAndNavigatesTabs() {
        composeRule.onNodeWithText("SubhanAllah").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("0, Round 1, 0 / 33").performClick()
        composeRule.onNodeWithContentDescription("1, Round 1, 1 / 33").assertIsDisplayed()

        composeRule.onNodeWithText("Dhikr").performClick()
        composeRule.onNodeWithText("Alhamdulillah").assertIsDisplayed()

        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Appearance & Language").assertIsDisplayed()
    }
}
