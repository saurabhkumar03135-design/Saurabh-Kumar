package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AiChatBubble
import com.example.data.AiPersona
import com.example.data.AiRepository
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.CommentUi
import com.example.data.FeedItemUi
import com.example.data.NotificationUi
import com.example.data.SavedItem
import com.example.data.StoryHighlight
import com.example.data.StoryUi
import com.example.data.UserPost
import com.example.data.UserProfile
import com.example.data.VaultItem
import com.example.data.ZyloRepository
import com.example.data.ZyloSampleCatalog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ZyloUiState<out T> {
    data object Loading : ZyloUiState<Nothing>
    data class Success<T>(val data: T) : ZyloUiState<T>
    data class Error(val message: String) : ZyloUiState<Nothing>
}

enum class BottomTab(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    REELS("Reels"),
    PROFILE("Profile")
}

enum class ZyloOverlay {
    NONE,
    CHATS,
    NOTIFICATIONS,
    AI_DOST,
    META_AI,
    CREATE_STUDIO,
    CAMERA_FILTER,
    LIVE_STREAM,
    ZYLO_TV,
    COIN_GAME,
    SECRET_VAULT,
    PRO_DASHBOARD,
    INSIGHTS,
    PRIVACY_SAFETY,
    QR_CODE,
    VOICE_CALL,
    VIDEO_CALL,
    VOICE_COMMAND
}

