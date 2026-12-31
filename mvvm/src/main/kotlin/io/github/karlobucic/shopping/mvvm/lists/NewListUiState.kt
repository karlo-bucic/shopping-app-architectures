package io.github.karlobucic.shopping.mvvm.lists

data class NewListUiState(
    val name: String = "",
    val isNameError: Boolean = false,
    val selectedGroupId: Long? = null,
    val isNewGroup: Boolean = false,
    val newGroupName: String = "",
    val isNewGroupNameError: Boolean = false,
    val newGroupColorIndex: Int = 0,
)
