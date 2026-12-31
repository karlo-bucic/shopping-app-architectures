package io.github.karlobucic.shopping.mvp.lists

import io.github.karlobucic.shopping.core.data.model.Group

/** [groups] are the filter options, so they stay the same when [selectedGroupId] hides some [sections]. */
data class ListsContent(
    val groups: List<Group>,
    val selectedGroupId: Long?,
    val sections: List<GroupSection>,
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

/** What the user has entered in the form for a new list. */
data class NewListInput(
    val name: String = "",
    val isNameError: Boolean = false,
    val selectedGroupId: Long? = null,
    val isNewGroup: Boolean = false,
    val newGroupName: String = "",
    val isNewGroupNameError: Boolean = false,
    val newGroupColorIndex: Int = 0,
)
