package io.github.karlobucic.shopping.core.data.model

/** [colorIndex] is a position in the colour palette of the app, which the data layer knows nothing about. */
data class Group(
    val id: Long,
    val name: String,
    val colorIndex: Int = 0,
)
