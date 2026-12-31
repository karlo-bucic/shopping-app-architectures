package io.github.karlobucic.shopping.mvp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShoppingNavHostTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val repository = FakeShoppingRepository()

    @Before
    fun setUp() {
        runBlocking {
            val food = repository.addGroup("Hrana")
            repository.addList("Tjedna kupovina", food)
            repository.addItem(repository.addList("Roštilj", food), "Ugljen", quantity = 1)
        }
        composeRule.setContent {
            ShoppingTheme { ShoppingNavHost(repository) }
        }
    }

    @Test
    fun `clicked list opens and back returns to all lists`() {
        composeRule.onNodeWithText("Roštilj").performClick()
        composeRule.onNodeWithText("Ugljen").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Natrag").performClick()

        composeRule.onNodeWithText("Moje liste").assertIsDisplayed()
        composeRule.onNodeWithText("Ugljen").assertDoesNotExist()
    }

    @Test
    fun `deleted list disappears from all lists`() {
        composeRule.onNodeWithText("Roštilj").performClick()
        composeRule.onNodeWithContentDescription("Više opcija").performClick()
        composeRule.onNodeWithText("Obriši listu").performClick()
        composeRule.onNodeWithText("Obriši").performClick()

        composeRule.onNodeWithText("Moje liste").assertIsDisplayed()
        composeRule.onNodeWithText("Tjedna kupovina").assertIsDisplayed()
        composeRule.onNodeWithText("Roštilj").assertDoesNotExist()
        composeRule.onNodeWithText("Još nemaš nijednu listu").assertDoesNotExist()
    }

    @Test
    fun `message is shown when the last list is deleted`() {
        listOf("Roštilj", "Tjedna kupovina").forEach { name ->
            composeRule.onNodeWithText(name).performClick()
            composeRule.onNodeWithContentDescription("Više opcija").performClick()
            composeRule.onNodeWithText("Obriši listu").performClick()
            composeRule.onNodeWithText("Obriši").performClick()
        }

        composeRule.onNodeWithText("Još nemaš nijednu listu").assertIsDisplayed()
    }

    @Test
    fun `filter is kept while another screen is open`() {
        runBlocking { repository.addList("Bauhaus", repository.addGroup("Alati")) }
        composeRule.onNode(hasText("Hrana") and hasClickAction()).performClick()
        composeRule.onNodeWithText("Tjedna kupovina").performClick()

        composeRule.onNodeWithContentDescription("Natrag").performClick()

        composeRule.onNode(hasText("Hrana") and hasClickAction()).assertIsSelected()
        composeRule.onNodeWithText("Bauhaus").assertDoesNotExist()
    }
}
