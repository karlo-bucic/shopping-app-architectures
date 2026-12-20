package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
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
class NewListFormTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val clickedGroups = mutableListOf<Long>()
    private var saves = 0

    @Test
    fun `hint about the default group is shown when no group is selected`() {
        showForm()

        composeRule.onNodeWithText(HINT).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Naziv nove grupe").assertDoesNotExist()
    }

    @Test
    fun `selected group hides the hint`() {
        showForm(selectedGroupId = 1)

        composeRule.onNodeWithText("Hrana").assertIsSelected()
        composeRule.onNodeWithText(HINT).assertDoesNotExist()
    }

    @Test
    fun `new group shows a field for its name`() {
        showForm(isNewGroup = true)

        composeRule.onNodeWithContentDescription("Naziv nove grupe").assertIsDisplayed()
        composeRule.onNodeWithText(HINT).assertDoesNotExist()
    }

    @Test
    fun `clicks on a group and on save are reported`() {
        showForm()

        composeRule.onNodeWithText("Alati").performClick()
        composeRule.onNodeWithText("Spremi listu").performClick()

        assertEquals(listOf(2L), clickedGroups)
        assertEquals(1, saves)
    }

    private fun showForm(selectedGroupId: Long? = null, isNewGroup: Boolean = false) {
        composeRule.setContent {
            ShoppingTheme {
                NewListForm(
                    name = "Rođendan",
                    groups = listOf(GroupOption(1, "Hrana"), GroupOption(2, "Alati")),
                    selectedGroupId = selectedGroupId,
                    isNewGroup = isNewGroup,
                    newGroupName = "",
                    onNameChange = {},
                    onGroupClick = { clickedGroups += it },
                    onNewGroupClick = {},
                    onNewGroupNameChange = {},
                    onSave = { saves++ },
                )
            }
        }
    }

    private companion object {
        const val HINT = "Bez odabira lista ide u Ostalo"
    }
}
