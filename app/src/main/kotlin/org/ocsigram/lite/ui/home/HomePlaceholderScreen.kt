@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package org.ocsigram.lite.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import org.ocsigram.lite.ui.design.ChatListColors
import org.ocsigram.lite.ui.design.chatListColors
import org.ocsigram.lite.ui.design.FloatingTabItem
import org.ocsigram.lite.ui.design.OcsiBottomRow
import org.ocsigram.lite.ui.design.OcsiTopBar
import org.ocsigram.lite.ui.design.OcsiIcons
import org.ocsigram.lite.settings.AppSettings
import org.ocsigram.lite.settings.ThemeMode
import org.ocsigram.lite.tdlib.ConnectionState
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material.icons.rounded.ArrowBack
import org.ocsigram.lite.ui.design.LocalNoticeBottomOffset
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.ocsigram.lite.common.Outcome
import org.ocsigram.lite.ui.design.SwipeableChatRow
import org.ocsigram.lite.ui.design.foundation.LocalOcsiDarkTheme

private sealed interface HomeDestination {
    data object Tabs : HomeDestination
    data object Archive : HomeDestination
}

private enum class SearchFilter { Chats, Media, Links, Files, Voice }

@Composable
fun HomeScreen(
    chatRepository: ChatRepository,
    connectionState: ConnectionState,
    appSettings: AppSettings,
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
    val themeMode by appSettings.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val listState = rememberLazyListState()
    val archiveListState = rememberLazyListState()
    val colors = chatListColors()
    val selectedTab = rememberSaveable { mutableStateOf(0) }
    val selectedFolder = rememberSaveable { mutableStateOf<Int?>(null) }
    val destination = remember { mutableStateOf<HomeDestination>(HomeDestination.Tabs) }
    val hidden = remember { mutableStateOf(false) }
    val selectedChatIds = remember { mutableStateOf(setOf<Long>()) }
    val deleteDialogVisible = remember { mutableStateOf(false) }
    val revokeDelete = remember { mutableStateOf(false) }
    val errorLogVisible = remember { mutableStateOf(false) }
    val searchMode = remember { mutableStateOf(false) }
    val searchQuery = remember { mutableStateOf("") }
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
    val bottomPanelVisible = !searchMode.value && !hidden.value && !selectionMode
    LaunchedEffect(bottomPanelVisible) {
        noticeOffset.value = if (bottomPanelVisible) 8.dp + 64.dp + 16.dp else 0.dp
    }
    DisposableEffect(Unit) {
        onDispose { noticeOffset.value = 0.dp }
    }
    val hapticFeedback = LocalHapticFeedback.current
    val allVisibleChats by remember(chats, chatsByList) {
        derivedStateOf {
            (chats + chatsByList.values.flatten()).distinctBy { it.chatId }
        }
    }
    val selectedModels by remember(allVisibleChats, selectedChatIds.value) {
        derivedStateOf {
            if (selectedChatIds.value.isEmpty()) emptyList()
            else allVisibleChats.filter { it.chatId in selectedChatIds.value }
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
    val tracker = remember {
        HideOnScrollTracker(
            hideDistancePx = with(density) { 16.dp.toPx() },
            showDistancePx = with(density) { 48.dp.toPx() },
        )
    }
    val nestedScrollConnection = remember(listState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    tracker.onScrolled(
                        dy = -available.y,
                        atBottom = !listState.canScrollForward,
                    )?.let { hidden.value = it }
                }
                return Offset.Zero
            }
        }
    }
    val showSoon: () -> Unit = {
        notifications?.info(R.string.chat_action_soon)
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
                is Outcome.Failure -> recentResults.value = emptyList()
            }
            localResults.value = emptyList()
            globalResults.value = emptyList()
            messageResults.value = emptyList()
            messageOffset.value = ""
        } else {
            if (searchFilter.value == SearchFilter.Chats) {
                when (val result = chatRepository.searchChats(query)) {
                    is Outcome.Success -> localResults.value = result.value
                    is Outcome.Failure -> localResults.value = emptyList()
                }
                when (val result = chatRepository.searchPublicChats(query)) {
                    is Outcome.Success -> globalResults.value = result.value
                    is Outcome.Failure -> globalResults.value = emptyList()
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
                }
            }
        }
        searchLoading.value = false
    }

    LaunchedEffect(
        listState.canScrollForward,
        chats.size,
        selectedFolder.value,
        destination.value,
    ) {
        if (destination.value is HomeDestination.Archive) return@LaunchedEffect
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        val key = selectedFolder.value?.let(ChatListKey::Folder) ?: ChatListKey.Main
        val selectedChats = if (key is ChatListKey.Folder) {
            chatsByList[key].orEmpty()
        } else {
            chats
        }
        if (selectedChats.isNotEmpty() && lastVisible >= selectedChats.lastIndex - 3) {
            chatRepository.loadMore(key)
        }
    }
    LaunchedEffect(selectedFolder.value) {
        selectedFolder.value?.let { folderId ->
            chatRepository.loadMore(ChatListKey.Folder(folderId))
        }
    }

    LaunchedEffect(
        archiveListState.canScrollForward,
        chatsByList[ChatListKey.Archive].orEmpty().size,
    ) {
        val lastVisible =
            archiveListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        val archiveChats = chatsByList[ChatListKey.Archive].orEmpty()
        if (
            destination.value is HomeDestination.Archive &&
            archiveChats.isNotEmpty() &&
            lastVisible >= archiveChats.lastIndex - 3
        ) {
            chatRepository.loadMore(ChatListKey.Archive)
        }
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
        enabled = searchMode.value || selectionMode || destination.value is HomeDestination.Archive,
    ) {
        if (searchMode.value) {
            searchMode.value = false
            searchQuery.value = ""
        } else if (selectionMode) {
            selectedChatIds.value = emptySet()
        } else {
            destination.value = HomeDestination.Tabs
        }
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
                            scope.launch {
                                val chatList = if (destination.value is HomeDestination.Archive) ChatListKey.Archive
                                else selectedFolder.value?.let(ChatListKey::Folder) ?: ChatListKey.Main
                                chatRepository.toggleChatPinned(
                                    selectedChatIds.value.toList(),
                                    chatList,
                                    !selectionActions.pinIsUnpin,
                                )
                                selectedChatIds.value = emptySet()
                            }
                        },
                        onMute = {
                            scope.launch {
                                chatRepository.setChatMuted(
                                    selectedChatIds.value.toList(),
                                    !selectionActions.muteIsUnmute,
                                )
                                selectedChatIds.value = emptySet()
                            }
                        },
                        onRead = {
                            scope.launch {
                                chatRepository.setChatsUnread(
                                    selectedChatIds.value.toList(),
                                    selectionActions.readIsMarkUnread,
                                )
                                selectedChatIds.value = emptySet()
                            }
                        },
                        onArchive = {
                            scope.launch {
                                val chatIds = selectedChatIds.value.toList()
                                chatRepository.archiveChats(chatIds, selectionActions.archiveIsUnarchive)
                                selectedChatIds.value = emptySet()
                            }
                        },
                        onDelete = { deleteDialogVisible.value = true },
                    )
                } else {
                    OcsiTopBar(
                        connectionState = connectionState,
                        isDark = isDark,
                        titleOverride = if (destination.value is HomeDestination.Archive) stringResource(R.string.chat_menu_archive) else null,
                        onBack = if (destination.value is HomeDestination.Archive) { { destination.value = HomeDestination.Tabs } } else null,
                        onSavedMessages = showSoon,
                        onArchive = { destination.value = HomeDestination.Archive },
                        onThemeToggle = {
                            scope.launch {
                                appSettings.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                            }
                        },
                        onProxy = showSoon,
                        onErrorLog = { errorLogVisible.value = true },
                    )
                }
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !searchMode.value && !hidden.value && !selectionMode,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 8.dp),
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
                        onSelect = { selectedTab.value = it },
                        showEdit = selectedTab.value == 0,
                        onEdit = showSoon,
                    )
                }
            }
        },
        snackbarHost = {},
    ) { innerPadding ->
    Box(
        Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .nestedScroll(nestedScrollConnection),
    ) {
        AnimatedVisibility(
            visible = false,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            OcsiTopBar(
                connectionState = connectionState,
                isDark = isDark,
                titleOverride = if (destination.value is HomeDestination.Archive) {
                    stringResource(R.string.chat_menu_archive)
                } else null,
                onBack = if (destination.value is HomeDestination.Archive) {
                    { destination.value = HomeDestination.Tabs }
                } else null,
                onSavedMessages = showSoon,
                onArchive = { destination.value = HomeDestination.Archive },
                onThemeToggle = {
                    scope.launch {
                        appSettings.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                    }
                },
                onProxy = showSoon,
                onErrorLog = { errorLogVisible.value = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        AnimatedVisibility(
            visible = false,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            SelectionTopBar(
                count = selectedChatIds.value.size,
                actions = selectionActions,
                onClose = { selectedChatIds.value = emptySet() },
                onPin = {
                    val chatIds = selectedChatIds.value.toList()
                    val chatList = if (destination.value is HomeDestination.Archive) {
                        ChatListKey.Archive
                    } else {
                        selectedFolder.value?.let(ChatListKey::Folder) ?: ChatListKey.Main
                    }
                    scope.launch {
                        val result = chatRepository.toggleChatPinned(
                            chatIds = chatIds,
                            chatList = chatList,
                            pin = !selectionActions.pinIsUnpin,
                        )
                        if (result is org.ocsigram.lite.common.Outcome.Failure) {
                            notifications?.error(result.error, "chats.pin")
                        } else {
                            selectedChatIds.value = emptySet()
                        }
                    }
                },
                onMute = {
                    scope.launch {
                        val result = chatRepository.setChatMuted(
                            selectedChatIds.value.toList(),
                            muted = !selectionActions.muteIsUnmute,
                        )
                        if (result is org.ocsigram.lite.common.Outcome.Failure) {
                            notifications?.error(result.error, "chats.mute")
                        } else {
                            selectedChatIds.value = emptySet()
                        }
                    }
                },
                onRead = {
                    scope.launch {
                        val result = chatRepository.setChatsUnread(
                            selectedChatIds.value.toList(),
                            unread = selectionActions.readIsMarkUnread,
                        )
                        if (result is org.ocsigram.lite.common.Outcome.Failure) {
                            notifications?.error(result.error, "chats.read")
                        } else {
                            selectedChatIds.value = emptySet()
                        }
                    }
                },
                onArchive = {
                    scope.launch {
                        val chatIds = selectedChatIds.value.toList()
                        val result = chatRepository.archiveChats(
                            chatIds,
                            unarchive = selectionActions.archiveIsUnarchive,
                        )
                        if (result is org.ocsigram.lite.common.Outcome.Failure) {
                            notifications?.error(result.error, "chats.archive")
                        } else {
                            selectedChatIds.value = emptySet()
                            if (!selectionActions.archiveIsUnarchive) {
                                notifications?.info(
                                    R.string.chat_archived,
                                    action = NoticeAction(
                                        label = NoticeText.Res(R.string.action_cancel),
                                        onClick = {
                                            scope.launch {
                                                chatRepository.archiveChats(chatIds, unarchive = true)
                                            }
                                        },
                                    ),
                                )
                            }
                        }
                    }
                },
                onDelete = { deleteDialogVisible.value = true },
            )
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
                    ),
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
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    items(listOf(
                        SearchFilter.Chats to R.string.chat_search_filter_chats,
                        SearchFilter.Media to R.string.chat_search_filter_media,
                        SearchFilter.Links to R.string.chat_search_filter_links,
                        SearchFilter.Files to R.string.chat_search_filter_files,
                        SearchFilter.Voice to R.string.chat_search_filter_voice,
                    ).withIndex().toList()) { indexed ->
                        val (filter, label) = indexed.value
                        val index = indexed.index
                        val shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            4 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        }
                        ToggleButton(
                            checked = searchFilter.value == filter,
                            onCheckedChange = { searchFilter.value = filter },
                            modifier = Modifier.height(40.dp),
                            shapes = shapes,
                            colors = ToggleButtonDefaults.toggleButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                checkedContainerColor = MaterialTheme.colorScheme.primary,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            if (searchFilter.value == filter) {
                                Icon(Icons.Rounded.Done, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(stringResource(label), maxLines = 1, softWrap = false)
                        }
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
                    } else {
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
                            items(localResults.value, key = { it.chatId }) { result ->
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
                            items(globalResults.value, key = { it.chatId }) { result ->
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
                                        contentDescription = null,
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
                                                    messageResults.value =
                                                        messageResults.value + result.value.first
                                                    messageOffset.value = result.value.second
                                                }
                                                is Outcome.Failure -> messageOffset.value = ""
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(R.string.chat_search_messages))
                                }
                            }
                        }
                        }
                    }
                }
            }

        if (destination.value is HomeDestination.Archive) {
            val archiveChats = chatsByList[ChatListKey.Archive].orEmpty()
            LazyColumn(
                state = archiveListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(
                    archiveChats,
                    key = { it.chatId },
                    contentType = { "chat" },
                ) { chat ->
                    SwipeableChatRow(
                        isPinned = chat.isPinned,
                        isInArchive = true,
                        enabled = !selectionMode,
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
        } else if (selectedTab.value == 0) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                item(key = "search") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .height(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = { searchMode.value = true }),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.chat_search_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (folders.size > 1) {
                    item(key = "folders") {
                        FolderTabs(
                            folders = folders,
                            mainPosition = mainPosition,
                            selectedFolderId = selectedFolder.value,
                            onSelect = { selectedFolder.value = it },
                        )
                    }
                }
                if (archiveSummary.totalCount > 0) {
                    item(key = "archive") {
                        ArchiveRow(
                            summary = archiveSummary,
                            archiveChats = chatsByList[ChatListKey.Archive].orEmpty(),
                            colors = colors,
                            onClick = { destination.value = HomeDestination.Archive },
                        )
                    }
                }
                val selectedChats = if (folders.isEmpty() || selectedFolder.value == null) {
                    chats
                } else {
                    chatsByList[ChatListKey.Folder(selectedFolder.value!!)].orEmpty()
                }
                items(selectedChats, key = { it.chatId }, contentType = { "chat" }) { chat ->
                    val currentList = selectedFolder.value?.let(ChatListKey::Folder) ?: ChatListKey.Main
                    SwipeableChatRow(
                        isPinned = chat.isPinned,
                        isInArchive = false,
                        enabled = !selectionMode,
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
        } else {
            PlaceholderTab(selectedTab.value)
        }

        if (deleteDialogVisible.value) {
            val deletePrivate = selectedModels.all { it.privateUserId != null }
            AlertDialog(
                onDismissRequest = { deleteDialogVisible.value = false },
                title = {
                    Text(stringResource(
                        if (deletePrivate) R.string.chat_action_delete_title
                        else R.string.chat_action_leave_group,
                    ))
                },
                text = {
                    if (deletePrivate) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = revokeDelete.value,
                                onCheckedChange = { revokeDelete.value = it },
                            )
                            Text(stringResource(R.string.chat_action_revoke))
                        }
                    } else {
                        Text(stringResource(R.string.chat_action_leave_group))
                    }
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        deleteDialogVisible.value = false
                        scope.launch {
                            selectedChatIds.value.forEach { chatId ->
                                val result = chatRepository.deleteChat(chatId, revokeDelete.value)
                                if (result is org.ocsigram.lite.common.Outcome.Failure) {
                                    notifications?.error(result.error, "chats.delete")
                                    return@forEach
                                }
                            }
                            revokeDelete.value = false
                            selectedChatIds.value = emptySet()
                        }
                    }) { Text(stringResource(R.string.chat_action_delete)) }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { deleteDialogVisible.value = false }) {
                        Text(stringResource(R.string.chat_action_cancel))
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
                                val reportTime = DateTimeFormatter
                                    .ofPattern("dd.MM HH:mm")
                                    .withZone(ZoneId.systemDefault())
                                    .format(report.time)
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
    }
    }
}

