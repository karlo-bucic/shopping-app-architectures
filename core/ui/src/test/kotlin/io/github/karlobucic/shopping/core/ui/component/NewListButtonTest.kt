package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NewListButtonTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `button reports a click`() {
        var clicks = 0
        composeRule.setContent {
            ShoppingTheme { NewListButton(onClick = { clicks++ }) }
        }

        composeRule.onNodeWithContentDescription("Nova lista").performClick()

        assertEquals(1, clicks)
    }
}
