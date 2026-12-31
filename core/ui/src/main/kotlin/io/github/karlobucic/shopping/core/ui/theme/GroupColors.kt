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

private val Sky = GroupColors(
    container = Color(0xFFE1F3FE),
    track = Color(0xFF9DDAFE),
    accent = Color(0xFF0391C9),
    content = Color(0xFF01435F),
    contentVariant = Color(0xFF02628A),
)

private val Lime = GroupColors(
    container = Color(0xFFECF4E0),
    track = Color(0xFFCAE2A1),
    accent = Color(0xFF72941D),
    content = Color(0xFF324501),
    contentVariant = Color(0xFF4C6507),
)

private val Lilac = GroupColors(
    container = Color(0xFFF7EBFE),
    track = Color(0xFFE5C0FC),
    accent = Color(0xFFA369C5),
    content = Color(0xFF4D2D5F),
    contentVariant = Color(0xFF704589),
)

private val Aqua = GroupColors(
    container = Color(0xFFDCF6F8),
    track = Color(0xFF85E3E8),
    accent = Color(0xFF03999F),
    content = Color(0xFF034649),
    contentVariant = Color(0xFF04686C),
)

private val Lemon = GroupColors(
    container = Color(0xFFF4F1DC),
    track = Color(0xFFE5D994),
    accent = Color(0xFF988708),
    content = Color(0xFF463D01),
    contentVariant = Color(0xFF685B02),
)

private val Orchid = GroupColors(
    container = Color(0xFFFDE9F8),
    track = Color(0xFFF7BBE9),
    accent = Color(0xFFBA61A8),
    content = Color(0xFF592850),
    contentVariant = Color(0xFF813F74),
)

private val Cornflower = GroupColors(
    container = Color(0xFFE9F1FE),
    track = Color(0xFFB9D2FF),
    accent = Color(0xFF5483DD),
    content = Color(0xFF223B6C),
    contentVariant = Color(0xFF36589B),
)

private val Sand = GroupColors(
    container = Color(0xFFF5EFE8),
    track = Color(0xFFDFCEB9),
    accent = Color(0xFF9A8261),
    content = Color(0xFF483B29),
    contentVariant = Color(0xFF69583F),
)

private val Stone = GroupColors(
    container = Color(0xFFEBF1F8),
    track = Color(0xFFC9D2DD),
    accent = Color(0xFF7B8798),
    content = Color(0xFF373E47),
    contentVariant = Color(0xFF525C68),
)

/** The order must not change, because groups are saved with a position in this list. */
private val Palette = listOf(
    Mint,
    Lavender,
    Peach,
    Rose,
    Honey,
    Sky,
    Lime,
    Lilac,
    Aqua,
    Lemon,
    Orchid,
    Cornflower,
    Sand,
    Stone,
)

/** How many different colours [groupColors] can return. */
val GROUP_COLOR_COUNT: Int = Palette.size

/** Colour at the given position of the palette. Positions past the end start again from the first colour. */
fun groupColors(colorIndex: Int): GroupColors = Palette[colorIndex.mod(Palette.size)]
