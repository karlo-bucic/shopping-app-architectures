package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.groupColors

@Immutable
data class GroupOption(
    val id: Long,
    val name: String,
    val colorIndex: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewListSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        content()
    }
}

/** Content of [NewListSheet]. With no group selected and [isNewGroup] off, the default group hint applies. */
@Composable
fun NewListForm(
    name: String,
    groups: List<GroupOption>,
    selectedGroupId: Long?,
    isNewGroup: Boolean,
    newGroupName: String,
    newGroupColorIndex: Int,
    onNameChange: (String) -> Unit,
    onGroupClick: (Long) -> Unit,
    onNewGroupClick: () -> Unit,
    onNewGroupNameChange: (String) -> Unit,
    onNewGroupColorClick: (Int) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    isNameError: Boolean = false,
    isNewGroupNameError: Boolean = false,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
    ) {
        Text(text = stringResource(R.string.new_list), style = MaterialTheme.typography.titleLarge)
        FieldLabel(stringResource(R.string.list_name))
        FilledInput(
            value = name,
            onValueChange = onNameChange,
            label = stringResource(R.string.list_name),
            isError = isNameError,
            onDone = onSave,
            modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel(stringResource(R.string.group))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            groups.forEach { group ->
                GroupChip(
                    name = group.name,
                    selected = group.id == selectedGroupId,
                    colors = groupColors(group.colorIndex),
                    onClick = { onGroupClick(group.id) },
                )
            }
            NewGroupChip(selected = isNewGroup, onClick = onNewGroupClick)
        }
        if (isNewGroup) {
            FilledInput(
                value = newGroupName,
                onValueChange = onNewGroupNameChange,
                label = stringResource(R.string.new_group_name),
                placeholder = stringResource(R.string.new_group_name),
                isError = isNewGroupNameError,
                onDone = onSave,
                modifier = Modifier.fillMaxWidth(),
            )
            FieldLabel(stringResource(R.string.group_color))
            GroupColorPicker(selectedIndex = newGroupColorIndex, onColorClick = onNewGroupColorClick)
        } else if (selectedGroupId == null) {
            Text(
                text = stringResource(R.string.default_group_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Button(
            onClick = onSave,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .heightIn(min = 52.dp),
        ) {
            Text(text = stringResource(R.string.save_list), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
    )
}
