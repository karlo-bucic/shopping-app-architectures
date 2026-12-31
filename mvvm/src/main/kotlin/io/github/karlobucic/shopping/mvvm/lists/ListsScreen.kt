package io.github.karlobucic.shopping.mvvm.lists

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import io.github.karlobucic.shopping.mvvm.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import io.github.karlobucic.shopping.core.ui.R as UiR

@Composable
fun ListsScreen(
    viewModel: ListsViewModel,
    onListClick: (Long) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val newList by viewModel.newList.collectAsStateWithLifecycle()
    val deleteRequest by viewModel.deleteRequest.collectAsStateWithLifecycle()

    ListsContent(
        uiState = uiState,
        onGroupSelect = viewModel::selectGroup,
        onListClick = onListClick,
        onNewListClick = viewModel::openNewList,
        onListDelete = viewModel::askToDeleteList,
        onGroupDelete = viewModel::askToDeleteGroup,
    )
    deleteRequest?.let { request ->
        DeleteRequestDialog(request, onConfirm = viewModel::confirmDelete, onDismiss = viewModel::cancelDelete)
    }
    newList?.let { form ->
        NewListSheet(onDismiss = viewModel::closeNewList) {
            NewListForm(
                name = form.name,
                groups = uiState.groups.map { GroupOption(it.id, it.name, it.colorIndex) },
                selectedGroupId = form.selectedGroupId,
                isNewGroup = form.isNewGroup,
                newGroupName = form.newGroupName,
                newGroupColorIndex = form.newGroupColorIndex,
                onNameChange = viewModel::changeNewListName,
                onGroupClick = viewModel::toggleNewListGroup,
                onNewGroupClick = viewModel::toggleNewGroup,
                onNewGroupNameChange = viewModel::changeNewGroupName,
                onNewGroupColorClick = viewModel::changeNewGroupColor,
                onSave = viewModel::saveNewList,
                isNameError = form.isNameError,
                isNewGroupNameError = form.isNewGroupNameError,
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
private fun ListsContent(
    uiState: ListsUiState,
    onGroupSelect: (Long?) -> Unit,
    onListClick: (Long) -> Unit,
    onNewListClick: () -> Unit,
    onListDelete: (ListItem) -> Unit,
    onGroupDelete: (Group) -> Unit,
) {
    Scaffold(
        floatingActionButton = { NewListButton(onClick = onNewListClick) },
    ) { innerPadding ->
        LazyColumn(
            contentPadding = innerPadding + PaddingValues(top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { ListsTitle(Modifier.padding(horizontal = ScreenPadding)) }
            if (uiState.groups.isNotEmpty()) {
                item { GroupFilter(uiState.groups, uiState.selectedGroupId, onGroupSelect, onGroupDelete) }
            }
            if (uiState.isEmpty) {
                item { NoListsMessage() }
            }
            uiState.sections.forEach { section ->
                val colors = groupColors(section.group.colorIndex)
                item(key = "group-${section.group.id}") {
                    GroupHeader(
                        name = section.group.name,
                        colors = colors,
                        onLongClick = { onGroupDelete(section.group) },
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = ScreenPadding),
                    )
                }
                items(section.lists, key = { it.id }) { list ->
                    SwipeToDelete(
                        onDelete = { onListDelete(list) },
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
                            onClick = { onListClick(list.id) },
                        )
                    }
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