@Composable
private fun SelectionTopBar(
    count: Int,
    actions: SelectionActions,
    onClose: () -> Unit,
    onPin: () -> Unit,
    onMute: () -> Unit,
    onRead: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(56.dp),
        color = if (LocalOcsiDarkTheme.current) Color.Transparent
            else MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.chat_action_cancel))
            }
            Text(
                text = count.toString(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
            )
            if (actions.showPin) {
                IconButton(onClick = onPin) {
                    Icon(
                        Icons.Rounded.PushPin,
                        contentDescription = stringResource(if (actions.pinIsUnpin) R.string.chat_action_unpin else R.string.chat_action_pin),
                    )
                }
            }
            if (actions.showMute) {
                IconButton(onClick = onMute) {
                    Icon(
                        if (actions.muteIsUnmute) Icons.Rounded.Notifications else Icons.Rounded.NotificationsOff,
                        contentDescription = stringResource(if (actions.muteIsUnmute) R.string.chat_action_unmute else R.string.chat_action_mute),
                    )
                }
            }
            if (actions.showRead) {
                IconButton(onClick = onRead) {
                    Icon(
                        Icons.Rounded.DoneAll,
                        contentDescription = stringResource(if (actions.readIsMarkUnread) R.string.chat_action_unread else R.string.chat_action_read),
                    )
                }
            }
            if (actions.showArchive) {
                IconButton(onClick = onArchive) {
                    Icon(
                        Icons.Rounded.Archive,
                        contentDescription = stringResource(if (actions.archiveIsUnarchive) R.string.chat_action_unarchive else R.string.chat_menu_archive),
                    )
                }
            }
            if (actions.showDelete) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.chat_action_delete))
                }
            }
        }
    }
}

