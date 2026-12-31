package io.github.karlobucic.shopping.mvp.lists

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.ui.component.AllGroupsChip
import io.github.karlobucic.shopping.core.ui.component.DeleteGroupDialog
import io.github.karlobucic.shopping.core.ui.component.DeleteListDialog
import io.github.karlobucic.shopping.core.ui.component.GroupChip
import io.github.karlobucic.shopping.core.ui.component.GroupHeader
import io.github.karlobucic.shopping.core.ui.component.GroupOption
import io.github.karlobucic.shopping.core.ui.component.NewListButton
import io.github.karlobucic.shopping.core.ui.component.NewListForm
import io.github.karlobucic.shopping.core.ui.component.NewListSheet
import io.github.karlobucic.shopping.core.ui.component.NoListsMessage
import io.github.karlobucic.shopping.core.ui.component.ShoppingListCard
import io.github.karlobucic.shopping.core.ui.component.SwipeToDelete
import io.github.karlobucic.shopping.core.ui.theme.groupColors
import io.github.karlobucic.shopping.mvp.R
import io.github.karlobucic.shopping.mvp.base.AttachView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ListsScreen(
    presenter: ListsContract.Presenter,
    onListClick: (Long) -> Unit,
) {
    val currentOnListClick by rememberUpdatedState(onListClick)
    val view = remember { ListsViewState(onOpenList = { currentOnListClick(it) }) }
    AttachView(presenter, view)

    Scaffold(
        floatingActionButton = { NewListButton(onClick = presenter::openNewList) },
    ) { innerPadding ->
        // Waits for the content, because an empty column would forget how far it was scrolled.
        view.content?.let { ListsColumn(it, view.isEmpty, presenter, innerPadding) }
    }
    view.deleteRequest?.let { request ->
        DeleteRequestDialog(request, onConfirm = presenter::confirmDelete, onDismiss = presenter::cancelDelete)
    }
    view.newList?.let { input ->
        NewListSheet(onDismiss = presenter::closeNewList) {
            NewListForm(
                name = input.name,
                groups = view.content?.groups.orEmpty().map { GroupOption(it.id, it.name, it.colorIndex) },
                selectedGroupId = input.selectedGroupId,
                isNewGroup = input.isNewGroup,
                newGroupName = input.newGroupName,
                newGroupColorIndex = input.newGroupColorIndex,
                onNameChange = presenter::changeNewListName,
                onGroupClick = presenter::toggleNewListGroup,
                onNewGroupClick = presenter::toggleNewGroup,
                onNewGroupNameChange = presenter::changeNewGroupName,
                onNewGroupColorClick = presenter::changeNewGroupColor,
                onSave = presenter::saveNewList,
                isNameError = input.isNameError,
                isNewGroupNameError = input.isNewGroupNameError,
            )
        }
    }
}

@Composable
private fun DeleteRequestDialog(
    request: DeleteRequest,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    when (request) {
        is DeleteRequest.OfList -> DeleteListDialog(request.name, onConfirm, onDismiss)
        is DeleteRequest.OfGroup -> DeleteGroupDialog(request.name, request.listCount, onConfirm, onDismiss)
    }
}

@Composable
private fun ListsColumn(
    content: ListsContent,
    isEmpty: Boolean,
    presenter: ListsContract.Presenter,
    innerPadding: PaddingValues,
) {
    LazyColumn(
        contentPadding = innerPadding + PaddingValues(top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { ListsTitle(Modifier.padding(horizontal = ScreenPadding)) }
        if (content.groups.isNotEmpty()) {
            item {
                GroupFilter(content.groups, content.selectedGroupId, presenter::selectGroup, presenter::askToDeleteGroup)
            }
        }
        if (isEmpty) {
            item { NoListsMessage() }
        }
        content.sections.forEach { section ->
            val colors = groupColors(section.group.colorIndex)
            item(key = "group-${section.group.id}") {
                GroupHeader(
                    name = section.group.name,
                    colors = colors,
                    onLongClick = { presenter.askToDeleteGroup(section.group) },
                    modifier = Modifier
                        .animateItem()
                        .padding(horizontal = ScreenPadding),
                )
            }
            items(section.lists, key = { it.id }) { list ->
                SwipeToDelete(
                    onDelete = { presenter.askToDeleteList(list) },
                    modifier = Modifier
                        .animateItem()
                        .padding(horizontal = ScreenPadding),
                ) {
                    ShoppingListCard(
                        name = list.name,
                        boughtCount = list.boughtCount,
                        itemCount = list.itemCount,
                        isCompleted = list.isCompleted,
                        colors = colors,
                        onClick = { presenter.clickList(list.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ListsTitle(modifier: Modifier = Modifier) {
    val today = remember { LocalDate.now().format(DateFormat).replaceFirstChar { it.uppercase() } }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        Text(
            text = today,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.my_lists),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun GroupFilter(
    groups: List<Group>,
    selectedGroupId: Long?,
    onGroupSelect: (Long?) -> Unit,
    onGroupDelete: (Group) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding),
    ) {
        AllGroupsChip(selected = selectedGroupId == null, onClick = { onGroupSelect(null) })
        groups.forEach { group ->
            GroupChip(
                name = group.name,
                selected = group.id == selectedGroupId,
                colors = groupColors(group.colorIndex),
                onClick = { onGroupSelect(group.id) },
                onLongClick = { onGroupDelete(group) },
            )
        }
    }
}

private val ScreenPadding = 20.dp
private val DateFormat = DateTimeFormatter.ofPattern("EEEE, d. MMMM", Locale.forLanguageTag("hr"))
