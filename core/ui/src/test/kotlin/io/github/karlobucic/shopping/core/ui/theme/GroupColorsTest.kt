package io.github.karlobucic.shopping.core.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class GroupColorsTest {

    @Test
    fun `every position of the palette has its own color`() {
        val colors = List(GROUP_COLOR_COUNT) { groupColors(it) }

        assertEquals(GROUP_COLOR_COUNT, colors.toSet().size)
    }

    @Test
    fun `colors repeat after the palette runs out`() {
        assertEquals(groupColors(0), groupColors(GROUP_COLOR_COUNT))
    }
}
