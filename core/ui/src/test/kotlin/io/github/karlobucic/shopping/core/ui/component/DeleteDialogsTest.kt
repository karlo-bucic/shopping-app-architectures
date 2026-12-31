package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DeleteDialogsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var confirms = 0
    private var dismisses = 0

    @Test
    fun `message names the list`() {
        showListDialog()

        composeRule.onNodeWithText("Roštilj", substring = true).assertIsDisplayed()
    }

    @Test
    fun `delete only confirms`() {
        showListDialog()

        composeRule.onNodeWithText("Obriši").performClick()

        assertEquals(1, confirms)
        assertEquals(0, dismisses)
    }

    @Test
    fun `cancel only dismisses`() {
        showListDialog()

        composeRule.onNodeWithText("Odustani").performClick()

        assertEquals(0, confirms)
        assertEquals(1, dismisses)
    }

    @Test
    fun `group message says how many lists are deleted too`() {
        composeRule.setContent {
            ShoppingTheme {
                DeleteGroupDialog(groupName = "Hrana", listCount = 3, onConfirm = {}, onDismiss = {})
            }
        }

        composeRule.onNodeWithText("Grupa „Hrana” i sve liste u njoj (3)", substring = true).assertIsDisplayed()
    }

    private fun showListDialog() {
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
}
