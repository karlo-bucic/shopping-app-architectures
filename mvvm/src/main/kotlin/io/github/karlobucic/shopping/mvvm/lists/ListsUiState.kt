package io.github.karlobucic.shopping.mvvm.lists

import io.github.karlobucic.shopping.core.data.model.Group

/**
 * [groups] are the filter options, so they stay the same when [selectedGroupId] hides some [sections].
 * [isEmpty] stays false until the lists are loaded.
 */
data class ListsUiState(
    val groups: List<Group> = emptyList(),
    val selectedGroupId: Long? = null,
    val sections: List<GroupSection> = emptyList(),
    val isEmpty: Boolean = false,
)

data class GroupSection(
    val group: Group,
    val lists: List<ListItem>,
)

data class ListItem(
    val id: Long,
    val name: String,
    val boughtCount: Int,
    val itemCount: Int,
    val isCompleted: Boolean,
)
