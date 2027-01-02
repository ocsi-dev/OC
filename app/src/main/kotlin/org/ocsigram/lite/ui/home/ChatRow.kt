@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package org.ocsigram.lite.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import java.io.File
import org.ocsigram.lite.data.chats.ChatRepository
import org.ocsigram.lite.data.chats.ChatRowModel
import org.ocsigram.lite.data.chats.DeliveryState
import org.ocsigram.lite.data.chats.PreviewKind
import org.ocsigram.lite.data.chats.firstSymbol
import org.ocsigram.lite.ui.design.ChatListColors
import org.ocsigram.lite.ui.design.chatListColors
import org.ocsigram.lite.ui.design.FloatingTabItem
import org.ocsigram.lite.ui.design.OcsiBottomRow
import org.ocsigram.lite.ui.design.OcsiTopBar
import org.ocsigram.lite.ui.design.OcsiIcons
import org.ocsigram.lite.settings.AppSettings
import org.ocsigram.lite.settings.ThemeMode
import org.ocsigram.lite.settings.SwipeAction
import org.ocsigram.lite.tdlib.ConnectionState
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.Tab
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import org.ocsigram.lite.R
import org.ocsigram.lite.data.chats.ChatListKey
import org.ocsigram.lite.data.chats.SelectedChat
import org.ocsigram.lite.data.chats.SelectionActions
import org.ocsigram.lite.data.chats.computeSelectionActions
import org.ocsigram.lite.common.AppError
import org.ocsigram.lite.data.chats.ChatRepository.ChatFolderModel
import org.ocsigram.lite.data.chats.ChatRepository.ArchiveSummary
import org.ocsigram.lite.common.notify.NotificationCenter
import org.ocsigram.lite.common.notify.NoticeAction
import org.ocsigram.lite.common.notify.NoticeText
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material.icons.rounded.ArrowBack
import org.ocsigram.lite.ui.design.LocalNoticeBottomOffset
import org.ocsigram.lite.ui.design.PinnedPosition
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.ocsigram.lite.common.Outcome
import org.ocsigram.lite.ui.design.SwipeableChatRow
import org.ocsigram.lite.ui.design.OcsiChip
import org.ocsigram.lite.ui.design.StretchOrScrollRow
import org.ocsigram.lite.ui.design.ocsiCard
import org.ocsigram.lite.ui.design.foundation.LocalOcsiDarkTheme

private val reportListTimeFormatter = DateTimeFormatter
    .ofPattern("dd.MM HH:mm")
    .withZone(ZoneId.systemDefault())

@Composable
internal fun ArchiveRow(
    summary: ArchiveSummary,
    archiveChats: List<ChatRowModel>,
    colors: ChatListColors,
    onClick: () -> Unit,
) {
    val preview = archiveChats.take(3).joinToString(", ") { it.title }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.5.dp)
            .height(64.dp)
            .ocsiCard()
            .combinedClickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Archive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.chat_menu_archive),
                style = colors.titleStyle,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = preview,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = colors.previewStyle,
            )
        }
        Spacer(Modifier.width(8.dp))
        if (summary.mentionCount > 0 && summary.mentionCount >= summary.unreadCount) {
            Badge(
                modifier = Modifier.height(20.dp).widthIn(min = 20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                Text("@", color = Color.White, fontSize = 11.sp)
            }
        } else if (summary.unreadCount > 0) {
            Badge(
                modifier = Modifier.height(20.dp).widthIn(min = 20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                Text(summary.unreadCount.toString())
            }
        }
    }
}

