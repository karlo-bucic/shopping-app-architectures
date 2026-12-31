package io.github.karlobucic.shopping.mvvm.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ListDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val repository = FakeShoppingRepository()
    private var backClicks = 0

    @Before
    fun setUp() {
        val listId = runBlocking {
            repository.addList("Tjedna kupovina", repository.addGroup("Hrana")).also { listId ->
                repository.addItem(listId, "Mlijeko", quantity = 2)
                repository.addItem(listId, "Kruh", quantity = 1)
            }
        }
        val viewModel = ListDetailViewModel(listId, repository)
        composeRule.setContent {
            ShoppingTheme {
                ListDetailScreen(viewModel = viewModel, onBack = { backClicks++ })
            }
        }
    }

    @Test
    fun `click on an item marks it as bought`() {
        composeRule.onNodeWithText("Mlijeko").assertIsOff().performClick()

        composeRule.onNodeWithText("Mlijeko").assertIsOn()
        composeRule.onNodeWithText("Kupljeno · 1").assertIsDisplayed()
        composeRule.onNodeWithText("1/2").assertIsDisplayed()
    }

    @Test
    fun `quick add shows the new item`() {
        composeRule.onNode(hasSetTextAction() and hasContentDescription("Dodaj stavku")).performTextInput("Jaja")
        composeRule.onNodeWithContentDescription("Povećaj količinu").performClick()
        composeRule.onNode(hasContentDescription("Dodaj stavku") and hasClickAction() and !hasSetTextAction()).performClick()

        composeRule.onNodeWithText("Jaja").assertIsOff()
        composeRule.onNodeWithText("0/3").assertIsDisplayed()
    }

    @Test
    fun `item can be added in grams`() {
        composeRule.onNode(hasSetTextAction() and hasContentDescription("Dodaj stavku")).performTextInput("Meso")
        composeRule.onNode(hasText("g") and isSelectable()).performClick()
        composeRule.onNodeWithContentDescription("Količina").performTextReplacement("350")
        composeRule.onNode(hasContentDescription("Dodaj stavku") and hasClickAction() and !hasSetTextAction()).performClick()

        composeRule.onNodeWithText("350 g").assertIsDisplayed()
    }

    @Test
    fun `bought items are deleted from the menu`() {
        composeRule.onNodeWithText("Mlijeko").performClick()

        composeRule.onNodeWithContentDescription("Više opcija").performClick()
        composeRule.onNodeWithText("Obriši kupljene").performClick()

        composeRule.onNodeWithText("Mlijeko").assertDoesNotExist()
        composeRule.onNodeWithText("Kruh").assertIsDisplayed()
    }

    @Test
    fun `message is shown when the last item is deleted`() {
        composeRule.onNodeWithText("Mlijeko").performClick()
        composeRule.onNodeWithText("Kruh").performClick()
        composeRule.onNodeWithText("Na listi još nema stavki").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Više opcija").performClick()
        composeRule.onNodeWithText("Obriši kupljene").performClick()

        composeRule.onNodeWithText("Na listi još nema stavki").assertIsDisplayed()
    }

    @Test
    fun `screen closes after the list is deleted`() {
        composeRule.onNodeWithContentDescription("Više opcija").performClick()
        composeRule.onNodeWithText("Obriši listu").performClick()
        composeRule.onNodeWithText("Obrisati listu?").assertIsDisplayed()
        assertEquals(0, backClicks)

        composeRule.onNodeWithText("Obriši").performClick()

        composeRule.onNodeWithText("Obrisati listu?").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(1, backClicks) }
    }
}
