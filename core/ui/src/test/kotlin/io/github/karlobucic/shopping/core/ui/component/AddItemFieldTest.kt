package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AddItemFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val names = mutableListOf<String>()
    private val quantities = mutableListOf<Int>()
    private var adds = 0

    @Before
    fun setUp() {
        composeRule.setContent {
            ShoppingTheme {
                AddItemField(
                    name = "",
                    quantity = 1,
                    onNameChange = { names += it },
                    onQuantityChange = { quantities += it },
                    onAdd = { adds++ },
                )
            }
        }
    }

    @Test
    fun `typed name is reported`() {
        composeRule.onNode(hasSetTextAction()).performTextInput("Jaja")

        assertEquals(listOf("Jaja"), names)
    }

    @Test
    fun `stepper reports the requested quantity`() {
        composeRule.onNodeWithContentDescription("Povećaj količinu").performClick()
        composeRule.onNodeWithContentDescription("Smanji količinu").performClick()

        assertEquals(listOf(2, 0), quantities)
    }

    @Test
    fun `add button reports a click`() {
        composeRule.onNode(hasContentDescription("Dodaj stavku") and hasClickAction() and !hasSetTextAction())
            .performClick()

        assertEquals(1, adds)
    }
}
