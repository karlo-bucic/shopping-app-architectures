package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import io.github.karlobucic.shopping.core.ui.theme.groupColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GroupLongClickTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<String>()

    @Test
    fun `header reports only a long press`() {
        composeRule.setContent {
            ShoppingTheme { GroupHeader(name = "Hrana", colors = groupColors(0), onLongClick = { clicks += "long" }) }
        }

        composeRule.onNodeWithText("Hrana").performTouchInput { click() }
        composeRule.onNodeWithText("Hrana").performTouchInput { longClick() }

        composeRule.runOnIdle { assertEquals(listOf("long"), clicks) }
    }

    @Test
    fun `chip tells a long press from a click`() {
        composeRule.setContent {
            ShoppingTheme {
                GroupChip(
                    name = "Hrana",
                    selected = false,
                    colors = groupColors(0),
                    onClick = { clicks += "click" },
                    onLongClick = { clicks += "long" },
                )
            }
        }

        composeRule.onNodeWithText("Hrana").performTouchInput { longClick() }
        composeRule.onNodeWithText("Hrana").performTouchInput { click() }

        composeRule.runOnIdle { assertEquals(listOf("long", "click"), clicks) }
    }
}
