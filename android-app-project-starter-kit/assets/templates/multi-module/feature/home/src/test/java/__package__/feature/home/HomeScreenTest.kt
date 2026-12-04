package {{PACKAGE}}.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import {{PACKAGE}}.core.model.Item
import {{PACKAGE}}.core.designsystem.theme.AppTheme

/** Compose UI test of the stateless screen, running on the JVM via Robolectric (no emulator needed). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class HomeScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showsItems() {
        composeTestRule.setContent {
            AppTheme(dynamicColor = false) {
                HomeScreen(
                    uiState = HomeUiState(isLoading = false, items = listOf(Item("1", "Groceries", ""))),
                    onAddItem = {},
                    onRefresh = {},
                    onErrorDismiss = {},
                )
            }
        }
        composeTestRule.onNodeWithText("Groceries").assertIsDisplayed()
    }

    @Test
    fun addButtonSendsNewItemTitle() {
        var added: String? = null
        composeTestRule.setContent {
            AppTheme(dynamicColor = false) {
                HomeScreen(
                    uiState = HomeUiState(isLoading = false),
                    onAddItem = { added = it },
                    onRefresh = {},
                    onErrorDismiss = {},
                )
            }
        }
        composeTestRule.onNodeWithContentDescription("Add item").performClick()
        assertThat(added).isEqualTo("Item 1")
    }
}
