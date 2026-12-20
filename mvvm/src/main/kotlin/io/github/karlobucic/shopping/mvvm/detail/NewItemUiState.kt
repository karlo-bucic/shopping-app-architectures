package io.github.karlobucic.shopping.mvvm.detail

data class NewItemUiState(
    val name: String = "",
    val quantity: Int = 1,
    val isNameError: Boolean = false,
)
