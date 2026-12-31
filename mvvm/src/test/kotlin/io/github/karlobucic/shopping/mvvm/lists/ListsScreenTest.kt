package io.github.karlobucic.shopping.mvvm.lists

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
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
class ListsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val repository = FakeShoppingRepository()
    private val clickedLists = mutableListOf<Long>()
    private val viewModel = ListsViewModel(repository)
    private var listId = 0L

    @Before
    fun setUp() {
        runBlocking {
            listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
            repository.addList("Bauhaus", repository.addGroup("Alati"))
        }
        composeRule.setContent {
            ShoppingTheme {
                ListsScreen(viewModel = viewModel, onListClick = { clickedLists += it })
            }
        }
    }

    @Test
    fun `click on a list opens it`() {
        composeRule.onNodeWithText("Tjedna kupovina").performClick()

        assertEquals(listOf(listId), clickedLists)
    }

    @Test
    fun `filter hides lists of other groups`() {
        val foodChip = composeRule.onNode(hasText("Hrana") and hasClickAction())

        foodChip.performClick()

        foodChip.assertIsSelected()
        composeRule.onNodeWithText("Tjedna kupovina").assertIsDisplayed()
        composeRule.onNodeWithText("Bauhaus").assertDoesNotExist()
    }

    @Test
    fun `list is swiped away after it is confirmed`() {
        composeRule.onNodeWithText("Tjedna kupovina").performTouchInput { swipeRight() }
        composeRule.onNodeWithText("Obriši").performClick()

        composeRule.onNodeWithText("Tjedna kupovina").assertDoesNotExist()
        composeRule.onNodeWithText("Bauhaus").assertIsDisplayed()
    }

    @Test
    fun `swiped list comes back when the user cancels`() {
        composeRule.onNodeWithText("Tjedna kupovina").performTouchInput { swipeRight() }
        composeRule.onNodeWithText("Odustani").performClick()

        composeRule.onNodeWithText("Tjedna kupovina").assertIsDisplayed()
    }

    @Test
    fun `long press on a group deletes it with its lists`() {
        composeRule.onNode(hasText("Hrana") and hasClickAction()).performTouchInput { longClick() }
        composeRule.onNodeWithText("Obrisati grupu?").assertIsDisplayed()
        composeRule.onNodeWithText("Obriši").performClick()

        composeRule.onNodeWithText("Hrana").assertDoesNotExist()
        composeRule.onNodeWithText("Tjedna kupovina").assertDoesNotExist()
        composeRule.onNodeWithText("Bauhaus").assertIsDisplayed()
    }

    @Test
    fun `saved new list appears on the screen`() {
        composeRule.onNodeWithContentDescription("Nova lista").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Ljekarna")
        composeRule.onNodeWithText("Spremi listu").performClick()

        composeRule.onNodeWithText("Spremi listu").assertDoesNotExist()
        composeRule.onNodeWithText("Ljekarna").assertIsDisplayed()
    }
}
