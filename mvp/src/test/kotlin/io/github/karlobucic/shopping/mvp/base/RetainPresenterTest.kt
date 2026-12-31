package io.github.karlobucic.shopping.mvp.base

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import io.github.karlobucic.shopping.mvp.ShoppingNavHost
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RetainPresenterTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val rotation = StateRestorationTester(composeRule)
    private val repository = FakeShoppingRepository()

    @Before
    fun setUp() {
        runBlocking {
            repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
            repository.addList("Bauhaus", repository.addGroup("Alati"))
        }
        rotation.setContent {
            ShoppingTheme { ShoppingNavHost(repository) }
        }
    }

    @Test
    fun `unsaved form survives a rotation`() {
        composeRule.onNodeWithContentDescription("Nova lista").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Ljekarna")

        rotation.emulateSavedInstanceStateRestore()

        composeRule.onNode(hasSetTextAction()).assertTextContains("Ljekarna")
    }

    @Test
    fun `filter is kept while another screen is open`() {
        composeRule.onNode(hasText("Hrana") and hasClickAction()).performClick()
        composeRule.onNodeWithText("Tjedna kupovina").performClick()

        composeRule.onNodeWithContentDescription("Natrag").performClick()

        composeRule.onNode(hasText("Hrana") and hasClickAction()).assertIsSelected()
        composeRule.onNodeWithText("Bauhaus").assertDoesNotExist()
    }
}
