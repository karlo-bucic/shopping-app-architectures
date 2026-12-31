package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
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
class ShoppingItemRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var toggles = 0

    @Test
    fun `item that is not bought is unchecked`() {
        showRow(isBought = false)

        composeRule.onNodeWithText("Mlijeko").assertIsOff()
        composeRule.onNodeWithText("2 l").assertIsDisplayed()
    }

    @Test
    fun `bought item is checked`() {
        showRow(isBought = true)

        composeRule.onNodeWithText("Mlijeko").assertIsOn()
    }

    @Test
    fun `click on the row toggles the item`() {
        showRow(isBought = false)

        composeRule.onNodeWithText("Mlijeko").performClick()

        assertEquals(1, toggles)
    }

    private fun showRow(isBought: Boolean) {
        composeRule.setContent {
            ShoppingTheme {
                ShoppingItemRow(
                    name = "Mlijeko",
                    quantity = 2,
                    unit = "l",
                    isBought = isBought,
                    colors = groupColors(1),
                    onToggle = { toggles++ },
                )
            }
        }
    }
}
