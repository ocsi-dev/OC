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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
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
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.ocsigram.lite.common.Outcome
import org.ocsigram.lite.ui.design.SwipeableChatRow
import org.ocsigram.lite.ui.design.pinnedPosition
import org.ocsigram.lite.ui.design.OcsiChip
import org.ocsigram.lite.ui.design.StretchOrScrollRow
import org.ocsigram.lite.ui.design.ocsiCard
import org.ocsigram.lite.ui.design.foundation.LocalOcsiDarkTheme

private val reportListTimeFormatter = DateTimeFormatter
    .ofPattern("dd.MM HH:mm")
    .withZone(ZoneId.systemDefault())

private sealed interface HomeDestination {
    data object Tabs : HomeDestination
    data object Archive : HomeDestination
}
private enum class HomePage { Chats, Settings, Profile, Archive }

private enum class SearchFilter { Chats, Media, Links, Files, Voice }

@Composable
fun HomeScreen(
    chatRepository: ChatRepository,
    connectionState: ConnectionState,
    appSettings: AppSettings,
    onLogOut: () -> Unit,
    notifications: NotificationCenter? = null,
    onChatClick: (Long) -> Unit = {},
) {
    val noticeOffset = LocalNoticeBottomOffset.current
    val chatsByList by chatRepository.chatsByList.collectAsStateWithLifecycle()
    val chats = chatsByList[ChatListKey.Main].orEmpty()
    val folders by chatRepository.folders.collectAsStateWithLifecycle()
    val mainPosition by chatRepository.mainChatListPosition.collectAsStateWithLifecycle()
    val archiveSummary by chatRepository.archiveSummary.collectAsStateWithLifecycle()
    val unreadCount by chatRepository.mainUnreadCount.collectAsStateWithLifecycle()
    val accountPhotoPath by chatRepository.accountPhotoPath.collectAsStateWithLifecycle()
    val themeMode by appSettings.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val leftSwipeAction by appSettings.leftSwipeAction.collectAsStateWithLifecycle(initialValue = SwipeAction.ARCHIVE)
    val rightSwipeAction by appSettings.rightSwipeAction.collectAsStateWithLifecycle(initialValue = SwipeAction.PIN)
    val listLoading by chatRepository.listLoading.collectAsStateWithLifecycle()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val archiveListState = rememberLazyListState()
    val colors = chatListColors()
    val selectedTab = rememberSaveable { mutableStateOf(0) }
    val selectedFolder = rememberSaveable { mutableStateOf<Int?>(null) }
    val destination = rememberSaveable(
        saver = Saver<MutableState<HomeDestination>, Boolean>(
            save = { it.value is HomeDestination.Archive },
            restore = { archive ->
                mutableStateOf(if (archive) HomeDestination.Archive else HomeDestination.Tabs)
            },
        ),
    ) { mutableStateOf<HomeDestination>(HomeDestination.Tabs) }
    val mainListState = rememberLazyListState()
    val folderListStates = rememberSaveable(
        saver = Saver<MutableMap<Int, LazyListState>, Map<String, String>>(
            save = { states ->
                states.entries.associate { (id, state) ->
                    id.toString() to "${state.firstVisibleItemIndex}:${state.firstVisibleItemScrollOffset}"
                }
            },
            restore = { positions ->
                mutableMapOf<Int, LazyListState>().apply {
                    positions.entries.forEach { (id, position) ->
                        val parts = position.split(':', limit = 2)
                        val index = parts.getOrNull(0)?.toIntOrNull() ?: 0
                        val offset = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        put(id.toIntOrNull() ?: 0, LazyListState(index, offset))
                    }
                }
            },
        ),
    ) { mutableMapOf() }
    val listState = selectedFolder.value?.let { id ->
        folderListStates.getOrPut(id) { LazyListState() }
    } ?: mainListState
    LaunchedEffect(folders) {
        if (selectedFolder.value != null && folders.none { it.id == selectedFolder.value }) {
            selectedFolder.value = null
        }
    }
    val hidden = remember { mutableStateOf(false) }
    val selectedChatIds = remember { mutableStateOf(setOf<Long>()) }
    val deleteDialogVisible = remember { mutableStateOf(false) }
    val revokeDelete = remember { mutableStateOf(false) }
    val errorLogVisible = remember { mutableStateOf(false) }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    val proxyScreen = rememberSaveable { mutableStateOf(false) }
    val searchMode = rememberSaveable { mutableStateOf(false) }
    val searchQuery = rememberSaveable { mutableStateOf("") }
    val searchFilter = remember { mutableStateOf(SearchFilter.Chats) }
    val recentResults = remember { mutableStateOf<List<ChatRepository.SearchChatResult>>(emptyList()) }
    val localResults = remember { mutableStateOf<List<ChatRepository.SearchChatResult>>(emptyList()) }
    val globalResults = remember { mutableStateOf<List<ChatRepository.SearchChatResult>>(emptyList()) }
    val messageResults = remember { mutableStateOf<List<ChatRepository.SearchMessageResult>>(emptyList()) }
    val messageOffset = remember { mutableStateOf("") }
    val searchLoading = remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    LaunchedEffect(searchMode.value) {
        if (searchMode.value) {
            delay(100)
            searchFocusRequester.requestFocus()
        }
    }
    val selectionMode = selectedChatIds.value.isNotEmpty()
    val inArchive = destination.value is HomeDestination.Archive
    val bottomPanelVisible = !inArchive && !searchMode.value && !hidden.value && !selectionMode
    LaunchedEffect(bottomPanelVisible) {
        noticeOffset.value = if (bottomPanelVisible) 20.dp + 52.dp + 8.dp else 0.dp
    }
    DisposableEffect(Unit) {
        onDispose { noticeOffset.value = 0.dp }
    }
    val hapticFeedback = LocalHapticFeedback.current
    val currentChats by rememberUpdatedState(chats)
    val currentChatsByList by rememberUpdatedState(chatsByList)
    val allVisibleChats by remember {
        derivedStateOf {
            (currentChats + currentChatsByList.values.flatten()).distinctBy { it.chatId }
        }
    }
    val selectedModels by remember {
        derivedStateOf {
            val ids = selectedChatIds.value
            if (ids.isEmpty()) emptyList() else allVisibleChats.filter { it.chatId in ids }
        }
    }
    val selectedData by remember(selectedModels) {
        derivedStateOf {
            if (selectedModels.isEmpty()) emptyList()
            else selectedModels.map { chat ->
                SelectedChat(
                    chatId = chat.chatId,
                    privateUserId = chat.privateUserId,
                    isMuted = chat.isMuted,
                    unreadCount = chat.unreadCount,
                    isMarkedUnread = chat.isMarkedUnread,
                    isPinned = chat.isPinned,
                )
            }
        }
    }
    val selectionActions by remember(selectedData, destination.value, chatRepository.currentUserId) {
        derivedStateOf {
            computeSelectionActions(
                selected = selectedData,
                inArchive = destination.value is HomeDestination.Archive,
                myUserId = chatRepository.currentUserId,
            )
        }
    }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val archivePull = remember {
        ArchivePullState(with(density) { 56.dp.toPx() }) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(selectedTab.value, selectedFolder.value) { archivePull.hide() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { archivePull.hide() }
    val tracker = remember {
        HideOnScrollTracker(
            hideDistancePx = with(density) { 16.dp.toPx() },
            showDistancePx = with(density) { 48.dp.toPx() },
        )
    }
    val activeListState = if (inArchive) archiveListState else listState
    val nestedScrollConnection = remember(activeListState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    tracker.onScrolled(
                        dy = -available.y,
                        atBottom = !activeListState.canScrollForward,
                    )?.let { hidden.value = it }
                }
                return Offset.Zero
            }
        }
    }
    val showSoon: () -> Unit = {
        notifications?.info(R.string.chat_action_soon)
    }
    fun runSelectionAction(
        where: String,
        onSuccess: (List<Long>) -> Unit = {},
        block: suspend (List<Long>) -> Outcome<Unit>,
    ) {
        val ids = selectedChatIds.value.toList()
        scope.launch {
            when (val result = block(ids)) {
                is Outcome.Failure -> notifications?.error(result.error, where)
                is Outcome.Success -> {
                    selectedChatIds.value = emptySet()
                    onSuccess(ids)
                }
            }
        }
    }
    fun runSwipeAction(chat: ChatRowModel, chatList: ChatListKey, action: SwipeAction) {
        scope.launch {
            val result = when (action) {
                SwipeAction.PIN -> chatRepository.toggleChatPinned(
                    listOf(chat.chatId),
                    chatList,
                    !chat.isPinned,
                )
                SwipeAction.READ -> chatRepository.setChatsUnread(
                    listOf(chat.chatId),
                    !chat.isMarkedUnread,
                )
                SwipeAction.ARCHIVE -> if (chatList == ChatListKey.Archive) {
                    chatRepository.unarchiveChat(chat.chatId)
                } else {
                    chatRepository.archiveChat(chat.chatId)
                }
                SwipeAction.MUTE -> chatRepository.setChatMuted(
                    listOf(chat.chatId),
                    !chat.isMuted,
                )
                SwipeAction.DELETE -> null
                SwipeAction.FOLDERS -> null
            }
            when (result) {
                is Outcome.Failure -> notifications?.error(result.error, "chats.swipe.action")
                is Outcome.Success -> if (action == SwipeAction.ARCHIVE && chatList != ChatListKey.Archive) {
                    notifications?.info(
                        R.string.chat_archived,
                        action = NoticeAction(
                            label = NoticeText.Res(R.string.action_cancel),
                            onClick = { scope.launch { chatRepository.unarchiveChat(chat.chatId) } },
                        ),
                    )
                }
                null -> notifications?.info(R.string.chat_action_soon)
            }
        }
    }
    fun clearSearchResults() {
        recentResults.value = emptyList()
        localResults.value = emptyList()
        globalResults.value = emptyList()
        messageResults.value = emptyList()
        messageOffset.value = ""
        searchLoading.value = false
    }

    LaunchedEffect(
        searchMode.value,
        searchQuery.value,
        searchFilter.value,
    ) {
        if (!searchMode.value) return@LaunchedEffect
        delay(300)
        searchLoading.value = true
        val query = searchQuery.value
        if (query.isBlank()) {
            when (val result = chatRepository.searchRecentChats()) {
                is Outcome.Success -> recentResults.value = result.value
                is Outcome.Failure -> {
                    recentResults.value = emptyList()
                    notifications?.error(result.error, "search.recent")
                }
            }
            localResults.value = emptyList()
            globalResults.value = emptyList()
            messageResults.value = emptyList()
            messageOffset.value = ""
        } else {
            if (searchFilter.value == SearchFilter.Chats) {
                when (val result = chatRepository.searchChats(query)) {
                    is Outcome.Success -> localResults.value = result.value
                    is Outcome.Failure -> {
                        localResults.value = emptyList()
                        notifications?.error(result.error, "search.local")
                    }
                }
                when (val result = chatRepository.searchPublicChats(query)) {
                    is Outcome.Success -> globalResults.value = result.value
                    is Outcome.Failure -> {
                        globalResults.value = emptyList()
                        notifications?.error(result.error, "search.global")
                    }
                }
            } else {
                localResults.value = emptyList()
                globalResults.value = emptyList()
            }
            val messageFilter = when (searchFilter.value) {
                SearchFilter.Chats -> ChatRepository.SearchMessageFilter.All
                SearchFilter.Media -> ChatRepository.SearchMessageFilter.Media
                SearchFilter.Links -> ChatRepository.SearchMessageFilter.Links
                SearchFilter.Files -> ChatRepository.SearchMessageFilter.Files
                SearchFilter.Voice -> ChatRepository.SearchMessageFilter.Voice
            }
            when (val result = chatRepository.searchMessages(query, filter = messageFilter)) {
                is Outcome.Success -> {
                    messageResults.value = result.value.first
                    messageOffset.value = result.value.second
                }
                is Outcome.Failure -> {
                    messageResults.value = emptyList()
                    messageOffset.value = ""
                    notifications?.error(result.error, "search.messages")
                }
            }
        }
        searchLoading.value = false
    }

    LaunchedEffect(listState, selectedFolder.value) {
        val key = selectedFolder.value?.let(ChatListKey::Folder) ?: ChatListKey.Main
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            if (last >= 0 && last >= info.totalItemsCount - 8) info.totalItemsCount else -1
        }.distinctUntilChanged().filter { it >= 0 }.collect { chatRepository.loadMore(key) }
    }
    LaunchedEffect(selectedFolder.value) {
        selectedFolder.value?.let { folderId ->
            chatRepository.loadMore(ChatListKey.Folder(folderId))
        }
    }

    LaunchedEffect(archiveListState, destination.value) {
        if (destination.value !is HomeDestination.Archive) return@LaunchedEffect
        snapshotFlow {
            val info = archiveListState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            if (last >= 0 && last >= info.totalItemsCount - 8) info.totalItemsCount else -1
        }.distinctUntilChanged().filter { it >= 0 }
            .collect { chatRepository.loadMore(ChatListKey.Archive) }
    }

    LaunchedEffect(chats, chatsByList) {
        if (selectedChatIds.value.isNotEmpty()) {
            val existingIds = (chats + chatsByList.values.flatten())
                .map { it.chatId }
                .toHashSet()
            val retained = selectedChatIds.value.filterTo(mutableSetOf()) {
                it in existingIds
            }
            if (retained != selectedChatIds.value) {
                selectedChatIds.value = retained
            }
        }
    }
    BackHandler(
        enabled = searchMode.value || selectionMode ||
            destination.value is HomeDestination.Archive ||
            selectedFolder.value != null || selectedTab.value != 0 || proxyScreen.value,
    ) {
        if (proxyScreen.value) {
            proxyScreen.value = false
        } else if (searchMode.value) {
            searchMode.value = false
            searchQuery.value = ""
            clearSearchResults()
        } else if (selectionMode) {
            selectedChatIds.value = emptySet()
        } else if (destination.value is HomeDestination.Archive) {
            destination.value = HomeDestination.Tabs
        } else if (selectedFolder.value != null) {
            selectedFolder.value = null
        } else {
            selectedTab.value = 0
        }
    }

    val mainTopBar: @Composable () -> Unit = {
        OcsiTopBar(
            connectionState = connectionState,
            isDark = isDark,
            onSavedMessages = { notifications?.info(R.string.saved_messages_need_chat) },
            onArchive = { destination.value = HomeDestination.Archive },
            themeMode = themeMode,
            onThemeSelect = { mode -> scope.launch { appSettings.setThemeMode(mode) } },
            onProxy = { proxyScreen.value = true },
            onErrorLog = { errorLogVisible.value = true },
            showArchiveItem = true,
            onLogOut = { confirmLogout = true },
            accountPhotoPath = accountPhotoPath,
        )
    }

    Scaffold(
        containerColor = if (isDark) Color.Transparent else MaterialTheme.colorScheme.surface,
        topBar = {
            if (!searchMode.value) {
                if (selectionMode) {
                    SelectionTopBar(
                        count = selectedChatIds.value.size,
                        actions = selectionActions,
                        onClose = { selectedChatIds.value = emptySet() },
                        onPin = {
                            val chatList = if (destination.value is HomeDestination.Archive) ChatListKey.Archive
                            else selectedFolder.value?.let(ChatListKey::Folder) ?: ChatListKey.Main
                            runSelectionAction("chats.pin") { ids ->
                                chatRepository.toggleChatPinned(
                                    ids,
                                    chatList,
                                    !selectionActions.pinIsUnpin,
                                )
                            }
                        },
                        onMute = {
                            runSelectionAction("chats.mute") { ids ->
                                chatRepository.setChatMuted(
                                    ids,
                                    !selectionActions.muteIsUnmute,
                                )
                            }
                        },
                        onRead = {
                            runSelectionAction("chats.read") { ids ->
                                chatRepository.setChatsUnread(
                                    ids,
                                    selectionActions.readIsMarkUnread,
                                )
                            }
                        },
                        onArchive = {
                            val unarchive = selectionActions.archiveIsUnarchive
                            val myId = chatRepository.currentUserId
                            runSelectionAction(
                                where = "chats.archive",
                                block = { ids ->
                                    val allowed = if (unarchive) ids else ids.filter {
                                        it != myId && it != 777000L
                                    }
                                    chatRepository.archiveChats(allowed, unarchive)
                                },
                                onSuccess = { ids ->
                                    if (!unarchive) {
                                        notifications?.info(
                                            R.string.chat_archived,
                                            action = NoticeAction(
                                                label = NoticeText.Res(R.string.action_cancel),
                                                onClick = {
                                                    scope.launch {
                                                        chatRepository.archiveChats(ids, unarchive = true)
                                                    }
                                                },
                                            ),
                                        )
                                    }
                                },
                            )
                        },
                        onDelete = {
                            revokeDelete.value = false
                            deleteDialogVisible.value = true
                        },
                    )
                }
            }
        },
        snackbarHost = {},
        contentWindowInsets = WindowInsets.navigationBars,
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .nestedScroll(nestedScrollConnection),
        ) {
            AnimatedVisibility(
                visible = proxyScreen.value,
                modifier = Modifier.fillMaxSize().zIndex(1f),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isDark) Color.Transparent
                            else MaterialTheme.colorScheme.surface,
                        )
                        .statusBarsPadding(),
                ) {
                    TopAppBar(
                        title = { Text(stringResource(R.string.chat_menu_proxy)) },
                        navigationIcon = {
                            IconButton(onClick = { proxyScreen.value = false }) {
                                Icon(Icons.Rounded.ArrowBack, contentDescription = null)
                            }
                        },
                    )
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.chat_action_soon),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = searchMode.value,
                modifier = Modifier.fillMaxSize().zIndex(1f),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isDark) Color.Transparent
                            else MaterialTheme.colorScheme.surface,
                        )
                        .statusBarsPadding(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = {
                            searchMode.value = false
                            searchQuery.value = ""
                            clearSearchResults()
                        }) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = null)
                        }
                        OutlinedTextField(
                            value = searchQuery.value,
                            onValueChange = { searchQuery.value = it },
                            modifier = Modifier.weight(1f).height(56.dp).focusRequester(searchFocusRequester),
                            shape = CircleShape,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            placeholder = { Text(stringResource(R.string.chat_search_hint)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                    alpha = if (isDark) 0.9f else 1f,
                                ),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                    alpha = if (isDark) 0.9f else 1f,
                                ),
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                            ),
                            trailingIcon = if (searchQuery.value.isNotEmpty()) {
                                {
                                    IconButton(onClick = { searchQuery.value = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = null)
                                    }
                                }
                            } else null,
                        )
                    }
                    StretchOrScrollRow(Modifier.padding(vertical = 8.dp)) {
                        listOf(
                            Triple(SearchFilter.Chats, R.string.chat_search_filter_chats, Icons.Rounded.Forum),
                            Triple(SearchFilter.Media, R.string.chat_search_filter_media, Icons.Rounded.Image),
                            Triple(SearchFilter.Links, R.string.chat_search_filter_links, Icons.Rounded.Link),
                            Triple(SearchFilter.Files, R.string.chat_search_filter_files, Icons.Rounded.Description),
                            Triple(SearchFilter.Voice, R.string.chat_search_filter_voice, Icons.Rounded.Mic),
                        ).forEachIndexed { index, (filter, label, icon) ->
                            val selected = searchFilter.value == filter
                            OcsiChip(
                                text = stringResource(label),
                                selected = selected,
                                icon = if (selected) Icons.Rounded.Done else icon,
                                onClick = { searchFilter.value = filter },
                                isFirst = index == 0,
                                isLast = index == SearchFilter.entries.lastIndex,
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        if (searchLoading.value) {
                            item(key = "loading") {
                                Text(
                                    text = stringResource(R.string.chat_search_loading),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        run {
                            if (searchQuery.value.isBlank() && recentResults.value.isNotEmpty()) {
                                item(key = "recent_title") {
                                    Text(
                                        text = stringResource(R.string.chat_search_recent),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                items(recentResults.value, key = { it.chatId }) { result ->
                                    SearchChatResultRow(result.title) {
                                        notifications?.info(R.string.chat_search_open_next)
                                    }
                                }
                            }
                            if (searchQuery.value.isNotBlank() && searchFilter.value == SearchFilter.Chats &&
                                localResults.value.isNotEmpty()
                            ) {
                                item(key = "local_title") {
                                    Text(
                                        text = stringResource(R.string.chat_search_local),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                items(localResults.value, key = { "local:${it.chatId}" }) { result ->
                                    SearchChatResultRow(result.title) {
                                        notifications?.info(R.string.chat_search_open_next)
                                    }
                                }
                            }
                            if (searchQuery.value.isNotBlank() && searchFilter.value == SearchFilter.Chats &&
                                globalResults.value.isNotEmpty()
                            ) {
                                item(key = "global_title") {
                                    Text(
                                        text = stringResource(R.string.chat_search_global),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                items(globalResults.value, key = { "global:${it.chatId}" }) { result ->
                                    SearchChatResultRow(result.title) {
                                        notifications?.info(R.string.chat_search_open_next)
                                    }
                                }
                            }
                            if (searchQuery.value.isNotBlank() && messageResults.value.isNotEmpty()) {
                                item(key = "messages_title") {
                                    Text(
                                        text = stringResource(R.string.chat_search_messages),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                items(messageResults.value, key = { "${it.chatId}:${it.messageId}" }) { result ->
                                    SearchMessageResultRow(result.title, result.text, result.dateText) {
                                        notifications?.info(R.string.chat_search_open_next)
                                    }
                                }
                            }
                            if (
                                searchQuery.value.isNotBlank() &&
                                !searchLoading.value &&
                                localResults.value.isEmpty() &&
                                globalResults.value.isEmpty() &&
                                messageResults.value.isEmpty()
                            ) {
                                item(key = "empty") {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Icon(
                                            Icons.Rounded.Search,
                                            contentDescription = stringResource(R.string.chat_search_hint),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(R.string.chat_search_empty),
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            if (messageOffset.value.isNotEmpty()) {
                                item(key = "message_more") {
                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                val requestedQuery = searchQuery.value
                                                val requestedFilter = searchFilter.value
                                                val filter = when (searchFilter.value) {
                                                    SearchFilter.Chats ->
                                                        ChatRepository.SearchMessageFilter.All
                                                    SearchFilter.Media ->
                                                        ChatRepository.SearchMessageFilter.Media
                                                    SearchFilter.Links ->
                                                        ChatRepository.SearchMessageFilter.Links
                                                    SearchFilter.Files ->
                                                        ChatRepository.SearchMessageFilter.Files
                                                    SearchFilter.Voice ->
                                                        ChatRepository.SearchMessageFilter.Voice
                                                }
                                                when (
                                                    val result = chatRepository.searchMessages(
                                                        searchQuery.value,
                                                        messageOffset.value,
                                                        filter,
                                                    )
                                                ) {
                                                    is Outcome.Success -> {
                                                        if (
                                                            searchQuery.value != requestedQuery ||
                                                            searchFilter.value != requestedFilter
                                                        ) return@launch
                                                        messageResults.value =
                                                            messageResults.value + result.value.first
                                                        messageOffset.value = result.value.second
                                                    }
                                                    is Outcome.Failure -> {
                                                        notifications?.error(
                                                            result.error,
                                                            "search.messages.more",
                                                        )
                                                        messageOffset.value = ""
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(stringResource(R.string.chat_search_more))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!searchMode.value) {
                val page = when {
                    destination.value is HomeDestination.Archive -> HomePage.Archive
                    selectedTab.value == 1 -> HomePage.Settings
                    selectedTab.value == 2 -> HomePage.Profile
                    else -> HomePage.Chats
                }
                AnimatedContent(
                    targetState = page,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        val side = if (targetState.ordinal > initialState.ordinal) 1 else -1
                        (slideInHorizontally(tween(240)) { side * it / 8 } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(240)) { -side * it / 8 } + fadeOut(tween(120)))
                    },
                    label = "homePage",
                ) { target ->
                    when (target) {
                        HomePage.Archive -> Column(Modifier.fillMaxSize()) {
                if (!selectionMode) {
                    ArchiveTopBar(onBack = { destination.value = HomeDestination.Tabs })
                }
                val archiveChats = chatsByList[ChatListKey.Archive].orEmpty()
                LazyColumn(
                    state = archiveListState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 104.dp),
                ) {
                    itemsIndexed(
                        archiveChats,
                        key = { _, chat -> chat.chatId },
                        contentType = { _, _ -> "chat" },
                    ) { index, chat ->
                        val pinned = pinnedPosition({ archiveChats[it].isPinned }, index, archiveChats.size)
                        SwipeableChatRow(
                            isPinned = chat.isPinned,
                            isInArchive = true,
                            enabled = !selectionMode,
                            pinned = pinned,
                            leftSwipeAction = leftSwipeAction,
                            rightSwipeAction = rightSwipeAction,
                            onLeftSwipe = { action ->
                                runSwipeAction(chat, ChatListKey.Archive, action)
                            },
                            onRightSwipe = { action ->
                                runSwipeAction(chat, ChatListKey.Archive, action)
                            },
                            colors = colors,
                            onArchive = {
                                scope.launch {
                                    when (val result = chatRepository.unarchiveChat(chat.chatId)) {
                                        is Outcome.Failure -> notifications?.error(result.error, "chats.swipe.unarchive")
                                        is Outcome.Success -> Unit
                                    }
                                }
                            },
                            onPin = {
                                scope.launch {
                                    when (
                                        val result = chatRepository.toggleChatPinned(
                                            listOf(chat.chatId),
                                            ChatListKey.Archive,
                                            !chat.isPinned,
                                        )
                                    ) {
                                        is Outcome.Failure -> notifications?.error(result.error, "chats.swipe.pin")
                                        is Outcome.Success -> Unit
                                    }
                                }
                            },
                        ) {
                            ChatRow(
                                model = chat,
                                colors = colors,
                                pinned = pinned,
                                onClick = {
                                    if (selectionMode) {
                                        selectedChatIds.value = selectedChatIds.value.toMutableSet().apply {
                                            if (chat.chatId in this) remove(chat.chatId) else add(chat.chatId)
                                        }
                                    } else onChatClick(chat.chatId)
                                },
                                onLongClick = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedChatIds.value = setOf(chat.chatId)
                                },
                                selected = chat.chatId in selectedChatIds.value,
                                repository = chatRepository,
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                    if (ChatListKey.Archive in listLoading) {
                        item(key = "loading") {
                            Text(
                                text = stringResource(R.string.chat_list_loading),
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else if (archiveChats.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = stringResource(R.string.chat_list_empty),
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                        }
                        HomePage.Chats -> Column(Modifier.fillMaxSize()) {
                if (!selectionMode) mainTopBar()
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().archivePull(archivePull, listState),
                    contentPadding = PaddingValues(bottom = 104.dp),
                ) {
                    item(key = "search") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = { searchMode.value = true }),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    style = MaterialTheme.typography.bodyLarge,
                                    text = stringResource(R.string.chat_search_hint),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    if (folders.isNotEmpty()) {
                        item(key = "folders") {
                            FolderTabs(
                                folders = folders,
                                mainPosition = mainPosition,
                                selectedFolderId = selectedFolder.value,
                                onSelect = {
                                    selectedChatIds.value = emptySet()
                                    selectedFolder.value = it
                                },
                                onSelectedClick = showSoon,
                            )
                        }
                    }
                    if (archivePull.revealed && selectedFolder.value == null && archiveSummary.totalCount > 0) {
                        item(key = "archive") {
                            Box(Modifier.animateItem()) {
                                ArchiveRow(
                                    summary = archiveSummary,
                                    archiveChats = chatsByList[ChatListKey.Archive].orEmpty(),
                                    colors = colors,
                                    onClick = { destination.value = HomeDestination.Archive },
                                )
                            }
                        }
                    }
                    val selectedChats = if (folders.isEmpty() || selectedFolder.value == null) {
                        chats
                    } else {
                        chatsByList[ChatListKey.Folder(selectedFolder.value!!)].orEmpty()
                    }
                    val currentChatList = selectedFolder.value?.let(ChatListKey::Folder)
                        ?: ChatListKey.Main
                    if (currentChatList in listLoading) {
                        item(key = "loading") {
                            Text(
                                text = stringResource(R.string.chat_list_loading),
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else if (selectedChats.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = stringResource(R.string.chat_list_empty),
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    itemsIndexed(selectedChats, key = { _, c -> c.chatId }, contentType = { _, _ -> "chat" }) { index, chat ->
                        val pinned = pinnedPosition({ selectedChats[it].isPinned }, index, selectedChats.size)
                        val currentList = selectedFolder.value?.let(ChatListKey::Folder) ?: ChatListKey.Main
                        SwipeableChatRow(
                            isPinned = chat.isPinned,
                            isInArchive = false,
                            enabled = !selectionMode,
                            pinned = pinned,
                            leftSwipeAction = leftSwipeAction,
                            rightSwipeAction = rightSwipeAction,
                            onLeftSwipe = { action ->
                                runSwipeAction(chat, currentList, action)
                            },
                            onRightSwipe = { action ->
                                runSwipeAction(chat, currentList, action)
                            },
                            colors = colors,
                            onArchive = {
                                scope.launch {
                                    when (val result = chatRepository.archiveChat(chat.chatId)) {
                                        is Outcome.Failure -> notifications?.error(result.error, "chats.swipe.archive")
                                        is Outcome.Success -> notifications?.info(
                                            R.string.chat_archived,
                                            action = NoticeAction(
                                                label = NoticeText.Res(R.string.action_cancel),
                                                onClick = {
                                                    scope.launch {
                                                        when (
                                                            val undoResult = chatRepository.unarchiveChat(chat.chatId)
                                                        ) {
                                                            is Outcome.Failure -> notifications?.error(
                                                                undoResult.error,
                                                                "chats.swipe.undo_archive",
                                                            )
                                                            is Outcome.Success -> Unit
                                                        }
                                                    }
                                                },
                                            ),
                                        )
                                    }
                                }
                            },
                            onPin = {
                                scope.launch {
                                    when (
                                        val result = chatRepository.toggleChatPinned(
                                            listOf(chat.chatId),
                                            currentList,
                                            !chat.isPinned,
                                        )
                                    ) {
                                        is Outcome.Failure -> notifications?.error(result.error, "chats.swipe.pin")
                                        is Outcome.Success -> Unit
                                    }
                                }
                            },
                        ) {
                            ChatRow(
                                model = chat,
                                colors = colors,
                                pinned = pinned,
                                onClick = {
                                    if (selectionMode) {
                                        selectedChatIds.value = selectedChatIds.value.toMutableSet().apply {
                                            if (chat.chatId in this) remove(chat.chatId) else add(chat.chatId)
                                        }
                                    } else onChatClick(chat.chatId)
                                },
                                onLongClick = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedChatIds.value = setOf(chat.chatId)
                                },
                                selected = chat.chatId in selectedChatIds.value,
                                repository = chatRepository,
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
                        }
                        HomePage.Settings -> PlaceholderTab(1)
                        HomePage.Profile -> PlaceholderTab(2)
                    }
                }
            }

            if (deleteDialogVisible.value) {
                val deletePrivate = selectedModels.all { it.privateUserId != null }
                val deleteChannel = selectedModels.isNotEmpty() && selectedModels.all { it.isChannel }
                AlertDialog(
                    onDismissRequest = {
                        revokeDelete.value = false
                        deleteDialogVisible.value = false
                    },
                    title = {
                        Text(stringResource(
                            if (deletePrivate) R.string.chat_action_delete_title
                            else if (deleteChannel) R.string.chat_action_leave_channel
                            else R.string.chat_action_leave_group,
                        ))
                    },
                    text = {
                        if (deletePrivate) {
                            Column {
                                Text(
                                    stringResource(
                                        R.string.chat_delete_selected_count,
                                        selectedChatIds.value.size,
                                    ),
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = revokeDelete.value,
                                        onCheckedChange = { revokeDelete.value = it },
                                    )
                                    Text(stringResource(R.string.chat_action_revoke))
                                }
                            }
                        } else {
                            Column {
                                Text(
                                    stringResource(
                                        R.string.chat_delete_selected_count,
                                        selectedChatIds.value.size,
                                    ),
                                )
                                Text(
                                    stringResource(
                                        if (deleteChannel) R.string.chat_action_leave_channel
                                        else R.string.chat_action_leave_group,
                                    ),
                                )
                            }
                        }
                    },
                    confirmButton = {
                        androidx.compose.material3.TextButton(onClick = {
                            deleteDialogVisible.value = false
                            scope.launch {
                                var deleted = true
                                for (chatId in selectedChatIds.value) {
                                    val result = chatRepository.deleteChat(chatId, revokeDelete.value)
                                    if (result is org.ocsigram.lite.common.Outcome.Failure) {
                                        notifications?.error(result.error, "chats.delete")
                                        deleted = false
                                        break
                                    }
                                }
                                if (deleted) {
                                    revokeDelete.value = false
                                    selectedChatIds.value = emptySet()
                                }
                            }
                        }) { Text(stringResource(R.string.chat_action_delete)) }
                    },
                    dismissButton = {
                        androidx.compose.material3.TextButton(onClick = {
                            revokeDelete.value = false
                            deleteDialogVisible.value = false
                        }) {
                            Text(stringResource(R.string.chat_action_cancel))
                        }
                    },
                )
            }
            if (confirmLogout) {
                AlertDialog(
                    onDismissRequest = { confirmLogout = false },
                    title = { Text(stringResource(R.string.logout_title)) },
                    text = { Text(stringResource(R.string.logout_text)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                confirmLogout = false
                                onLogOut()
                            },
                        ) {
                            Text(stringResource(R.string.logout_confirm))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmLogout = false }) {
                            Text(stringResource(R.string.logout_cancel))
                        }
                    },
                )
            }
            if (errorLogVisible.value) {
                val reports =
                    notifications?.reports?.reports?.collectAsStateWithLifecycle()?.value.orEmpty()
                ModalBottomSheet(onDismissRequest = { errorLogVisible.value = false }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.error_log_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        if (reports.isEmpty()) {
                            Text(
                                text = stringResource(R.string.error_log_empty),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                textAlign = TextAlign.Center,
                            )
                        } else {
                            LazyColumn {
                                items(reports.size) { index ->
                                    val report = reports[index]
                                    val reportTime = reportListTimeFormatter.format(report.time)
                                    androidx.compose.material3.TextButton(onClick = {
                                        notifications?.showReport(report)
                                        errorLogVisible.value = false
                                    }) {
                                        Text("$reportTime  ${report.where}  ${report.errorType}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = bottomPanelVisible,
                modifier = Modifier.align(Alignment.BottomCenter).zIndex(1f),
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OcsiBottomRow(
                        items = listOf(
                            FloatingTabItem(stringResource(R.string.chat_tab_chats), OcsiIcons.ChatsTab, unreadCount),
                            FloatingTabItem(stringResource(R.string.chat_tab_settings), OcsiIcons.SettingsTab),
                            FloatingTabItem(stringResource(R.string.chat_tab_profile), OcsiIcons.ProfileTab),
                        ),
                        selectedIndex = selectedTab.value,
                        onSelect = {
                            selectedTab.value = it
                            hidden.value = false
                        },
                        showEdit = selectedTab.value == 0,
                        onEdit = showSoon,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
