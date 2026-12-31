package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import kotlinx.coroutines.launch

/**
 * Lets [content] be swiped to the right to delete it.
 *
 * The content slides back after [onDelete], so the caller can still ask for a
 * confirmation and the content is in its place if the user cancels.
 */
@Composable
fun SwipeToDelete(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = rememberSwipeToDismissBoxState(positionalThreshold = { width -> width * SWIPE_THRESHOLD })
    val scope = rememberCoroutineScope()
    val deleteLabel = stringResource(R.string.delete_list)
    SwipeToDismissBox(
        state = state,
        backgroundContent = { DeleteBackground() },
        enableDismissFromEndToStart = false,
        onDismiss = {
            onDelete()
            scope.launch { state.reset() }
        },
        // Screen readers cannot swipe, so they get the same option as an action.
        modifier = modifier.semantics {
            customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDelete(); true })
        },
    ) {
        content()
    }
}

@Composable
private fun DeleteBackground() {
    val scheme = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.errorContainer, MaterialTheme.shapes.medium)
            .padding(start = 20.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_delete),
            contentDescription = null,
            tint = scheme.onErrorContainer,
        )
    }
}

private const val SWIPE_THRESHOLD = 0.4f
