package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ListDetailTopBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<String>()

    @Test
    fun `back button reports the click`() {
        showTopBar()

        composeRule.onNodeWithContentDescription("Natrag").performClick()

        assertEquals(listOf("back"), clicks)
    }

    @Test
    fun `menu option reports the click and closes the menu`() {
        showTopBar()

        composeRule.onNodeWithContentDescription("Više opcija").performClick()
        composeRule.onNodeWithText("Obriši kupljene").performClick()
        composeRule.onNodeWithText("Obriši listu").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Više opcija").performClick()
        composeRule.onNodeWithText("Obriši listu").performClick()
        composeRule.onNodeWithText("Obriši listu").assertDoesNotExist()

        assertEquals(listOf("delete bought", "delete list"), clicks)
    }

    @Test
    fun `deleting bought items is disabled when there are none`() {
        showTopBar(canDeleteBought = false)

        composeRule.onNodeWithContentDescription("Više opcija").performClick()

        composeRule.onNodeWithText("Obriši kupljene").assertIsNotEnabled()
    }

    private fun showTopBar(canDeleteBought: Boolean = true) {
        composeRule.setContent {
            ShoppingTheme {
                ListDetailTopBar(
                    canDeleteBought = canDeleteBought,
                    onBack = { clicks += "back" },
                    onDeleteBought = { clicks += "delete bought" },
                    onDeleteList = { clicks += "delete list" },
                )
            }
        }
    }
}
