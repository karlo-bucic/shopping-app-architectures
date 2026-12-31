package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.karlobucic.shopping.core.ui.theme.GROUP_COLOR_COUNT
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
    private val clickedColors = mutableListOf<Int>()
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
    fun `new group shows its color and reports another one`() {
        showForm(isNewGroup = true)

        composeRule.onNodeWithContentDescription("Lavanda").assertIsSelected()
        composeRule.onNodeWithContentDescription("Kamen").performScrollTo().performClick()

        assertEquals(listOf(GROUP_COLOR_COUNT - 1), clickedColors)
    }

    @Test
    fun `colors are hidden until a new group is added`() {
        showForm()

        composeRule.onNodeWithContentDescription("Lavanda").assertDoesNotExist()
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
                    groups = listOf(GroupOption(1, "Hrana", colorIndex = 0), GroupOption(2, "Alati", colorIndex = 1)),
                    selectedGroupId = selectedGroupId,
                    isNewGroup = isNewGroup,
                    newGroupName = "",
                    newGroupColorIndex = 1,
                    onNameChange = {},
                    onGroupClick = { clickedGroups += it },
                    onNewGroupClick = {},
                    onNewGroupNameChange = {},
                    onNewGroupColorClick = { clickedColors += it },
                    onSave = { saves++ },
                )
            }
        }
    }

    private companion object {
        const val HINT = "Bez odabira lista ide u Ostalo"
    }
}