@Composable
private fun FolderTabs(
    folders: List<ChatFolderModel>,
    mainPosition: Int,
    selectedFolderId: Int?,
    onSelect: (Int?) -> Unit,
) {
    val allIndex = mainPosition.coerceIn(0, folders.size)
    val orderedFolders = buildList {
        repeat(folders.size + 1) { index ->
            add(
                if (index > allIndex) folders[index - allIndex - 1]
                else if (index < allIndex) folders[index]
                else null,
            )
        }
    }
    val selectedIndex = orderedFolders.indexOfFirst { folder ->
        if (folder == null) selectedFolderId == null else selectedFolderId == folder.id
    }.coerceAtLeast(0)
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        content = {
            val maxCount = 5
            val scrollable = orderedFolders.size > maxCount
            val row: @Composable (Modifier) -> Unit = { rowModifier ->
                Row(
                    modifier = rowModifier,
                    horizontalArrangement = if (scrollable)
                        androidx.compose.foundation.layout.Arrangement.spacedBy(
                            ButtonGroupDefaults.ConnectedSpaceBetween,
                        )
                    else androidx.compose.foundation.layout.Arrangement.spacedBy(
                        ButtonGroupDefaults.ConnectedSpaceBetween,
                    ),
                ) {
                    orderedFolders.forEachIndexed { index, folder ->
                        val unread = folder?.unreadCount ?: 0
                        val shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            orderedFolders.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        }
                        ToggleButton(
                            checked = index == selectedIndex,
                            onCheckedChange = { onSelect(folder?.id) },
                            modifier = Modifier.height(40.dp).weight(1f),
                            shapes = shapes,
                            colors = ToggleButtonDefaults.toggleButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                checkedContainerColor = MaterialTheme.colorScheme.primary,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (index == selectedIndex) {
                                    Icon(Icons.Rounded.Done, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    folder?.title ?: stringResource(R.string.chat_folder_all),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                if (unread > 0) {
                                    Spacer(Modifier.width(6.dp))
                                    Badge(
                                        containerColor = if ((folder?.unreadUnmutedCount ?: 0) > 0) {
                                            MaterialTheme.colorScheme.primary
                                        } else MaterialTheme.colorScheme.outline,
                                    ) { Text(unread.toString()) }
                                }
                            }
                        }
                    }
                }
            }
            if (scrollable) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    orderedFolders.forEachIndexed { index, folder ->
                        val unread = folder?.unreadCount ?: 0
                        val shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            orderedFolders.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        }
                        ToggleButton(
                            checked = index == selectedIndex,
                            onCheckedChange = { onSelect(folder?.id) },
                            modifier = Modifier.height(40.dp),
                            shapes = shapes,
                            colors = ToggleButtonDefaults.toggleButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                checkedContainerColor = MaterialTheme.colorScheme.primary,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (index == selectedIndex) {
                                    Icon(Icons.Rounded.Done, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    folder?.title ?: stringResource(R.string.chat_folder_all),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                if (unread > 0) {
                                    Spacer(Modifier.width(6.dp))
                                    Badge(
                                        containerColor = if ((folder?.unreadUnmutedCount ?: 0) > 0) {
                                            MaterialTheme.colorScheme.primary
                                        } else MaterialTheme.colorScheme.outline,
                                    ) { Text(unread.toString()) }
                                }
                            }
                        }
                        if (index != orderedFolders.lastIndex) Spacer(
                            Modifier.width(ButtonGroupDefaults.ConnectedSpaceBetween),
                        )
                    }
                }
            } else {
                row(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
            }
        },
    )
}

