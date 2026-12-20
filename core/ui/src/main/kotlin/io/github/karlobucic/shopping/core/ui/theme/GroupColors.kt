package io.github.karlobucic.shopping.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Shades of one pastel colour, used for everything that belongs to a group. */
@Immutable
data class GroupColors(
    val container: Color,
    val track: Color,
    val accent: Color,
    val content: Color,
    val contentVariant: Color,
)

private val Mint = GroupColors(
    container = Color(0xFFE1F5EE),
    track = Color(0xFF9FE1CB),
    accent = Color(0xFF1D9E75),
    content = Color(0xFF085041),
    contentVariant = Color(0xFF0F6E56),
)

private val Lavender = GroupColors(
    container = Color(0xFFEEEDFE),
    track = Color(0xFFCECBF6),
    accent = Color(0xFF7F77DD),
    content = Color(0xFF3C3489),
    contentVariant = Color(0xFF534AB7),
)

private val Peach = GroupColors(
    container = Color(0xFFFAECE7),
    track = Color(0xFFF5C4B3),
    accent = Color(0xFFD85A30),
    content = Color(0xFF712B13),
    contentVariant = Color(0xFF993C1D),
)

private val Rose = GroupColors(
    container = Color(0xFFFBEAF0),
    track = Color(0xFFF4C0D1),
    accent = Color(0xFFD4537E),
    content = Color(0xFF72243E),
    contentVariant = Color(0xFF993556),
)

private val Honey = GroupColors(
    container = Color(0xFFFAEEDA),
    track = Color(0xFFFAC775),
    accent = Color(0xFFBA7517),
    content = Color(0xFF633806),
    contentVariant = Color(0xFF854F0B),
)

private val Palette = listOf(Mint, Lavender, Peach, Rose, Honey)

/** Picks a colour from the group id, so a group keeps its colour without storing it. */
fun groupColors(groupId: Long): GroupColors = Palette[(groupId - 1).mod(Palette.size)]
