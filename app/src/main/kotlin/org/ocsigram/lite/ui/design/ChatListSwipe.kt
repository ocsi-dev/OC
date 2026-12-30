@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package org.ocsigram.lite.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.ocsigram.lite.R

@Composable
fun SwipeableChatRow(
    isPinned: Boolean,
    isInArchive: Boolean,
    enabled: Boolean,
    onArchive: () -> Unit,
    onPin: () -> Unit,
    colors: ChatListColors,
    content: @Composable () -> Unit,
) {
    val currentOnArchive by rememberUpdatedState(onArchive)
    val currentOnPin by rememberUpdatedState(onPin)
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> currentOnArchive()
                SwipeToDismissBoxValue.StartToEnd -> currentOnPin()
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false
        },
    )

    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = enabled,
        enableDismissFromEndToStart = enabled,
        backgroundContent = {
            val direction = state.dismissDirection
            if (direction == SwipeToDismissBoxValue.Settled) return@SwipeToDismissBox
            val isPinAction = direction == SwipeToDismissBoxValue.StartToEnd
            val background = if (isPinAction) colors.swipePin else colors.swipeArchive
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background)
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.align(
                        if (isPinAction) Alignment.CenterStart else Alignment.CenterEnd,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val label = if (isPinAction) {
                        if (isPinned) R.string.chat_action_unpin else R.string.chat_action_pin
                    } else if (isInArchive) {
                        R.string.chat_action_unarchive
                    } else R.string.chat_menu_archive
                    if (isPinAction) Icon(OcsiIcons.Pin, contentDescription = null, tint = Color.White)
                    else Icon(OcsiIcons.Archive, contentDescription = null, tint = Color.White)
                    Text(
                        text = stringResource(label),
                        color = Color.White,
                    )
                }
            }
        },
        content = {
            val swiping = state.dismissDirection != SwipeToDismissBoxValue.Settled
            Box(
                Modifier.background(
                    if (swiping) MaterialTheme.colorScheme.surface else Color.Transparent,
                ),
            ) { content() }
        },
    )
}