@Composable
private fun ArchiveRow(
    summary: ArchiveSummary,
    archiveChats: List<ChatRowModel>,
    colors: ChatListColors,
    onClick: () -> Unit,
) {
    val preview = archiveChats.take(3).joinToString(", ") { it.title }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .combinedClickable(onClick = onClick)
            .background(
                if (LocalOcsiDarkTheme.current) Color.Transparent
                else MaterialTheme.colorScheme.surface,
            )
            .padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Archive,
                contentDescription = null,
                tint = Color.White,
            )
        }
        Spacer(Modifier.width(13.dp))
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
private fun SearchChatResultRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title.take(1).uppercase(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SearchMessageResultRow(
    title: String,
    text: String,
    dateText: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title.take(1).uppercase(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = dateText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PlaceholderTab(selectedTab: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 56.dp),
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
private fun ChatRow(
    model: ChatRowModel,
    colors: ChatListColors,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    selected: Boolean,
    repository: ChatRepository,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(model.chatId) { repository.ensureAvatar(model.chatId) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(
                if (selected) MaterialTheme.colorScheme.secondaryContainer
                else if (LocalOcsiDarkTheme.current) Color.Transparent
                else MaterialTheme.colorScheme.surface,
            )
            .padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChatAvatar(model, colors, selected)
        Spacer(Modifier.width(12.dp))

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
                        text = "СКАМ",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                } else if (model.isFake) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "ФЕЙК",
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
                            else -> colors.preview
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
private fun UnreadCounter(model: ChatRowModel, colors: ChatListColors) {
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
private fun ChatAvatar(model: ChatRowModel, colors: ChatListColors, selected: Boolean = false) {
    val cookie = MaterialShapes.Cookie9Sided.toShape()
    val avatarShape = cookie
    Box(
        Modifier.size(56.dp),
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
