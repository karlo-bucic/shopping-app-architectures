package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DeleteListDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var confirms = 0
    private var dismisses = 0

    @Before
    fun setUp() {
        composeRule.setContent {
            ShoppingTheme {
                DeleteListDialog(
                    listName = "Roštilj",
                    onConfirm = { confirms++ },
                    onDismiss = { dismisses++ },
                )
            }
        }
    }

    @Test
    fun `message names the list`() {
        composeRule.onNodeWithText("Roštilj", substring = true).assertIsDisplayed()
    }

    @Test
    fun `delete only confirms`() {
        composeRule.onNodeWithText("Obriši").performClick()

        assertEquals(1, confirms)
        assertEquals(0, dismisses)
    }

    @Test
    fun `cancel only dismisses`() {
        composeRule.onNodeWithText("Odustani").performClick()

        assertEquals(0, confirms)
        assertEquals(1, dismisses)
    }
}
