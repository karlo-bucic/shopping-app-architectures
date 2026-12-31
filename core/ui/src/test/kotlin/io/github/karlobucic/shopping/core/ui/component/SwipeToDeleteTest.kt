package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SwipeToDeleteTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var deletes = 0

    @Before
    fun setUp() {
        composeRule.setContent {
            ShoppingTheme {
                SwipeToDelete(onDelete = { deletes++ }) { Text("Roštilj", Modifier.fillMaxWidth()) }
            }
        }
    }

    @Test
    fun `swipe to the right deletes once and the content slides back`() {
        composeRule.onNodeWithText("Roštilj").performTouchInput { swipeRight() }

        composeRule.runOnIdle { assertEquals(1, deletes) }
        composeRule.onNodeWithText("Roštilj").assertIsDisplayed()
    }

    @Test
    fun `short quick swipe is enough`() {
        composeRule.onNodeWithText("Roštilj").performTouchInput {
            swipeRight(startX = 0f, endX = width * 0.25f, durationMillis = 100)
        }

        composeRule.runOnIdle { assertEquals(1, deletes) }
    }

    @Test
    fun `slow swipe has to reach almost half of the content`() {
        composeRule.onNodeWithText("Roštilj").performTouchInput {
            swipeRight(startX = 0f, endX = width * 0.3f, durationMillis = 3_000)
        }
        composeRule.runOnIdle { assertEquals(0, deletes) }

        composeRule.onNodeWithText("Roštilj").performTouchInput {
            swipeRight(startX = 0f, endX = width * 0.48f, durationMillis = 5_000)
        }
        composeRule.runOnIdle { assertEquals(1, deletes) }
    }

    @Test
    fun `swipe to the left does nothing`() {
        composeRule.onNodeWithText("Roštilj").performTouchInput { swipeLeft() }

        composeRule.runOnIdle { assertEquals(0, deletes) }
    }
}
