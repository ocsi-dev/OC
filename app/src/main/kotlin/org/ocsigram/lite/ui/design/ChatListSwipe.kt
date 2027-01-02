@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package org.ocsigram.lite.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.ocsigram.lite.R
import org.ocsigram.lite.settings.SwipeAction

@Composable
fun SwipeableChatRow(
    isPinned: Boolean,
    isInArchive: Boolean,
    enabled: Boolean,
    pinned: PinnedPosition = PinnedPosition.None,
    leftSwipeAction: SwipeAction = SwipeAction.ARCHIVE,
    rightSwipeAction: SwipeAction = SwipeAction.PIN,
    onLeftSwipe: (SwipeAction) -> Unit = {},
    onRightSwipe: (SwipeAction) -> Unit = {},
    onArchive: () -> Unit,
    onPin: () -> Unit,
    colors: ChatListColors,
    content: @Composable () -> Unit,
) {
    val currentOnLeft by rememberUpdatedState(onLeftSwipe)
    val currentOnRight by rememberUpdatedState(onRightSwipe)
    val currentLeftAction by rememberUpdatedState(leftSwipeAction)
    val currentRightAction by rememberUpdatedState(rightSwipeAction)
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> currentOnRight(currentRightAction)
                SwipeToDismissBoxValue.EndToStart -> currentOnLeft(currentLeftAction)
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false
        },
    )

    SwipeToDismissBox(
        modifier = Modifier
            .padding(start = 8.dp, end = 8.dp, top = pinned.topGap, bottom = pinned.bottomGap)
            .clip(pinned.shape()),
        state = state,
        enableDismissFromStartToEnd = enabled,
        enableDismissFromEndToStart = enabled,
        backgroundContent = {
            val direction = state.dismissDirection
            if (direction == SwipeToDismissBoxValue.Settled) return@SwipeToDismissBox
            val fromStart = direction == SwipeToDismissBoxValue.StartToEnd
            val action = if (fromStart) rightSwipeAction else leftSwipeAction
            val isPinAction = action == SwipeAction.PIN
            val background = if (isPinAction) colors.swipePin else colors.swipeArchive
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background)
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.align(if (fromStart) Alignment.CenterStart else Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val label = when (action) {
                        SwipeAction.PIN ->
                            if (isPinned) R.string.chat_action_unpin else R.string.chat_action_pin
                        SwipeAction.READ ->
                            R.string.chat_action_read
                        SwipeAction.ARCHIVE ->
                            if (isInArchive) R.string.chat_action_unarchive
                            else R.string.chat_menu_archive
                        SwipeAction.MUTE -> R.string.chat_action_mute
                        SwipeAction.DELETE -> R.string.chat_action_delete
                        SwipeAction.FOLDERS -> R.string.chat_folder_all
                    }
                    if (isPinAction) Icon(
                        OcsiIcons.Pin,
                        contentDescription = stringResource(label),
                        tint = Color.White,
                    )
                    else Icon(
                        OcsiIcons.Archive,
                        contentDescription = stringResource(label),
                        tint = Color.White,
                    )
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
