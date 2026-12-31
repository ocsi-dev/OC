package org.ocsigram.lite.data.chats

import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import java.util.concurrent.ConcurrentHashMap
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import org.ocsigram.lite.R
import org.ocsigram.lite.common.AppError
import org.ocsigram.lite.common.Outcome
import org.ocsigram.lite.common.appExceptionHandler
import org.ocsigram.lite.common.notify.NoticeAction
import org.ocsigram.lite.common.notify.NoticeText
import org.ocsigram.lite.common.notify.NotificationCenter
import org.ocsigram.lite.tdlib.AuthState
import org.ocsigram.lite.tdlib.TdClient

class ChatRepository(
    private val tdClient: TdClient,
    context: Context,
    private val notifications: NotificationCenter? = null,
) {
    companion object {
        private val searchDateFormatter = DateTimeFormatter
            .ofPattern("dd.MM.yy")
            .withZone(ZoneId.systemDefault())
    }

    private data class ScopeMute(val privateChats: Int, val groupChats: Int, val channelChats: Int)

    data class SearchChatResult(val chatId: Long, val title: String)

    data class SearchMessageResult(
        val chatId: Long,
        val messageId: Long,
        val title: String,
        val text: String,
        val dateText: String,
    )

    enum class SearchMessageFilter { All, Media, Links, Files, Voice }

    data class ChatFolderModel(
        val id: Int,
        val title: String,
        val unreadCount: Int = 0,
        val unreadUnmutedCount: Int = 0,
        val iconName: String = "",
    )

    data class ArchiveSummary(
        val totalCount: Int = 0,
        val unreadCount: Int = 0,
        val mentionCount: Int = 0,
    )

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + appExceptionHandler,
    )
    private val store = ChatStore()
    private val users = ConcurrentHashMap<Long, TdApi.User>()
    private val basicGroups = ConcurrentHashMap<Long, TdApi.BasicGroup>()
    private val supergroups = ConcurrentHashMap<Long, TdApi.Supergroup>()
    private val chatActions = ConcurrentHashMap<Long, MutableMap<String, TdApi.ChatAction>>()
    private val filePaths = ConcurrentHashMap<Int, String>()
    private val downloadingFiles = ConcurrentHashMap.newKeySet<Int>()
    private val avatarDownloadAttempts = ConcurrentHashMap<Int, Long>()
    private val loadComplete = ConcurrentHashMap<ChatListKey, Boolean>()
    private val loading = java.util.concurrent.ConcurrentHashMap<ChatListKey, Boolean>()
    private val chatIdsByUser = ConcurrentHashMap<Long, MutableSet<Long>>()
    private val chatIdsByFile = ConcurrentHashMap<Int, MutableSet<Long>>()
    private val userIdByChatId = ConcurrentHashMap<Long, Long>()
    private val fileIdByChatId = ConcurrentHashMap<Long, Int>()
    private val rowModelCache =
        HashMap<Pair<ChatListKey, Long>, ChatRowModel>()
    @Volatile
    private var myUserId = 0L
    val currentUserId: Long
        get() = myUserId
    @Volatile
    private var scopeMute = ScopeMute(0, 0, 0)
    @Volatile
    private var readyLoaded = false
    @Volatile
    private var readyLoadJob: Job? = null

    private val previewContext = PreviewContext(
        youLabel = appContext.getString(R.string.chat_preview_you),
        draftLabel = appContext.getString(R.string.chat_preview_draft),
        typingLabel = appContext.getString(R.string.chat_preview_typing),
        messageLabel = appContext.getString(R.string.chat_preview_message),
        photoLabel = appContext.getString(R.string.chat_preview_photo),
        videoLabel = appContext.getString(R.string.chat_preview_video),
        fileLabel = appContext.getString(R.string.chat_preview_file),
        audioLabel = appContext.getString(R.string.chat_preview_audio),
        voiceMessageLabel = appContext.getString(R.string.chat_preview_voice),
        videoMessageLabel = appContext.getString(R.string.chat_preview_video_note),
        stickerLabel = appContext.getString(R.string.chat_preview_sticker),
        contactLabel = appContext.getString(R.string.chat_preview_contact),
        locationLabel = appContext.getString(R.string.chat_preview_location),
        pollLabel = appContext.getString(R.string.chat_preview_poll),
        callLabel = appContext.getString(R.string.chat_preview_call),
    )

    private val invalidate =
        MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val mutableMainUnreadCount = MutableStateFlow(0)
    val mainUnreadCount: StateFlow<Int> = mutableMainUnreadCount.asStateFlow()
    private val mutableFolders = MutableStateFlow<List<ChatFolderModel>>(emptyList())
    val folders: StateFlow<List<ChatFolderModel>> = mutableFolders.asStateFlow()
    private var accountPhotoFileId = 0
    private val mutableAccountPhotoPath = MutableStateFlow<String?>(null)
    val accountPhotoPath: StateFlow<String?> = mutableAccountPhotoPath.asStateFlow()
    private val mutableMainChatListPosition = MutableStateFlow(0)
    val mainChatListPosition: StateFlow<Int> = mutableMainChatListPosition.asStateFlow()
    private val mutableFolderUnreadCounts =
        ConcurrentHashMap<Int, Pair<Int, Int>>()
    private val mutableArchiveSummary = MutableStateFlow(ArchiveSummary())
    val archiveSummary: StateFlow<ArchiveSummary> = mutableArchiveSummary.asStateFlow()
    private val mutableChatsByList =
        MutableStateFlow<Map<ChatListKey, List<ChatRowModel>>>(emptyMap())
    val chatsByList: StateFlow<Map<ChatListKey, List<ChatRowModel>>> =
        mutableChatsByList.asStateFlow()
    private val mutableListLoading = MutableStateFlow<Set<ChatListKey>>(emptySet())
    val listLoading: StateFlow<Set<ChatListKey>> = mutableListLoading.asStateFlow()

    init {
        appContext.registerReceiver(
            object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    synchronized(rowModelCache) { rowModelCache.clear() }
                    store.markAllDirty()
                    invalidate.tryEmit(Unit)
                }
            },
            IntentFilter().apply {
                addAction(Intent.ACTION_DATE_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_LOCALE_CHANGED)
            },
            Context.RECEIVER_NOT_EXPORTED,
        )
        scope.launch {
            tdClient.updates.collect { update ->
                try {
                    handleUpdate(update)
                    invalidate.tryEmit(Unit)
                } catch (throwable: Exception) {
                    if (throwable is CancellationException) throw throwable
                    org.ocsigram.lite.common.AppLogger.e(
                        "ChatRepository",
                        "Failed to handle update",
                        throwable,
                    )
                }
            }
        }
        @OptIn(FlowPreview::class)
        scope.launch {
            invalidate.sample(250).collect {
                try {
                    publishDirtyLists()
                } catch (throwable: Exception) {
                    if (throwable is CancellationException) throw throwable
                    org.ocsigram.lite.common.AppLogger.e(
                        "ChatRepository",
                        "Failed to publish chat lists",
                        throwable,
                    )
                }
            }
        }
        scope.launch {
            tdClient.authState.collect { state ->
                if (state is AuthState.Ready) loadReadyData()
                if (state is AuthState.WaitPhone) {
                    val job = readyLoadJob
                    readyLoadJob = null
                    job?.cancel()
                    readyLoaded = false
                    store.clear()
                    users.clear(); basicGroups.clear(); supergroups.clear()
                    chatActions.clear(); filePaths.clear(); downloadingFiles.clear()
                    avatarDownloadAttempts.clear()
                    loadComplete.clear(); loading.clear()
                    mutableListLoading.value = emptySet()
                    chatIdsByUser.clear()
                    chatIdsByFile.clear()
                    userIdByChatId.clear()
                    fileIdByChatId.clear()
                    synchronized(rowModelCache) { rowModelCache.clear() }
                    mutableChatsByList.value = emptyMap()
                    mutableFolders.value = emptyList()
                    mutableFolderUnreadCounts.clear()
                    mutableArchiveSummary.value = ArchiveSummary()
                    mutableMainUnreadCount.value = 0
                    myUserId = 0L
                    mutableMainChatListPosition.value = 0
                    scopeMute = ScopeMute(0, 0, 0)
                    accountPhotoFileId = 0
                    mutableAccountPhotoPath.value = null
                }
            }
        }
        scope.launch {
            tdClient.connectionState.collect { state ->
                if (state is org.ocsigram.lite.tdlib.ConnectionState.Ready && !readyLoaded) {
                    loadReadyData()
                }
            }
        }
    }

    fun loadMore() {
        loadMore(ChatListKey.Main)
    }

    fun loadMore(key: ChatListKey) {
        if (loadComplete[key] == true || loading.put(key, true) != null) return
        mutableListLoading.update { it + key }
        scope.launch {
            val result = tdClient.send(TdApi.LoadChats(key.toTd(), 30))
            loading.remove(key)
            mutableListLoading.update { it - key }
            if (result is Outcome.Failure) {
                val code = when (val error = result.error) {
                    is AppError.Server -> error.code
                    is AppError.Unknown -> error.code
                    else -> null
                }
                if (code == 404) {
                    loadComplete[key] = true
                } else {
                    notifications?.warning(
                        org.ocsigram.lite.R.string.chats_load_failed,
                        action = NoticeAction(
                            NoticeText.Res(org.ocsigram.lite.R.string.retry_action),
                        ) { loadMore(key) },
                    )
                }
            }
        }
    }

    fun ensureAvatar(chatId: Long) {
        val chat = store.getChat(chatId) ?: return
        val file = avatarFile(chat) ?: return
        if (file.local.isDownloadingCompleted && file.local.path.isNotEmpty()) {
            if (filePaths.put(file.id, file.local.path) != file.local.path) {
                store.markDirty(chat)
                invalidate.tryEmit(Unit)
            }
            return
        }
        if (!file.local.canBeDownloaded) return
        val now = System.currentTimeMillis()
        val lastAttempt = avatarDownloadAttempts[file.id] ?: 0L
        if (downloadingFiles.contains(file.id)) {
            if (file.local.path.isNotEmpty()) return
            if (now - lastAttempt < 30_000) return
        }
        downloadingFiles.add(file.id)
        avatarDownloadAttempts[file.id] = now
        scope.launch {
            val result = tdClient.send(TdApi.DownloadFile(file.id, 32, 0, 0, false))
            if (result is Outcome.Failure) downloadingFiles.remove(file.id)
        }
    }

    private fun updateAccountPhoto(user: TdApi.User) {
        val file = user.profilePhoto?.small
        accountPhotoFileId = file?.id ?: 0
        val ready = file != null && file.local.isDownloadingCompleted && file.local.path.isNotEmpty()
        mutableAccountPhotoPath.value = if (ready) file?.local?.path else null
        if (file != null && !ready && file.local.canBeDownloaded) {
            scope.launch { tdClient.send(TdApi.DownloadFile(file.id, 32, 0, 0, false)) }
        }
    }

    @Synchronized
    private fun loadReadyData() {
        if (readyLoaded || readyLoadJob?.isActive == true) return
        readyLoadJob = scope.launch {
            val getMe = retryOutcome { tdClient.send(TdApi.GetMe()) }
            var complete = true
            when (getMe) {
                is Outcome.Success -> {
                    myUserId = getMe.value.id
                    updateAccountPhoto(getMe.value)
                    synchronized(rowModelCache) { rowModelCache.clear() }
                }
                is Outcome.Failure -> {
                    complete = false
                    notifications?.background(
                        getMe.error,
                        "chats.startup",
                        (getMe.error as? AppError.Unknown)?.cause,
                    )
                    org.ocsigram.lite.common.AppLogger.e(
                        "ChatRepository",
                        "Failed to load current user",
                    )
                }
            }
            listOf(
                TdApi.NotificationSettingsScopePrivateChats(),
                TdApi.NotificationSettingsScopeGroupChats(),
                TdApi.NotificationSettingsScopeChannelChats(),
            ).forEach { scope ->
                val result = retryOutcome {
                    tdClient.send(TdApi.GetScopeNotificationSettings(scope))
                }
                when (result) {
                    is Outcome.Success -> updateScopeMute(scope, result.value.muteFor)
                    is Outcome.Failure -> {
                        complete = false
                        org.ocsigram.lite.common.AppLogger.e(
                            "ChatRepository",
                            "Failed to load notification settings",
                        )
                    }
                }
            }
            val mainChats = retryOutcome {
                tdClient.send(TdApi.LoadChats(TdApi.ChatListMain(), 30))
            }
            if (mainChats is Outcome.Failure) {
                complete = false
                notifications?.background(mainChats.error, "chats.loadMain")
                org.ocsigram.lite.common.AppLogger.e(
                    "ChatRepository",
                    "Failed to load main chat list",
                )
            }
            val archiveChats = retryOutcome {
                tdClient.send(TdApi.LoadChats(TdApi.ChatListArchive(), 20))
            }
            if (archiveChats is Outcome.Failure) {
                complete = false
                notifications?.background(archiveChats.error, "chats.loadArchive")
                org.ocsigram.lite.common.AppLogger.e(
                    "ChatRepository",
                    "Failed to load archive chat list",
                )
            }
            readyLoaded = complete
            synchronized(this@ChatRepository) {
                readyLoadJob = null
            }
        }
    }

    private suspend fun <T> retryOutcome(
        delaysMs: List<Long> = listOf(1_000, 3_000, 8_000),
        block: suspend () -> Outcome<T>,
    ): Outcome<T> {
        var last = block()
        for (delayMs in delaysMs) {
            val failure = (last as? Outcome.Failure) ?: return last
            val shouldRetry = failure.error is AppError.Offline ||
                failure.error is AppError.Server ||
                failure.error is AppError.TdlibNotReady ||
                failure.error is AppError.Unknown
            if (!shouldRetry) return last
            delay(delayMs)
            last = block()
        }
        return last
    }

    private fun updateScopeMute(scope: TdApi.NotificationSettingsScope, muteFor: Int) {
        scopeMute = when (scope) {
            is TdApi.NotificationSettingsScopePrivateChats ->
                scopeMute.copy(privateChats = muteFor)
            is TdApi.NotificationSettingsScopeGroupChats ->
                scopeMute.copy(groupChats = muteFor)
            is TdApi.NotificationSettingsScopeChannelChats ->
                scopeMute.copy(channelChats = muteFor)
            else -> scopeMute
        }
        synchronized(rowModelCache) { rowModelCache.clear() }
        store.markAllDirty()
        invalidate.tryEmit(Unit)
    }

    private fun handleUpdate(update: TdApi.Update) {
        when (update) {
            is TdApi.UpdateNewChat -> {
                removeChatIndexes(update.chat.id)
                store.putChat(update.chat)
                indexChat(update.chat)
                ensureAvatar(update.chat.id)
            }
            is TdApi.UpdateChatPosition -> store.setPosition(update.chatId, update.position)
            is TdApi.UpdateChatLastMessage -> {
                store.updateChat(update.chatId) { it.lastMessage = update.lastMessage }
                store.setPositions(update.chatId, update.positions)
            }
            is TdApi.UpdateChatDraftMessage -> {
                store.updateChat(update.chatId) { it.draftMessage = update.draftMessage }
                store.setPositions(update.chatId, update.positions)
            }
            is TdApi.UpdateChatTitle -> store.updateChat(update.chatId) {
                it.title = update.title
            }
            is TdApi.UpdateChatPhoto -> {
                store.updateChat(update.chatId) { it.photo = update.photo }
                store.getChat(update.chatId)?.let { chat ->
                    removeChatIndexes(chat.id)
                    indexChat(chat)
                    ensureAvatar(chat.id)
                }
            }
            is TdApi.UpdateChatReadInbox -> store.updateChat(update.chatId) {
                it.lastReadInboxMessageId = update.lastReadInboxMessageId
                it.unreadCount = update.unreadCount
            }
            is TdApi.UpdateChatReadOutbox -> store.updateChat(update.chatId) {
                it.lastReadOutboxMessageId = update.lastReadOutboxMessageId
            }
            is TdApi.UpdateChatUnreadMentionCount -> store.updateChat(update.chatId) {
                it.unreadMentionCount = update.unreadMentionCount
            }
            is TdApi.UpdateChatUnreadReactionCount -> store.updateChat(update.chatId) {
                it.unreadReactionCount = update.unreadReactionCount
            }
            is TdApi.UpdateChatIsMarkedAsUnread -> store.updateChat(update.chatId) {
                it.isMarkedAsUnread = update.isMarkedAsUnread
            }
            is TdApi.UpdateChatNotificationSettings -> store.updateChat(update.chatId) {
                it.notificationSettings = update.notificationSettings
            }
            is TdApi.UpdateScopeNotificationSettings -> updateScopeMute(update.scope, update.notificationSettings.muteFor)
            is TdApi.UpdateUnreadChatCount -> {
                if (update.chatList is TdApi.ChatListMain) {
                    mutableMainUnreadCount.value = update.unreadCount
                }
                if (update.chatList is TdApi.ChatListArchive) {
                    mutableArchiveSummary.update {
                        it.copy(
                            totalCount = update.totalCount,
                            unreadCount = update.unreadCount,
                        )
                    }
                }
                val list = update.chatList
                if (list is TdApi.ChatListFolder) {
                    val folderId = list.chatFolderId
                    mutableFolderUnreadCounts[folderId] =
                        update.unreadCount to update.unreadUnmutedCount
                    mutableFolders.value = mutableFolders.value.map { folder ->
                        if (folder.id == folderId) {
                            folder.copy(
                                unreadCount = update.unreadCount,
                                unreadUnmutedCount = update.unreadUnmutedCount,
                            )
                        } else {
                            folder
                        }
                    }
                }
            }
            is TdApi.UpdateChatFolders -> {
                mutableMainChatListPosition.value =
                    update.mainChatListPosition.coerceIn(0, update.chatFolders.size)
                mutableFolders.value = update.chatFolders.map { folder ->
                    val counts = mutableFolderUnreadCounts[folder.id]
                        ?: (0 to 0)
                    ChatFolderModel(
                        id = folder.id,
                        title = folder.name.text.text,
                        unreadCount = counts.first,
                        unreadUnmutedCount = counts.second,
                        iconName = folder.icon?.name.orEmpty(),
                    )
                }
            }
            is TdApi.UpdateChatAddedToList -> store.getChat(update.chatId)?.let { store.markDirty(it) }
            is TdApi.UpdateChatRemovedFromList -> store.getChat(update.chatId)?.let { store.markDirty(it) }
            is TdApi.UpdateUser -> {
                users[update.user.id] = update.user
                if (update.user.id == myUserId) updateAccountPhoto(update.user)
                chatIdsByUser[update.user.id]?.toSet()?.forEach { chatId ->
                    val chat = store.getChat(chatId) ?: return@forEach
                    val file = avatarFile(chat)
                    if (file != null) {
                        chatIdsByFile.getOrPut(file.id) { ConcurrentHashMap.newKeySet() }.add(chatId)
                    }
                    ensureAvatar(chatId)
                    store.markDirty(chat)
                }
            }
            is TdApi.UpdateUserStatus -> {
                users[update.userId]?.status = update.status
                chatIdsByUser[update.userId]?.toSet()?.forEach { chatId ->
                    store.getChat(chatId)?.let { store.markDirty(it) }
                }
            }
            is TdApi.UpdateBasicGroup -> {
                basicGroups[update.basicGroup.id] = update.basicGroup
                store.getChats()
                    .filter { chat ->
                        (chat.type as? TdApi.ChatTypeBasicGroup)?.basicGroupId == update.basicGroup.id
                    }
                    .forEach { chat -> store.markDirty(chat) }
            }
            is TdApi.UpdateSupergroup -> {
                supergroups[update.supergroup.id] = update.supergroup
                store.getChats()
                    .filter { chat ->
                        (chat.type as? TdApi.ChatTypeSupergroup)?.supergroupId == update.supergroup.id
                    }
                    .forEach { chat -> store.markDirty(chat) }
            }
            is TdApi.UpdateChatAction -> {
                val senderKey = when (val sender = update.senderId) {
                    is TdApi.MessageSenderUser -> "u:${sender.userId}"
                    is TdApi.MessageSenderChat -> "c:${sender.chatId}"
                    else -> "x"
                }
                val actions = chatActions.getOrPut(update.chatId) { ConcurrentHashMap() }
                if (update.action is TdApi.ChatActionCancel) actions.remove(senderKey)
                else actions[senderKey] = update.action
                store.getChat(update.chatId)?.let { store.markDirty(it) }
            }
            is TdApi.UpdateMessageSendSucceeded -> store.updateChat(update.message.chatId) {
                it.lastMessage = update.message
            }
            is TdApi.UpdateMessageSendFailed -> store.updateChat(update.message.chatId) {
                it.lastMessage = update.message
            }
            is TdApi.UpdateFile -> {
                val file = update.file
                if (file.id == accountPhotoFileId && file.local.isDownloadingCompleted && file.local.path.isNotEmpty()) {
                    mutableAccountPhotoPath.value = file.local.path
                }
                if (!file.local.isDownloadingActive) {
                    downloadingFiles.remove(file.id)
                }
                if (file.local.isDownloadingCompleted && file.local.path.isNotEmpty()) {
                    filePaths[file.id] = file.local.path
                    chatIdsByFile[file.id]?.toSet()?.forEach { chatId ->
                        store.getChat(chatId)?.let { store.markDirty(it) }
                    }
                    invalidate.tryEmit(Unit)
                }
            }
        }
    }

    private fun publishDirtyLists() {
        val snapshot = store.takeSnapshot()
        val keys = snapshot.lists
        val dirtyChats = snapshot.chats
        if (keys.isEmpty()) return

        val published = mutableChatsByList.value.toMutableMap()
        keys.forEach { key ->
            val ordered = store.orderedIds(key)
            val newList = ordered.mapNotNull { chatId ->
                val cacheKey = key to chatId
                val cached = synchronized(rowModelCache) {
                    rowModelCache[cacheKey]
                }
                val model = if (chatId in dirtyChats || cached == null) {
                    val recalculated = toRowModel(chatId, key)
                    if (recalculated != null) {
                        synchronized(rowModelCache) {
                            rowModelCache[cacheKey] = recalculated
                        }
                    }
                    recalculated
                } else {
                    cached
                }
                model
            }
            val oldList = published[key]
            if (oldList != newList) {
                published[key] = newList
            }
        }
        mutableChatsByList.value = published

        val archiveChats = published[ChatListKey.Archive].orEmpty()
        mutableArchiveSummary.update {
            it.copy(mentionCount = archiveChats.count { chat -> chat.hasUnreadMention })
        }
    }

    private fun toRowModel(chatId: Long, key: ChatListKey): ChatRowModel? {
        val chat = store.getChat(chatId) ?: return null
        val position = chat.positions.firstOrNull { it.list.toKey() == key } ?: return null
        if (position.order == 0L) return null

        val action = chatActions[chatId]?.values?.firstOrNull()
        val draft = chat.draftMessage
        val message = chat.lastMessage
        val isSavedMessages = (chat.type as? TdApi.ChatTypePrivate)?.userId == myUserId
        val title = if (isSavedMessages) appContext.getString(R.string.chat_saved_messages) else chat.title

        val previewPair = when {
            action != null -> previewContext.typingLabel to PreviewKind.Typing
            draft != null -> "${previewContext.draftLabel} ${draftPreview(draft)}".trim() to PreviewKind.Draft
            message != null -> messagePreviewText(message, previewContext) to
                if (message.content is TdApi.MessageChatAddMembers ||
                    message.content is TdApi.MessageChatJoinByLink ||
                    message.content is TdApi.MessageChatDeleteMember ||
                    message.content is TdApi.MessageChatChangeTitle ||
                    message.content is TdApi.MessageChatChangePhoto ||
                    message.content is TdApi.MessagePinMessage ||
                    message.content is TdApi.MessageContactRegistered
                ) PreviewKind.Service else PreviewKind.Normal
            else -> "" to PreviewKind.Normal
        }

        val senderPrefix = if (action == null && draft == null && message != null) {
            senderPrefix(chat, message, previewContext, myUserId) { userId ->
                users[userId]?.firstName?.trim()?.takeIf { it.isNotEmpty() }
            }
        } else null

        val epoch = draft?.takeIf { it.date > (message?.date ?: 0) }?.date?.toLong()
            ?: message?.date?.toLong()
        val outgoing = message?.isOutgoing == true
        val delivery = if (outgoing) when {
            message.sendingState is TdApi.MessageSendingStatePending -> DeliveryState.Sending
            message.sendingState is TdApi.MessageSendingStateFailed -> DeliveryState.Failed
            chat.lastReadOutboxMessageId >= message.id -> DeliveryState.Read
            else -> DeliveryState.Sent
        } else null

        val privateUser = privateUser(chat)
        val isVerified = when (val type = chat.type) {
            is TdApi.ChatTypePrivate, is TdApi.ChatTypeSecret ->
                privateUser?.verificationStatus?.isVerified == true
            is TdApi.ChatTypeSupergroup ->
                supergroups[type.supergroupId]?.verificationStatus?.isVerified == true
            else -> false
        }
        val verification = when (val type = chat.type) {
            is TdApi.ChatTypePrivate, is TdApi.ChatTypeSecret -> privateUser?.verificationStatus
            is TdApi.ChatTypeSupergroup -> supergroups[type.supergroupId]?.verificationStatus
            else -> null
        }

        val avatarPath = avatarFile(chat)?.let { filePaths[it.id] }
        val avatar = if (isSavedMessages) {
            AvatarModel(chat.id, null, "", chat.accentColorId.coerceIn(0, 6))
        } else {
            AvatarModel(chat.id, avatarPath, initials(title), avatarColorIndex(chat))
        }

        val online = privateUser?.status is TdApi.UserStatusOnline &&
            (privateUser?.type !is TdApi.UserTypeBot)

        return ChatRowModel(
            chatId = chat.id,
            privateUserId = (chat.type as? TdApi.ChatTypePrivate)?.userId
                ?: (chat.type as? TdApi.ChatTypeSecret)?.userId,
            isChannel = (chat.type as? TdApi.ChatTypeSupergroup)?.isChannel == true,
            title = title,
            avatar = avatar,
            senderPrefix = senderPrefix,
            previewText = previewPair.first,
            previewKind = previewPair.second,
            isPhoto = previewPair.second == PreviewKind.Normal && message?.content is TdApi.MessagePhoto,
            timeText = epoch?.let { formatListDate(it) }.orEmpty(),
            delivery = delivery,
            unreadCount = chat.unreadCount,
            hasUnreadMention = chat.unreadMentionCount > 0,
            hasUnreadReaction = chat.unreadReactionCount > 0,
            isMarkedUnread = chat.isMarkedAsUnread,
            isMuted = isMuted(chat),
            isPinned = position.isPinned,
            isVerified = isVerified,
            isOnline = online,
            isSavedMessages = isSavedMessages,
            isScam = verification?.isScam == true,
            isFake = verification?.isFake == true,
        )
    }

    private fun isMuted(chat: TdApi.Chat): Boolean {
        val settings = chat.notificationSettings
        val muteFor = if (settings.useDefaultMuteFor) scopeMuteFor(chat.type) else settings.muteFor
        return muteFor > 0
    }

    private fun scopeMuteFor(type: TdApi.ChatType): Int = when (type) {
        is TdApi.ChatTypePrivate, is TdApi.ChatTypeSecret -> scopeMute.privateChats
        is TdApi.ChatTypeBasicGroup -> scopeMute.groupChats
        is TdApi.ChatTypeSupergroup ->
            if (type.isChannel) scopeMute.channelChats else scopeMute.groupChats
        else -> 0
    }

    private fun removeChatIndexes(chatId: Long) {
        userIdByChatId.remove(chatId)?.let { userId ->
            chatIdsByUser[userId]?.let { ids ->
                ids.remove(chatId)
                if (ids.isEmpty()) chatIdsByUser.remove(userId, ids)
            }
        }
        fileIdByChatId.remove(chatId)?.let { fileId ->
            chatIdsByFile[fileId]?.let { ids ->
                ids.remove(chatId)
                if (ids.isEmpty()) chatIdsByFile.remove(fileId, ids)
            }
        }
    }

    private fun indexChat(chat: TdApi.Chat) {
        privateUser(chat)?.id?.let { userId ->
            userIdByChatId[chat.id] = userId
            chatIdsByUser.getOrPut(userId) {
                ConcurrentHashMap.newKeySet()
            }.add(chat.id)
        }
        avatarFile(chat)?.id?.let { fileId ->
            fileIdByChatId[chat.id] = fileId
            chatIdsByFile.getOrPut(fileId) {
                ConcurrentHashMap.newKeySet()
            }.add(chat.id)
        }
    }

    private fun privateUser(chat: TdApi.Chat): TdApi.User? {
        val userId = when (val type = chat.type) {
            is TdApi.ChatTypePrivate -> type.userId
            is TdApi.ChatTypeSecret -> type.userId
            else -> null
        } ?: return null
        return users[userId]
    }

    private fun avatarFile(chat: TdApi.Chat): TdApi.File? =
        chat.photo?.small ?: privateUser(chat)?.profilePhoto?.small

    suspend fun archiveChat(chatId: Long): Outcome<Unit> {
        return tdClient.send(
            TdApi.AddChatToList(chatId, TdApi.ChatListArchive()),
        ).toUnitOutcome()
    }

    suspend fun unarchiveChat(chatId: Long): Outcome<Unit> {
        return tdClient.send(
            TdApi.AddChatToList(chatId, TdApi.ChatListMain()),
        ).toUnitOutcome()
    }

    suspend fun searchRecentChats(limit: Int = 50): Outcome<List<SearchChatResult>> =
        searchChatsByQuery("", limit)

    suspend fun searchChats(query: String, limit: Int = 20): Outcome<List<SearchChatResult>> =
        searchChatsByQuery(query, limit)

    suspend fun searchPublicChats(query: String): Outcome<List<SearchChatResult>> {
        return when (val result = tdClient.send(TdApi.SearchPublicChats(query, null))) {
            is Outcome.Success -> Outcome.Success(
                result.value.chatIds.toList().mapNotNull { searchChatResult(it) },
            )
            is Outcome.Failure -> result
        }
    }

    suspend fun searchMessages(
        query: String,
        offset: String = "",
        filter: SearchMessageFilter = SearchMessageFilter.All,
    ):
        Outcome<Pair<List<SearchMessageResult>, String>> {
        val tdFilter = when (filter) {
            SearchMessageFilter.All -> null
            SearchMessageFilter.Media -> TdApi.SearchMessagesFilterPhotoAndVideo()
            SearchMessageFilter.Links -> TdApi.SearchMessagesFilterUrl()
            SearchMessageFilter.Files -> TdApi.SearchMessagesFilterDocument()
            SearchMessageFilter.Voice -> TdApi.SearchMessagesFilterVoiceAndVideoNote()
        }
        return when (
            val result = tdClient.send(
                TdApi.SearchMessages(null, query, offset, 50, tdFilter, null, 0, 0),
            )
        ) {
            is Outcome.Success -> {
                val messages = result.value.messages.mapNotNull { message ->
                    val title = searchChatResult(message.chatId)?.title
                        ?: return@mapNotNull null
                    val text = (message.content as? TdApi.MessageText)?.text?.text
                        ?: appContext.getString(R.string.chat_new_message)
                    val dateText = formatSearchDate(message.date)
                    SearchMessageResult(
                        chatId = message.chatId,
                        messageId = message.id,
                        title = title,
                        text = text.replace('\n', ' '),
                        dateText = dateText,
                    )
                }
                Outcome.Success(messages to result.value.nextOffset)
            }
            is Outcome.Failure -> result
        }
    }

    private suspend fun searchChatsByQuery(
        query: String,
        limit: Int,
    ): Outcome<List<SearchChatResult>> {
        return when (
            val result = tdClient.send(TdApi.SearchChats(query, null, limit))
        ) {
            is Outcome.Success -> Outcome.Success(
                result.value.chatIds.toList().mapNotNull { searchChatResult(it) },
            )
            is Outcome.Failure -> result
        }
    }

    private suspend fun searchChatResult(chatId: Long): SearchChatResult? {
        val chat = store.getChat(chatId)
            ?: (tdClient.send(TdApi.GetChat(chatId)) as? Outcome.Success)?.value
            ?: return null
        return SearchChatResult(chatId = chatId, title = chat.title)
    }

    private fun formatSearchDate(timestamp: Int): String =
        searchDateFormatter.format(Instant.ofEpochSecond(timestamp.toLong()))

    suspend fun toggleChatPinned(chatIds: List<Long>, chatList: ChatListKey, pin: Boolean): Outcome<Unit> {
        if (pin) {
            val optionName = if (chatList == ChatListKey.Archive) {
                "pinned_archived_chat_count_max"
            } else {
                "pinned_chat_count_max"
            }
            when (val result = tdClient.send(TdApi.GetOption(optionName))) {
                is Outcome.Success -> {
                    val max = (result.value as? TdApi.OptionValueInteger)?.value ?: 0L
                    val alreadyPinned = store.orderedIds(chatList).count { chatId ->
                        store.getChat(chatId)?.positions?.firstOrNull { it.list.toKey() == chatList }?.isPinned == true
                    }
                    val toAdd = chatIds.count { chatId ->
                        store.getChat(chatId)?.positions?.firstOrNull { it.list.toKey() == chatList }?.isPinned != true
                    }
                    if (alreadyPinned + toAdd > max) {
                        return Outcome.Failure(AppError.PinLimit(max))
                    }
                }
                is Outcome.Failure -> return result
            }
        }

        chatIds.forEach { chatId ->
            when (val result = tdClient.send(TdApi.ToggleChatIsPinned(chatList.toTd(), chatId, pin))) {
                is Outcome.Failure -> return result
                is Outcome.Success -> Unit
            }
        }
        return Outcome.Success(Unit)
    }

    suspend fun setChatMuted(chatIds: List<Long>, muted: Boolean): Outcome<Unit> {
        chatIds.forEach { chatId ->
            val chat = store.getChat(chatId) ?: return@forEach
            val settings = chat.notificationSettings
            val updated = TdApi.ChatNotificationSettings(
                false,
                if (muted) Int.MAX_VALUE else 0,
                settings.useDefaultSound,
                settings.soundId,
                settings.useDefaultShowPreview,
                settings.showPreview,
                settings.useDefaultMuteStories,
                settings.muteStories,
                settings.useDefaultStorySound,
                settings.storySoundId,
                settings.useDefaultShowStoryPoster,
                settings.showStoryPoster,
                settings.useDefaultDisablePinnedMessageNotifications,
                settings.disablePinnedMessageNotifications,
                settings.useDefaultDisableMentionNotifications,
                settings.disableMentionNotifications,
            )
            when (val result = tdClient.send(TdApi.SetChatNotificationSettings(chatId, updated))) {
                is Outcome.Failure -> return result
                is Outcome.Success -> Unit
            }
        }
        return Outcome.Success(Unit)
    }

    suspend fun setChatsUnread(chatIds: List<Long>, unread: Boolean): Outcome<Unit> {
        chatIds.forEach { chatId ->
            if (!unread) {
                val lastMessageId = store.getChat(chatId)?.lastMessage?.id ?: 0L
                if (lastMessageId != 0L) {
                    when (val result = tdClient.send(TdApi.ViewMessages(chatId, longArrayOf(lastMessageId), null, true))) {
                        is Outcome.Failure -> return result
                        is Outcome.Success -> Unit
                    }
                }
            }
            when (val result = tdClient.send(TdApi.ToggleChatIsMarkedAsUnread(chatId, unread))) {
                is Outcome.Failure -> return result
                is Outcome.Success -> Unit
            }
        }
        return Outcome.Success(Unit)
    }

    suspend fun archiveChats(chatIds: List<Long>, unarchive: Boolean): Outcome<Unit> {
        val target = if (unarchive) TdApi.ChatListMain() else TdApi.ChatListArchive()
        chatIds.forEach { chatId ->
            when (val result = tdClient.send(TdApi.AddChatToList(chatId, target))) {
                is Outcome.Failure -> return result
                is Outcome.Success -> Unit
            }
        }
        return Outcome.Success(Unit)
    }

    private fun <T : TdApi.Object> Outcome<T>.toUnitOutcome(): Outcome<Unit> =
        when (this) {
            is Outcome.Success -> Outcome.Success(Unit)
            is Outcome.Failure -> this
        }

    suspend fun deleteChat(chatId: Long, revoke: Boolean): Outcome<Unit> {
        val chat = store.getChat(chatId)
        if (chat?.type is TdApi.ChatTypeSupergroup) {
            return tdClient.send(TdApi.LeaveChat(chatId)).toUnitOutcome()
        }
        val isPrivate = chat?.type is TdApi.ChatTypePrivate || chat?.type is TdApi.ChatTypeSecret
        if (!isPrivate) {
            when (val result = tdClient.send(TdApi.LeaveChat(chatId))) {
                is Outcome.Failure -> return result
                is Outcome.Success -> Unit
            }
        }
        return when (val result = tdClient.send(TdApi.DeleteChatHistory(chatId, true, revoke && isPrivate))) {
            is Outcome.Failure -> result
            is Outcome.Success -> Outcome.Success(Unit)
        }
    }
}
