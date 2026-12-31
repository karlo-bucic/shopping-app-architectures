package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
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
    private val quantities = mutableListOf<Int?>()
    private val steps = mutableListOf<String>()
    private val units = mutableListOf<Int>()
    private var adds = 0

    @Before
    fun setUp() {
        composeRule.setContent {
            ShoppingTheme {
                AddItemField(
                    name = "",
                    quantity = 1,
                    defaultQuantity = 1,
                    units = listOf("kom", "g", "kg"),
                    selectedUnitIndex = 0,
                    onNameChange = { names += it },
                    onQuantityChange = { quantities += it },
                    onDecrease = { steps += "decrease" },
                    onIncrease = { steps += "increase" },
                    onUnitClick = { units += it },
                    onAdd = { adds++ },
                )
            }
        }
    }

    @Test
    fun `typed name is reported`() {
        composeRule.onNode(hasSetTextAction() and hasContentDescription("Dodaj stavku")).performTextInput("Jaja")

        assertEquals(listOf("Jaja"), names)
    }

    @Test
    fun `stepper reports its clicks`() {
        composeRule.onNodeWithContentDescription("Povećaj količinu").performClick()
        composeRule.onNodeWithContentDescription("Smanji količinu").performClick()

        assertEquals(listOf("increase", "decrease"), steps)
    }

    @Test
    fun `typed quantity is reported as a number`() {
        val field = composeRule.onNodeWithContentDescription("Količina")

        field.performTextReplacement("350")
        field.performTextReplacement("2,5 kg")
        field.performTextReplacement("")

        assertEquals(listOf(350, 25, null), quantities)
    }

    @Test
    fun `click on the quantity selects it so that typing replaces it`() {
        composeRule.onNodeWithContentDescription("Količina").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Količina").performTextInput("8")

        assertEquals(listOf<Int?>(8), quantities)
    }

    @Test
    fun `clicked unit is reported`() {
        composeRule.onNodeWithText("kom").assertIsSelected()

        composeRule.onNodeWithText("kg").performClick()

        assertEquals(listOf(2), units)
    }

    @Test
    fun `add button reports a click`() {
        composeRule.onNode(hasContentDescription("Dodaj stavku") and hasClickAction() and !hasSetTextAction())
            .performClick()

        assertEquals(1, adds)
    }
}
