package io.github.karlobucic.shopping.mvp

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertNotSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `unsaved form survives a rotation`() {
        val oldActivity = composeRule.activity
        composeRule.onNodeWithContentDescription("Nova lista").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Ljekarna")

        // Android does the same when the phone is rotated: a new activity replaces the old one.
        composeRule.activityRule.scenario.recreate()

        assertNotSame(oldActivity, composeRule.activity)
        composeRule.onNode(hasSetTextAction()).assertTextContains("Ljekarna")
    }
}