class ZyloViewModel(
    private val repository: ZyloRepository?,
    private val aiRepository: AiRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(BottomTab.HOME)
    val selectedTab: StateFlow<BottomTab> = _selectedTab.asStateFlow()

    private val _activeOverlay = MutableStateFlow(ZyloOverlay.NONE)
    val activeOverlay: StateFlow<ZyloOverlay> = _activeOverlay.asStateFlow()

    private val _homeFeedFilter = MutableStateFlow("All")
    val homeFeedFilter: StateFlow<String> = _homeFeedFilter.asStateFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    private val _offlineChatSimulation = MutableStateFlow(false)
    val offlineChatSimulation: StateFlow<Boolean> = _offlineChatSimulation.asStateFlow()

    private val _activeCallName = MutableStateFlow("Aarav Sharma")
    val activeCallName: StateFlow<String> = _activeCallName.asStateFlow()

    private val _likedIds = MutableStateFlow<Set<String>>(emptySet())
    val likedIds: StateFlow<Set<String>> = _likedIds.asStateFlow()

    private val _followedHandles = MutableStateFlow(setOf("aarav_fx", "meera_beats"))
    val followedHandles: StateFlow<Set<String>> = _followedHandles.asStateFlow()

    private val _repostedIds = MutableStateFlow<Set<String>>(emptySet())
    val repostedIds: StateFlow<Set<String>> = _repostedIds.asStateFlow()

    private val _sampleComments = MutableStateFlow<Map<String, List<CommentUi>>>(emptyMap())
    val sampleComments: StateFlow<Map<String, List<CommentUi>>> = _sampleComments.asStateFlow()

    private val _notifications = MutableStateFlow(ZyloSampleCatalog.sampleNotifications)
    val notifications: StateFlow<List<NotificationUi>> = _notifications.asStateFlow()

    private val _activeStory = MutableStateFlow<StoryUi?>(null)
    val activeStory: StateFlow<StoryUi?> = _activeStory.asStateFlow()

    private val _remixSourcePost = MutableStateFlow<FeedItemUi?>(null)
    val remixSourcePost: StateFlow<FeedItemUi?> = _remixSourcePost.asStateFlow()

    private val _selectedHashtag = MutableStateFlow<String?>(null)
    val selectedHashtag: StateFlow<String?> = _selectedHashtag.asStateFlow()

    private val _padhaiSecondsLeft = MutableStateFlow(25 * 60)
    val padhaiSecondsLeft: StateFlow<Int> = _padhaiSecondsLeft.asStateFlow()

    private val _padhaiRunning = MutableStateFlow(false)
    val padhaiRunning: StateFlow<Boolean> = _padhaiRunning.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _aiDostMessages = MutableStateFlow(
        listOf(
            AiChatBubble(
                id = "dost_welcome",
                text = "Hey dost! 💜 Main hoon tera AI Dost. Kaisa chal raha hai din? Padhai, mood, ya koi creative idea discuss karna hai?",
                fromUser = false,
                persona = AiPersona.AI_DOST
            )
        )
    )
    val aiDostMessages: StateFlow<List<AiChatBubble>> = _aiDostMessages.asStateFlow()

    private val _metaAiMessages = MutableStateFlow(
        listOf(
            AiChatBubble(
                id = "meta_welcome",
                text = "Hi! I'm Meta AI on ZYLO ✨ Ask me for viral Reel ideas, purple aesthetic captions, hashtags, or quick facts.",
                fromUser = false,
                persona = AiPersona.META_AI
            )
        )
    )
    val metaAiMessages: StateFlow<List<AiChatBubble>> = _metaAiMessages.asStateFlow()

    private val _aiStreamingText = MutableStateFlow<String?>(null)
    val aiStreamingText: StateFlow<String?> = _aiStreamingText.asStateFlow()

    private val _aiLoadingPersona = MutableStateFlow<AiPersona?>(null)
    val aiLoadingPersona: StateFlow<AiPersona?> = _aiLoadingPersona.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private fun <T> Flow<T>.toUiStateFlow(tag: String, errorLabel: String): StateFlow<ZyloUiState<T>> =
        this.map<T, ZyloUiState<T>> { ZyloUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(tag, errorLabel, rootError)
                emit(ZyloUiState.Error(rootError.message ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = ZyloUiState.Loading
            )

    private val _guestProfile = MutableStateFlow(
        UserProfile(
            id = "guest",
            userId = "guest",
            username = "zylo_guest",
            displayName = initialDisplayName.ifBlank { "Guest User" },
            bio = "Exploring ZYLO in Guest Mode ✨ #ZYLO",
            statusText = "Vibing on ZYLO",
            noteText = "Drop a hi! 👋"
        )
    )
    private val _guestPosts = MutableStateFlow<List<UserPost>>(emptyList())
    private val _guestSaved = MutableStateFlow<List<SavedItem>>(emptyList())
    private val _guestVault = MutableStateFlow<List<VaultItem>>(emptyList())
    private val _guestHighlights = MutableStateFlow<List<StoryHighlight>>(emptyList())
    private val _guestConversations = MutableStateFlow(
        listOf(
            ChatThread(
                id = "chat_aarav",
                userId = "guest",
                title = "Aarav Sharma",
                handle = "aarav_fx",
                threadType = "dm",
                lastMessage = "Hey! Saw your rooftop reel 🔥",
                memberCount = 2L
            ),
            ChatThread(
                id = "chat_squad",
                userId = "guest",
                title = "ZYLO Purple Squad",
                handle = "squad_group",
                threadType = "group",
                lastMessage = "Meera: Studio session at 8 PM!",
                memberCount = 6L
            ),
            ChatThread(
                id = "chat_channel",
                userId = "guest",
                title = "ZYLO Creators Hub",
                handle = "zylo_official",
                threadType = "channel",
                lastMessage = "New Trial Reels & Remix features live!",
                memberCount = 1240L
            ),
            ChatThread(
                id = "chat_offline",
                userId = "guest",
                title = "Nearby Mesh Chat",
                handle = "mesh_peer",
                threadType = "offline",
                lastMessage = "Ready for Bina Internet Chat",
                memberCount = 2L
            )
        )
    )
    private val _guestMessagesMap = MutableStateFlow(
        mapOf(
            "chat_aarav" to listOf(
                ChatMessage(
                    id = "seed_msg_aarav",
                    userId = "guest",
                    chatId = "chat_aarav",
                    senderName = "Aarav Sharma",
                    body = "Hey! Saw your rooftop reel 🔥",
                    fromSelf = false
                )
            ),
            "chat_squad" to listOf(
                ChatMessage(
                    id = "seed_msg_squad",
                    userId = "guest",
                    chatId = "chat_squad",
                    senderName = "ZYLO Purple Squad",
                    body = "Meera: Studio session at 8 PM!",
                    fromSelf = false
                )
            ),
            "chat_channel" to listOf(
                ChatMessage(
                    id = "seed_msg_channel",
                    userId = "guest",
                    chatId = "chat_channel",
                    senderName = "ZYLO Creators Hub",
                    body = "New Trial Reels & Remix features live!",
                    fromSelf = false
                )
            ),
            "chat_offline" to listOf(
                ChatMessage(
                    id = "seed_msg_offline",
                    userId = "guest",
                    chatId = "chat_offline",
                    senderName = "Nearby Mesh Chat",
                    body = "Ready for Bina Internet Chat",
                    fromSelf = false
                )
            )
        )
    )

    val profileState: StateFlow<ZyloUiState<UserProfile?>> =
        if (repository != null) {
            repository.observeProfile(currentUserId)
                .toUiStateFlow("ZyloProfileVM", "Failed to load profile")
        } else {
            _guestProfile
                .map<UserProfile?, ZyloUiState<UserProfile?>> { ZyloUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, ZyloUiState.Success(_guestProfile.value))
        }

    val userPostsState: StateFlow<ZyloUiState<List<UserPost>>> =
        if (repository != null) {
            repository.observePosts(currentUserId)
                .toUiStateFlow("ZyloPostsVM", "Failed to load posts")
        } else {
            _guestPosts
                .map<List<UserPost>, ZyloUiState<List<UserPost>>> { ZyloUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, ZyloUiState.Success(_guestPosts.value))
        }

    val savedItemsState: StateFlow<ZyloUiState<List<SavedItem>>> =
        if (repository != null) {
            repository.observeSavedItems(currentUserId)
                .toUiStateFlow("ZyloSavedVM", "Failed to load saved items")
        } else {
            _guestSaved
                .map<List<SavedItem>, ZyloUiState<List<SavedItem>>> { ZyloUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, ZyloUiState.Success(_guestSaved.value))
        }

    val vaultItemsState: StateFlow<ZyloUiState<List<VaultItem>>> =
        if (repository != null) {
            repository.observeVaultItems(currentUserId)
                .toUiStateFlow("ZyloVaultVM", "Failed to load vault items")
        } else {
            _guestVault
                .map<List<VaultItem>, ZyloUiState<List<VaultItem>>> { ZyloUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, ZyloUiState.Success(_guestVault.value))
        }

    val highlightsState: StateFlow<ZyloUiState<List<StoryHighlight>>> =
        if (repository != null) {
            repository.observeHighlights(currentUserId)
                .toUiStateFlow("ZyloHighlightsVM", "Failed to load highlights")
        } else {
            _guestHighlights
                .map<List<StoryHighlight>, ZyloUiState<List<StoryHighlight>>> { ZyloUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, ZyloUiState.Success(_guestHighlights.value))
        }

    val conversationsState: StateFlow<ZyloUiState<List<ChatThread>>> =
        if (repository != null) {
            repository.observeConversations(currentUserId)
                .toUiStateFlow("ZyloChatsVM", "Failed to load conversations")
        } else {
            _guestConversations
                .map<List<ChatThread>, ZyloUiState<List<ChatThread>>> { ZyloUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, ZyloUiState.Success(_guestConversations.value))
        }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeMessagesState: StateFlow<ZyloUiState<List<ChatMessage>>> =
        if (repository != null) {
            _activeChatId.flatMapLatest { chatId ->
                if (chatId.isNullOrBlank()) flowOf(emptyList())
                else repository.observeMessages(currentUserId, chatId)
            }.toUiStateFlow("ZyloMsgsVM", "Failed to load messages")
        } else {
            _activeChatId.flatMapLatest { chatId ->
                if (chatId.isNullOrBlank()) flowOf(emptyList())
                else _guestMessagesMap.map { it[chatId].orEmpty() }
            }.toUiStateFlow("ZyloMsgsVM", "Failed to load messages")
        }

    init {
        if (repository != null) {
            viewModelScope.launch {
                val res = repository.ensureUserInitialized(initialDisplayName)
                if (res.isFailure) {
                    _snackbarMessage.value = res.exceptionOrNull()?.message ?: "Profile initialization failed"
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (_padhaiRunning.value && _padhaiSecondsLeft.value > 0) {
                    _padhaiSecondsLeft.value -= 1
                    if (_padhaiSecondsLeft.value == 0) {
                        _padhaiRunning.value = false
                        addCoins(50L)
                        _snackbarMessage.value = "Padhai focus session complete! +50 ZYLO Coins"
                    }
                }
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectTab(tab: BottomTab) {
        _selectedTab.value = tab
        _activeOverlay.value = ZyloOverlay.NONE
    }

    fun openOverlay(overlay: ZyloOverlay) {
        _activeOverlay.value = overlay
    }

    fun closeOverlay() {
        _activeOverlay.value = ZyloOverlay.NONE
        _activeChatId.value = null
        _remixSourcePost.value = null
    }

    fun setHomeFeedFilter(filter: String) {
        _homeFeedFilter.value = filter
    }

    fun selectHashtagFilter(tag: String?) {
        _selectedHashtag.value = tag
        if (tag != null) {
            _selectedTab.value = BottomTab.SEARCH
            _activeOverlay.value = ZyloOverlay.NONE
        }
    }

    fun openStory(story: StoryUi) {
        _activeStory.value = story
    }

    fun closeStory() {
        _activeStory.value = null
    }

    fun openChatThread(chatId: String?) {
        _activeChatId.value = chatId
        _activeOverlay.value = ZyloOverlay.CHATS
    }

    fun toggleOfflineChatSimulation(enabled: Boolean) {
        _offlineChatSimulation.value = enabled
        _snackbarMessage.value = if (enabled) {
            "Bina Internet Chat enabled: messages queue locally"
        } else {
            "Online mode restored"
        }
    }

    fun startCall(contactName: String, isVideo: Boolean) {
        _activeCallName.value = contactName
        _activeOverlay.value = if (isVideo) ZyloOverlay.VIDEO_CALL else ZyloOverlay.VOICE_CALL
    }

    fun toggleLike(item: FeedItemUi) {
        val current = _likedIds.value
        val nowLiked = item.id !in current
        _likedIds.value = if (nowLiked) current + item.id else current - item.id
        if (item.isUserCreated) {
            val delta = if (nowLiked) 1L else -1L
            val newCount = (item.likesCount + delta).coerceAtLeast(0L)
            if (repository != null) {
                viewModelScope.launch {
                    repository.updatePostFlags(item.id, mapOf("likesCount" to newCount))
                }
            } else {
                _guestPosts.value = _guestPosts.value.map {
                    if (it.id == item.id) it.copy(likesCount = newCount) else it
                }
            }
        }
    }

    fun addComment(item: FeedItemUi, text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        val profile = (profileState.value as? ZyloUiState.Success)?.data
        val authorHandle = profile?.username ?: "you"
        val isRestricted = authorHandle in (profile?.restrictedUsers ?: emptyList())
        val currentList = _sampleComments.value[item.id].orEmpty()
        _sampleComments.value = _sampleComments.value + (
            item.id to (currentList + CommentUi(
                id = "c_${System.currentTimeMillis()}",
                authorHandle = authorHandle,
                text = clean,
                isRestrictedVisibleOnly = isRestricted
            ))
        )
        if (item.isUserCreated) {
            val totalCount = (item.comments.size + currentList.size + 1).toLong()
            if (repository != null) {
                viewModelScope.launch {
                    repository.updatePostFlags(item.id, mapOf("commentsCount" to totalCount))
                }
            } else {
                _guestPosts.value = _guestPosts.value.map {
                    if (it.id == item.id) it.copy(commentsCount = totalCount) else it
                }
            }
        }
    }

    fun toggleFollow(handle: String) {
        val clean = handle.trim()
        if (clean.isBlank()) return
        val current = _followedHandles.value
        val added = clean !in current
        _followedHandles.value = if (added) current + clean else current - clean
        _snackbarMessage.value = if (added) "Following @$clean" else "Unfollowed @$clean"
    }

    fun toggleRepost(item: FeedItemUi) {
        val current = _repostedIds.value
        val added = item.id !in current
        _repostedIds.value = if (added) current + item.id else current - item.id
        if (item.isUserCreated) {
            if (repository != null) {
                viewModelScope.launch {
                    repository.updatePostFlags(item.id, mapOf("reposted" to added))
                }
            } else {
                _guestPosts.value = _guestPosts.value.map {
                    if (it.id == item.id) it.copy(reposted = added) else it
                }
            }
        }
        _snackbarMessage.value = if (added) "Reposted to your profile" else "Removed repost"
    }

    fun savePost(item: FeedItemUi) {
        val collection = if (item.mediaType.contains("reel")) "Reels" else "Purple Picks"
        val title = item.caption.ifBlank { "ZYLO ${item.mediaType}" }
        if (repository == null) {
            if (_guestSaved.value.none { it.postId == item.id }) {
                _guestSaved.value = listOf(
                    SavedItem(
                        id = "saved_${System.currentTimeMillis()}",
                        userId = "guest",
                        postId = item.id,
                        title = title,
                        authorHandle = item.authorHandle,
                        collectionName = collection
                    )
                ) + _guestSaved.value
            }
            _snackbarMessage.value = "Saved to Collections"
            return
        }
        viewModelScope.launch {
            val res = repository.saveItem(
                postId = item.id,
                title = title,
                authorHandle = item.authorHandle,
                collectionName = collection
            )
            _snackbarMessage.value = if (res.isSuccess) "Saved to Collections" else (res.exceptionOrNull()?.message ?: "Save failed")
        }
    }

    fun togglePinPost(post: UserPost) {
        val next = !post.pinned
        if (repository == null) {
            _guestPosts.value = _guestPosts.value.map {
                if (it.id == post.id) it.copy(pinned = next) else it
            }
            _snackbarMessage.value = if (next) "Post pinned to top of Profile" else "Post unpinned"
            return
        }
        viewModelScope.launch {
            val res = repository.updatePostFlags(post.id, mapOf("pinned" to next))
            if (res.isSuccess) {
                _snackbarMessage.value = if (next) "Post pinned to top of Profile" else "Post unpinned"
            }
        }
    }

    fun toggleArchivePost(post: UserPost) {
        val next = !post.archived
        if (repository == null) {
            _guestPosts.value = _guestPosts.value.map {
                if (it.id == post.id) it.copy(archived = next) else it
            }
            _snackbarMessage.value = if (next) "Moved to Archive" else "Restored from Archive"
            return
        }
        viewModelScope.launch {
            val res = repository.updatePostFlags(post.id, mapOf("archived" to next))
            if (res.isSuccess) {
                _snackbarMessage.value = if (next) "Moved to Archive" else "Restored from Archive"
            }
        }
    }

    fun publishPost(
        caption: String,
        mediaType: String,
        mediaUri: String?,
        filterName: String?,
        musicTitle: String?,
        collabPartner: String?,
        productTag: String?,
        stickerLabel: String?,
        addYoursPrompt: String?,
        hashtagsRaw: String,
        trialReel: Boolean
    ) {
        val profile = (profileState.value as? ZyloUiState.Success)?.data
        val tags = hashtagsRaw.split(" ", ",")
            .map { it.trim().removePrefix("#") }
            .filter { it.isNotBlank() }
            .take(15)
        val safeCaption = caption.ifBlank { "Fresh drop on ZYLO ✨" }
        if (repository == null) {
            val newPost = UserPost(
                id = "guest_post_${System.currentTimeMillis()}",
                userId = "guest",
                authorName = profile?.displayName ?: initialDisplayName,
                authorHandle = profile?.username ?: "zylo_guest",
                caption = safeCaption,
                mediaType = mediaType,
                mediaUri = mediaUri,
                filterName = filterName,
                musicTitle = musicTitle,
                collabPartner = collabPartner,
                productTag = productTag,
                stickerLabel = stickerLabel,
                addYoursPrompt = addYoursPrompt,
                hashtags = tags,
                trialReel = trialReel
            )
            _guestPosts.value = listOf(newPost) + _guestPosts.value
            _snackbarMessage.value = if (trialReel) "Trial Reel shared to non-followers!" else "Posted on ZYLO!"
            closeOverlay()
            return
        }
        viewModelScope.launch {
            val res = repository.createPost(
                authorName = profile?.displayName ?: initialDisplayName,
                authorHandle = profile?.username ?: "zylo_user",
                caption = safeCaption,
                mediaType = mediaType,
                mediaUri = mediaUri,
                filterName = filterName,
                musicTitle = musicTitle,
                collabPartner = collabPartner,
                productTag = productTag,
                stickerLabel = stickerLabel,
                addYoursPrompt = addYoursPrompt,
                hashtags = tags,
                trialReel = trialReel
            )
            if (res.isSuccess) {
                _snackbarMessage.value = if (trialReel) "Trial Reel shared to non-followers!" else "Posted on ZYLO!"
                closeOverlay()
            } else {
                _snackbarMessage.value = res.exceptionOrNull()?.message ?: "Could not publish post"
            }
        }
    }

    fun startRemix(item: FeedItemUi) {
        _remixSourcePost.value = item
        _activeOverlay.value = ZyloOverlay.CREATE_STUDIO
    }

    fun publishStory(
        title: String,
        storyText: String,
        sticker: String?,
        music: String?,
        closeFriendsOnly: Boolean,
        addYoursPrompt: String?
    ) {
        if (repository == null) {
            val newHighlight = StoryHighlight(
                id = "guest_hl_${System.currentTimeMillis()}",
                userId = "guest",
                title = title.ifBlank { "Story" },
                storyText = storyText.ifBlank { "Purple mood 💜" },
                sticker = sticker,
                music = music,
                closeFriendsOnly = closeFriendsOnly,
                addYoursPrompt = addYoursPrompt
            )
            _guestHighlights.value = listOf(newHighlight) + _guestHighlights.value
            _snackbarMessage.value = if (closeFriendsOnly) "Shared to Close Friends Story & Highlights!" else "Story & Highlight added!"
            closeOverlay()
            return
        }
        viewModelScope.launch {
            val res = repository.addStoryHighlight(
                title = title.ifBlank { "Story" },
                storyText = storyText.ifBlank { "Purple mood 💜" },
                sticker = sticker,
                music = music,
                closeFriendsOnly = closeFriendsOnly,
                addYoursPrompt = addYoursPrompt
            )
            if (res.isSuccess) {
                _snackbarMessage.value = if (closeFriendsOnly) "Shared to Close Friends Story & Highlights!" else "Story & Highlight added!"
                closeOverlay()
            } else {
                _snackbarMessage.value = res.exceptionOrNull()?.message ?: "Failed to post story"
            }
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        statusText: String,
        noteText: String
    ) {
        val cleanName = displayName.trim().take(50)
        val cleanHandle = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "_").take(30)
        if (cleanHandle.length < 2 || cleanName.isBlank()) {
            _snackbarMessage.value = "Username must be at least 2 characters"
            return
        }
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(
                displayName = cleanName,
                username = cleanHandle,
                bio = bio.trim().take(200),
                statusText = statusText.trim().take(80),
                noteText = noteText.trim().take(60)
            )
            _snackbarMessage.value = "Profile updated"
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                mapOf(
                    "displayName" to cleanName,
                    "username" to cleanHandle,
                    "bio" to bio.trim().take(200),
                    "statusText" to statusText.trim().take(80),
                    "noteText" to noteText.trim().take(60)
                )
            )
            _snackbarMessage.value = if (res.isSuccess) "Profile updated" else (res.exceptionOrNull()?.message ?: "Update failed")
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun updateProfileFlag(key: String, value: Any) {
        if (repository == null) {
            val cur = _guestProfile.value
            _guestProfile.value = when (key) {
                "accountMode" -> cur.copy(accountMode = value as? String ?: cur.accountMode)
                "darkMode" -> cur.copy(darkMode = value as? Boolean ?: cur.darkMode)
                "padhaiMode" -> cur.copy(padhaiMode = value as? Boolean ?: cur.padhaiMode)
                "kidsMode" -> cur.copy(kidsMode = value as? Boolean ?: cur.kidsMode)
                "mummyPapaMode" -> cur.copy(mummyPapaMode = value as? Boolean ?: cur.mummyPapaMode)
                "privateAccount" -> cur.copy(privateAccount = value as? Boolean ?: cur.privateAccount)
                "activityStatus" -> cur.copy(activityStatus = value as? Boolean ?: cur.activityStatus)
                "storySharing" -> cur.copy(storySharing = value as? Boolean ?: cur.storySharing)
                "zyloCoins" -> cur.copy(zyloCoins = (value as? Number)?.toLong() ?: cur.zyloCoins)
                "closeFriends" -> cur.copy(closeFriends = value as? List<String> ?: cur.closeFriends)
                "restrictedUsers" -> cur.copy(restrictedUsers = value as? List<String> ?: cur.restrictedUsers)
                "blockedUsers" -> cur.copy(blockedUsers = value as? List<String> ?: cur.blockedUsers)
                "mutedUsers" -> cur.copy(mutedUsers = value as? List<String> ?: cur.mutedUsers)
                "noteText" -> cur.copy(noteText = value as? String ?: cur.noteText)
                "vaultPin" -> cur.copy(vaultPin = value as? String ?: cur.vaultPin)
                "parentPin" -> cur.copy(parentPin = value as? String ?: cur.parentPin)
                else -> cur
            }
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(mapOf(key to value))
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.message ?: "Failed to update setting"
            }
        }
    }

    fun updateNoteQuick(note: String) {
        val clean = note.trim().take(60)
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(noteText = clean)
            _snackbarMessage.value = "Note updated for 24h"
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(mapOf("noteText" to clean))
            if (res.isSuccess) _snackbarMessage.value = "Note updated for 24h"
        }
    }

    fun toggleUserInList(listKey: String, handle: String) {
        val profile = (profileState.value as? ZyloUiState.Success)?.data ?: return
        val currentList = when (listKey) {
            "closeFriends" -> profile.closeFriends
            "restrictedUsers" -> profile.restrictedUsers
            "blockedUsers" -> profile.blockedUsers
            "mutedUsers" -> profile.mutedUsers
            else -> emptyList()
        }
        val clean = handle.trim().removePrefix("@").take(60)
        if (clean.isBlank()) return
        val updated = if (clean in currentList) currentList - clean else (currentList + clean).take(50)
        updateProfileFlag(listKey, updated)
    }

    fun switchAccountMode(mode: String) {
        updateProfileFlag("accountMode", mode)
        _snackbarMessage.value = "Switched to ${mode.replaceFirstChar { it.uppercase() }} account"
    }

    fun togglePadhaiTimer() {
        _padhaiRunning.value = !_padhaiRunning.value
    }

    fun resetPadhaiTimer(minutes: Int = 25) {
        _padhaiRunning.value = false
        _padhaiSecondsLeft.value = minutes * 60
    }

    fun addCoins(delta: Long) {
        val currentCoins = (profileState.value as? ZyloUiState.Success)?.data?.zyloCoins ?: 250L
        val next = (currentCoins + delta).coerceIn(0L, 1_000_000L)
        updateProfileFlag("zyloCoins", next)
    }

    fun addVaultSecret(title: String, body: String, category: String) {
        if (repository == null) {
            val newItem = VaultItem(
                id = "vault_${System.currentTimeMillis()}",
                userId = "guest",
                title = title.trim().ifBlank { "Secret Note" },
                secretBody = body.trim(),
                category = category
            )
            _guestVault.value = listOf(newItem) + _guestVault.value
            _snackbarMessage.value = "Saved inside Secret Vault"
            return
        }
        viewModelScope.launch {
            val res = repository.addVaultItem(title, body, category)
            _snackbarMessage.value = if (res.isSuccess) "Saved inside Secret Vault" else "Failed to save secret"
        }
    }

    fun deleteVaultSecret(id: String) {
        if (repository == null) {
            _guestVault.value = _guestVault.value.filterNot { it.id == id }
            return
        }
        viewModelScope.launch {
            repository.deleteVaultItem(id)
        }
    }

    fun createChat(title: String, handle: String, threadType: String) {
        if (repository == null) {
            val id = "chat_${System.currentTimeMillis()}"
            val newThread = ChatThread(
                id = id,
                userId = "guest",
                title = title.trim().take(60).ifBlank { "New Chat" },
                handle = handle.trim().take(40).ifBlank { "zylo_friend" },
                threadType = threadType,
                lastMessage = "Started a new $threadType",
                memberCount = if (threadType == "group") 4L else if (threadType == "channel") 120L else 2L
            )
            _guestConversations.value = listOf(newThread) + _guestConversations.value
            _activeChatId.value = id
            return
        }
        viewModelScope.launch {
            val res = repository.createConversation(title, handle, threadType)
            if (res.isSuccess) {
                _activeChatId.value = res.getOrNull()
            }
        }
    }

    fun sendChatMessage(chatId: String, body: String, mediaUri: String? = null) {
        val profile = (profileState.value as? ZyloUiState.Success)?.data
        val isOffline = _offlineChatSimulation.value
        if (repository == null) {
            val cleanBody = body.trim().take(1000).ifBlank { "📷 Photo" }
            val msg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                userId = "guest",
                chatId = chatId,
                senderName = profile?.displayName ?: "Guest User",
                body = cleanBody,
                mediaUri = mediaUri,
                fromSelf = true,
                offlinePending = isOffline
            )
            val currentMsgs = _guestMessagesMap.value[chatId].orEmpty()
            _guestMessagesMap.value = _guestMessagesMap.value + (chatId to (currentMsgs + msg))
            _guestConversations.value = _guestConversations.value.map { thread ->
                if (thread.id == chatId) {
                    thread.copy(
                        lastMessage = cleanBody,
                        offlineQueueCount = if (isOffline) thread.offlineQueueCount + 1L else 0L
                    )
                } else thread
            }
            return
        }
        viewModelScope.launch {
            val res = repository.sendMessage(
                chatId = chatId,
                senderName = profile?.displayName ?: "You",
                body = body,
                mediaUri = mediaUri,
                offlinePending = isOffline
            )
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.message ?: "Message failed"
            }
        }
    }

    fun syncOfflineChat(chatId: String, messages: List<ChatMessage>) {
        val pendingIds = messages.filter { it.offlinePending }.map { it.id }.filter { it.isNotBlank() }
        if (pendingIds.isEmpty()) return
        if (repository == null) {
            val currentMsgs = _guestMessagesMap.value[chatId].orEmpty()
            _guestMessagesMap.value = _guestMessagesMap.value + (
                chatId to currentMsgs.map { if (it.id in pendingIds) it.copy(offlinePending = false) else it }
            )
            _guestConversations.value = _guestConversations.value.map { thread ->
                if (thread.id == chatId) thread.copy(offlineQueueCount = 0L) else thread
            }
            _offlineChatSimulation.value = false
            _snackbarMessage.value = "Synced ${pendingIds.size} offline messages!"
            return
        }
        viewModelScope.launch {
            val res = repository.syncOfflineMessages(chatId, pendingIds)
            if (res.isSuccess) {
                _offlineChatSimulation.value = false
                _snackbarMessage.value = "Synced ${pendingIds.size} offline messages!"
            }
        }
    }

    fun markNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(unread = false) }
    }

    fun sendAiMessage(persona: AiPersona, prompt: String) {
        val clean = prompt.trim()
        if (clean.isBlank() || _aiLoadingPersona.value != null) return
        _aiError.value = null
        val userBubble = AiChatBubble(
            id = "u_${System.currentTimeMillis()}",
            text = clean,
            fromUser = true,
            persona = persona
        )
        val flow = if (persona == AiPersona.AI_DOST) _aiDostMessages else _metaAiMessages
        val historyBefore = flow.value
        flow.value = historyBefore + userBubble
        _aiLoadingPersona.value = persona
        _aiStreamingText.value = ""

        viewModelScope.launch {
            val result = aiRepository.streamReply(
                persona = persona,
                history = historyBefore,
                userPrompt = clean,
                onChunk = { partial -> _aiStreamingText.value = partial }
            )
            _aiLoadingPersona.value = null
            _aiStreamingText.value = null
            result.onSuccess { reply ->
                flow.value = flow.value + AiChatBubble(
                    id = "ai_${System.currentTimeMillis()}",
                    text = reply,
                    fromUser = false,
                    persona = persona
                )
            }.onFailure { err ->
                _aiError.value = err.localizedMessage ?: "AI request failed"
            }
        }
    }

    fun executeVoiceCommand(rawCommand: String): String {
        val cmd = rawCommand.lowercase().trim()
        return when {
            "reel" in cmd -> {
                selectTab(BottomTab.REELS)
                "Opening Reels"
            }
            "search" in cmd || "explore" in cmd -> {
                selectTab(BottomTab.SEARCH)
                "Opening Explore & Search"
            }
            "profile" in cmd || "account" in cmd -> {
                selectTab(BottomTab.PROFILE)
                "Opening your Profile"
            }
            "home" in cmd || "feed" in cmd -> {
                selectTab(BottomTab.HOME)
                "Back to Home Feed"
            }
            "dost" in cmd -> {
                openOverlay(ZyloOverlay.AI_DOST)
                "Opening AI Dost"
            }
            "meta" in cmd || "ai" in cmd -> {
                openOverlay(ZyloOverlay.META_AI)
                "Opening Meta AI"
            }
            "chat" in cmd || "dm" in cmd || "message" in cmd -> {
                openOverlay(ZyloOverlay.CHATS)
                "Opening Chats & DMs"
            }
            "tv" in cmd -> {
                openOverlay(ZyloOverlay.ZYLO_TV)
                "Opening ZYLO TV"
            }
            "live" in cmd -> {
                openOverlay(ZyloOverlay.LIVE_STREAM)
                "Opening Live Studio"
            }
            "camera" in cmd || "filter" in cmd -> {
                openOverlay(ZyloOverlay.CAMERA_FILTER)
                "Opening Filter Camera"
            }
            "padhai" in cmd || "study" in cmd -> {
                val cur = (profileState.value as? ZyloUiState.Success)?.data?.padhaiMode ?: false
                updateProfileFlag("padhaiMode", !cur)
                if (!cur) "Padhai Mode turned ON" else "Padhai Mode turned OFF"
            }
            "dark" in cmd -> {
                val cur = (profileState.value as? ZyloUiState.Success)?.data?.darkMode ?: false
                updateProfileFlag("darkMode", !cur)
                if (!cur) "Dark Mode enabled" else "Light Purple Mode enabled"
            }
            "vault" in cmd || "secret" in cmd -> {
                openOverlay(ZyloOverlay.SECRET_VAULT)
                "Opening Secret Vault"
            }
            "game" in cmd || "coin" in cmd || "paisa" in cmd || "paise" in cmd -> {
                openOverlay(ZyloOverlay.COIN_GAME)
                "Opening ZYLO Coin Arena"
            }
            else -> {
                _snackbarMessage.value = "Voice command heard: \"$rawCommand\""
                "Executed: $rawCommand"
            }
        }
    }

    fun buildMergedFeed(
        profile: UserProfile?,
        userPosts: List<UserPost>
    ): List<FeedItemUi> {
        val blocked = profile?.blockedUsers.orEmpty().toSet()
        val muted = profile?.mutedUsers.orEmpty().toSet()
        val closeFriends = profile?.closeFriends.orEmpty().toSet()
        val isKids = profile?.kidsMode == true

        val userFeedItems = userPosts.filter { !it.archived }.map { post ->
            FeedItemUi(
                id = post.id,
                authorName = post.authorName,
                authorHandle = post.authorHandle,
                isFriend = true,
                isCloseFriend = true,
                isKidsSafe = true,
                mediaType = post.mediaType,
                imageRes = when (post.mediaType) {
                    "video", "reel", "trial_reel" -> R.drawable.img_feed_studio
                    "remix" -> R.drawable.img_zylo_tv_banner
                    else -> R.drawable.img_feed_rooftop
                },
                localUri = post.mediaUri,
                filterName = post.filterName,
                caption = post.caption,
                hashtags = post.hashtags,
                musicTitle = post.musicTitle,
                collabPartner = post.collabPartner,
                productTag = post.productTag,
                productPrice = if (post.productTag != null) "₹999" else null,
                stickerLabel = post.stickerLabel,
                addYoursPrompt = post.addYoursPrompt,
                likesCount = post.likesCount,
                comments = _sampleComments.value[post.id].orEmpty(),
                isLiked = post.id in _likedIds.value,
                isSaved = false,
                isFollowed = true,
                isReposted = post.reposted || (post.id in _repostedIds.value),
                isPinned = post.pinned,
                isArchived = post.archived,
                isTrialReel = post.trialReel,
                isUserCreated = true
            )
        }

        val curatedItems = ZyloSampleCatalog.sampleFeed.map { item ->
            val extraComments = _sampleComments.value[item.id].orEmpty()
            item.copy(
                isCloseFriend = item.isCloseFriend || (item.authorHandle in closeFriends),
                isLiked = item.id in _likedIds.value,
                likesCount = item.likesCount + if (item.id in _likedIds.value) 1 else 0,
                isFollowed = item.authorHandle in _followedHandles.value,
                isReposted = item.id in _repostedIds.value,
                comments = item.comments + extraComments
            )
        }

        return (userFeedItems + curatedItems).filter { item ->
            item.authorHandle !in blocked &&
                item.authorHandle !in muted &&
                (!isKids || item.isKidsSafe)
        }
    }
}
