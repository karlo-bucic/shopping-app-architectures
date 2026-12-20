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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.ui.component.AllGroupsChip
import io.github.karlobucic.shopping.core.ui.component.GroupChip
import io.github.karlobucic.shopping.core.ui.component.GroupHeader
import io.github.karlobucic.shopping.core.ui.component.GroupOption
import io.github.karlobucic.shopping.core.ui.component.NewListForm
import io.github.karlobucic.shopping.core.ui.component.NewListSheet
import io.github.karlobucic.shopping.core.ui.component.NoListsMessage
import io.github.karlobucic.shopping.core.ui.component.ShoppingListCard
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

    ListsContent(
        uiState = uiState,
        onGroupSelect = viewModel::selectGroup,
        onListClick = onListClick,
        onNewListClick = viewModel::openNewList,
    )
    newList?.let { form ->
        NewListSheet(onDismiss = viewModel::closeNewList) {
            NewListForm(
                name = form.name,
                groups = uiState.groups.map { GroupOption(it.id, it.name) },
                selectedGroupId = form.selectedGroupId,
                isNewGroup = form.isNewGroup,
                newGroupName = form.newGroupName,
                onNameChange = viewModel::changeNewListName,
                onGroupClick = viewModel::toggleNewListGroup,
                onNewGroupClick = viewModel::toggleNewGroup,
                onNewGroupNameChange = viewModel::changeNewGroupName,
                onSave = viewModel::saveNewList,
                isNameError = form.isNameError,
                isNewGroupNameError = form.isNewGroupNameError,
            )
        }
    }
}

@Composable
private fun ListsContent(
    uiState: ListsUiState,
    onGroupSelect: (Long?) -> Unit,
    onListClick: (Long) -> Unit,
    onNewListClick: () -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewListClick,
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                Icon(painterResource(UiR.drawable.ic_add), contentDescription = stringResource(UiR.string.new_list))
            }
        },
    ) { innerPadding ->
        LazyColumn(
            contentPadding = innerPadding + PaddingValues(top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { ListsTitle(Modifier.padding(horizontal = ScreenPadding)) }
            if (uiState.groups.isNotEmpty()) {
                item { GroupFilter(uiState.groups, uiState.selectedGroupId, onGroupSelect) }
            }
            if (uiState.isEmpty) {
                item { NoListsMessage() }
            }
            uiState.sections.forEach { section ->
                val colors = groupColors(section.group.id)
                item(key = "group-${section.group.id}") {
                    GroupHeader(
                        name = section.group.name,
                        colors = colors,
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = ScreenPadding)
                            .padding(top = 8.dp),
                    )
                }
                items(section.lists, key = { it.id }) { list ->
                    ShoppingListCard(
                        name = list.name,
                        boughtCount = list.boughtCount,
                        itemCount = list.itemCount,
                        isCompleted = list.isCompleted,
                        colors = colors,
                        onClick = { onListClick(list.id) },
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = ScreenPadding),
                    )
                }
            }
        }
    }
}

@Composable
private fun ListsTitle(modifier: Modifier = Modifier) {
    val today = remember { LocalDate.now().format(DateFormat).replaceFirstChar { it.uppercase() } }
    Column(modifier = modifier) {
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
                colors = groupColors(group.id),
                onClick = { onGroupSelect(group.id) },
            )
        }
    }
}

private val ScreenPadding = 20.dp
private val DateFormat = DateTimeFormatter.ofPattern("EEEE, d. MMMM", Locale.forLanguageTag("hr"))
