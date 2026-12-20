package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import io.github.karlobucic.shopping.core.ui.theme.groupColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShoppingListCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var clicks = 0

    @Test
    fun `unfinished list shows its progress`() {
        showCard(boughtCount = 2, itemCount = 6, isCompleted = false)

        composeRule.onNodeWithText("2 od 6 kupljeno").assertIsDisplayed()
    }

    @Test
    fun `completed list shows that everything is bought`() {
        showCard(boughtCount = 5, itemCount = 5, isCompleted = true)

        composeRule.onNodeWithText("Sve kupljeno").assertIsDisplayed()
    }

    @Test
    fun `list without items is shown as empty`() {
        showCard(boughtCount = 0, itemCount = 0, isCompleted = false)

        composeRule.onNodeWithText("Prazna lista").assertIsDisplayed()
    }

    @Test
    fun `click is reported`() {
        showCard(boughtCount = 2, itemCount = 6, isCompleted = false)

        composeRule.onNodeWithText("Tjedna kupovina").performClick()

        assertEquals(1, clicks)
    }

    private fun showCard(boughtCount: Int, itemCount: Int, isCompleted: Boolean) {
        composeRule.setContent {
            ShoppingTheme {
                ShoppingListCard(
                    name = "Tjedna kupovina",
                    boughtCount = boughtCount,
                    itemCount = itemCount,
                    isCompleted = isCompleted,
                    colors = groupColors(1),
                    onClick = { clicks++ },
                )
            }
        }
    }
}
