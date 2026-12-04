package {{PACKAGE}}.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import {{PACKAGE}}.core.designsystem.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on a device/emulator: ./gradlew connectedDebugAndroidTest */
@RunWith(AndroidJUnit4::class)
class HomeScreenInstrumentedTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyStateIsShown() {
        composeTestRule.setContent {
            AppTheme(dynamicColor = false) {
                HomeScreen(
                    uiState = HomeUiState(isLoading = false),
                    onAddItem = {},
                    onRefresh = {},
                    onErrorDismiss = {},
                )
            }
        }
        composeTestRule.onNodeWithText("Nothing here yet", substring = true).assertIsDisplayed()
    }
}