@Composable
internal fun PlaceholderTab(selectedTab: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                if (selectedTab == 1) OcsiIcons.SettingsTab else OcsiIcons.ProfileTab,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.chat_tab_placeholder),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun ChatRow(
    model: ChatRowModel,
    colors: ChatListColors,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    selected: Boolean,
    repository: ChatRepository,
    pinned: PinnedPosition = PinnedPosition.None,
    modifier: Modifier = Modifier,
) {
    val isGrouped = pinned != PinnedPosition.None
    LaunchedEffect(model.chatId) { repository.ensureAvatar(model.chatId) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .ocsiCard(selected, pinned)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChatAvatar(model, colors, selected)
        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = model.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                    style = colors.titleStyle.copy(
                        color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isGrouped) FontWeight.Bold else colors.titleStyle.fontWeight,
                    ),
                )
                if (model.isVerified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = colors.verified,
                        modifier = Modifier.size(16.dp),
                    )
                }
                if (model.isScam) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.chat_badge_scam),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                } else if (model.isFake) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.chat_badge_fake),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (model.isMuted) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = colors.mutedIcon,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                model.senderPrefix?.let { sender ->
                    Text(
                        text = "$sender:",
                        modifier = Modifier.widthIn(max = 120.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = colors.previewStyle.copy(
                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                            else if (model.previewKind == PreviewKind.Draft) colors.draft
                            else colors.typing,
                        ),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                if (model.isPhoto) {
                    Icon(
                        Icons.Rounded.Image,
                        contentDescription = null,
                        tint = colors.preview,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = model.previewText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    style = colors.previewStyle.copy(
                        color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                        else when (model.previewKind) {
                            PreviewKind.Draft -> colors.draft
                            PreviewKind.Typing -> colors.typing
                            else -> if (isGrouped) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f) else colors.preview
                        },
                    ),
                )
            }
        }

        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                model.delivery?.let { delivery ->
                    Icon(
                        imageVector = when (delivery) {
                            DeliveryState.Sending -> Icons.Rounded.Schedule
                            DeliveryState.Sent -> Icons.Rounded.Done
                            DeliveryState.Read -> Icons.Rounded.DoneAll
                            DeliveryState.Failed -> Icons.Rounded.Error
                        },
                        contentDescription = null,
                        tint = when (delivery) {
                            DeliveryState.Read -> colors.deliveryRead
                            DeliveryState.Failed -> colors.deliveryFailed
                            else -> colors.deliverySent
                        },
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                }
                Text(model.timeText, style = colors.timeStyle)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (model.hasUnreadReaction) {
                    Icon(
                        Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = colors.verified,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                if (model.hasUnreadMention) {
                    Box(
                        Modifier.size(20.dp).background(colors.verified, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("@", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                when {
                    model.unreadCount > 0 || model.isMarkedUnread ->
                        UnreadCounter(model, colors)
                    model.isPinned ->
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = colors.pinnedIcon,
                            modifier = Modifier.size(16.dp),
                        )
                }
            }
        }
    }
}

@Composable
internal fun UnreadCounter(model: ChatRowModel, colors: ChatListColors) {
    val text = if (model.unreadCount > 0) model.unreadCount.toString() else ""
    Badge(
        modifier = Modifier
            .height(20.dp)
            .widthIn(min = 20.dp)
            .then(
                if (model.isMuted) Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                else Modifier,
            ),
        containerColor = if (model.isMuted) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
        contentColor = if (model.isMuted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary,
    ) {
        if (text.isNotEmpty()) Text(text, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun ChatAvatar(model: ChatRowModel, colors: ChatListColors, selected: Boolean = false) {
    val cookie = MaterialShapes.Cookie9Sided.toShape()
    val avatarShape = cookie
    Box(
        Modifier.size(54.dp),
    ) {
        Box(
            Modifier.matchParentSize().clip(avatarShape),
            contentAlignment = Alignment.Center,
        ) {
            if (model.isSavedMessages) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp),
                    )
                }
            } else if (model.avatar.path != null) {
                AsyncImage(
                    model = File(model.avatar.path),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(avatarShape),
                )
            } else {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = model.avatar.initials,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = selected,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp),
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (model.isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(12.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(2.dp)
                    .background(colors.online, CircleShape),
            )
        }
    }
}
