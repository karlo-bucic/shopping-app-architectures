package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import io.github.karlobucic.shopping.core.ui.theme.groupColors
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ListDetailHeaderTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `header shows the group, name and progress`() {
        showHeader(boughtCount = 2, itemCount = 8)

        composeRule.onNodeWithText("Hrana").assertIsDisplayed()
        composeRule.onNodeWithText("Tjedna kupovina").assertIsDisplayed()
        composeRule.onNodeWithText("2/8").assertIsDisplayed()
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.25f, 0f..1f))).assertIsDisplayed()
    }

    @Test
    fun `empty list has no progress`() {
        showHeader(boughtCount = 0, itemCount = 0)

        composeRule.onNodeWithText("0/0").assertIsDisplayed()
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0f, 0f..1f))).assertIsDisplayed()
    }

    private fun showHeader(boughtCount: Int, itemCount: Int) {
        composeRule.setContent {
            ShoppingTheme {
                ListDetailHeader(
                    name = "Tjedna kupovina",
                    groupName = "Hrana",
                    boughtCount = boughtCount,
                    itemCount = itemCount,
                    colors = groupColors(1),
                )
            }
        }
    }
}
