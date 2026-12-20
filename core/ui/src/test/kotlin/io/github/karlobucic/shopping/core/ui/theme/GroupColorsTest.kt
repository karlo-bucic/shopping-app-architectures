package io.github.karlobucic.shopping.core.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class GroupColorsTest {

    @Test
    fun `first five groups get different colors`() {
        val colors = (1L..5L).map { groupColors(it) }

        assertEquals(5, colors.toSet().size)
    }

    @Test
    fun `colors repeat after the palette runs out`() {
        assertEquals(groupColors(1), groupColors(6))
    }
}
