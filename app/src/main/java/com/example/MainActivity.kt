package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.ZyloAuthScreen
import com.example.auth.signOutUser
import com.example.data.AiPersona
import com.example.data.AiRepository
import com.example.data.UserProfile
import com.example.data.ZyloRepository
import com.example.firebase.configureAppCheck
import com.example.ui.BottomTab
import com.example.ui.ZyloOverlay
import com.example.ui.ZyloUiState
import com.example.ui.ZyloViewModel
import com.example.ui.components.ZyloTopAppBar
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.ChatsHubScreen
import com.example.ui.screens.CoinGameScreen
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.FilterCameraScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.LiveBroadcastScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrivacySafetyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QrCodeScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SearchExploreScreen
import com.example.ui.screens.SecretVaultScreen
import com.example.ui.screens.StoryViewerOverlay
import com.example.ui.screens.VoiceCommandScreen
import com.example.ui.screens.ZyloCallOverlayScreen
import com.example.ui.screens.ZyloTvScreen
import com.example.ui.theme.ZyloTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ZyloRootApp()
        }
    }
}

@Composable
fun ZyloRootApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isGuestMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null && !isGuestMode) {
        ZyloTheme(darkTheme = false) {
            ZyloAuthScreen(
                onAuthSuccess = {
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onContinueAsGuest = {
                    isGuestMode = true
                }
            )
        }
    } else if (user == null && isGuestMode) {
        key("guest") {
            val vm: ZyloViewModel = viewModel(
                key = "guest",
                factory = viewModelFactory {
                    initializer {
                        ZyloViewModel(
                            repository = null,
                            aiRepository = AiRepository(),
                            currentUserId = "guest",
                            initialDisplayName = "Guest User"
                        )
                    }
                }
            )
            ZyloAuthenticatedShell(
                viewModel = vm,
                isGuestMode = true,
                onExitGuestMode = { isGuestMode = false }
            )
        }
    } else {
        val uid = checkNotNull(user).uid
        val displayName = user.displayName ?: "Zylo Creator"
        key(uid) {
            val vm: ZyloViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        ZyloViewModel(
                            repository = ZyloRepository(db),
                            aiRepository = AiRepository(),
                            currentUserId = uid,
                            initialDisplayName = displayName
                        )
                    }
                }
            )
            ZyloAuthenticatedShell(
                viewModel = vm,
                isGuestMode = false,
                onExitGuestMode = {}
            )
        }
    }
}

@Composable
private fun ZyloAuthenticatedShell(
    viewModel: ZyloViewModel,
    isGuestMode: Boolean,
    onExitGuestMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val postsState by viewModel.userPostsState.collectAsStateWithLifecycle()
    val savedState by viewModel.savedItemsState.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultItemsState.collectAsStateWithLifecycle()
    val highlightsState by viewModel.highlightsState.collectAsStateWithLifecycle()
    val chatsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeOverlay by viewModel.activeOverlay.collectAsStateWithLifecycle()
    val homeFilter by viewModel.homeFeedFilter.collectAsStateWithLifecycle()
    val activeChatId by viewModel.activeChatId.collectAsStateWithLifecycle()
    val offlineSim by viewModel.offlineChatSimulation.collectAsStateWithLifecycle()
    val activeCallName by viewModel.activeCallName.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val activeStory by viewModel.activeStory.collectAsStateWithLifecycle()
    val remixSource by viewModel.remixSourcePost.collectAsStateWithLifecycle()
    val selectedHashtag by viewModel.selectedHashtag.collectAsStateWithLifecycle()
    val padhaiSeconds by viewModel.padhaiSecondsLeft.collectAsStateWithLifecycle()
    val padhaiRunning by viewModel.padhaiRunning.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val aiDostMsgs by viewModel.aiDostMessages.collectAsStateWithLifecycle()
    val metaAiMsgs by viewModel.metaAiMessages.collectAsStateWithLifecycle()
    val aiStreaming by viewModel.aiStreamingText.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoadingPersona.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()

    val profile: UserProfile? = (profileState as? ZyloUiState.Success)?.data
    val userPosts = (postsState as? ZyloUiState.Success)?.data.orEmpty()
    val savedItems = (savedState as? ZyloUiState.Success)?.data.orEmpty()
    val vaultItems = (vaultState as? ZyloUiState.Success)?.data.orEmpty()
    val highlights = (highlightsState as? ZyloUiState.Success)?.data.orEmpty()
    val conversations = (chatsState as? ZyloUiState.Success)?.data.orEmpty()
    val activeMessages = (messagesState as? ZyloUiState.Success)?.data.orEmpty()

    // Collect reactive state for liked/followed/reposted/comments to ensure recomposition
    val likedIds by viewModel.likedIds.collectAsStateWithLifecycle()
    val followedHandles by viewModel.followedHandles.collectAsStateWithLifecycle()
    val repostedIds by viewModel.repostedIds.collectAsStateWithLifecycle()
    val sampleComments by viewModel.sampleComments.collectAsStateWithLifecycle()

    val feedItems = remember(profile, userPosts, likedIds, followedHandles, repostedIds, sampleComments) {
        viewModel.buildMergedFeed(profile, userPosts)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val isDark = profile?.darkMode == true

    ZyloTheme(darkTheme = isDark) {
        val unreadCount = notifications.count { it.unread }

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (selectedTab != BottomTab.REELS) {
                        ZyloTopAppBar(
                            unreadNotifications = unreadCount,
                            profile = profile,
                            onCreateClick = { viewModel.openOverlay(ZyloOverlay.CREATE_STUDIO) },
                            onVoiceClick = { viewModel.openOverlay(ZyloOverlay.VOICE_COMMAND) },
                            onNotificationsClick = { viewModel.openOverlay(ZyloOverlay.NOTIFICATIONS) },
                            onChatsClick = { viewModel.openOverlay(ZyloOverlay.CHATS) },
                            onAiDostClick = { viewModel.openOverlay(ZyloOverlay.AI_DOST) }
                        )
                    }
                },
                bottomBar = {
                    NavigationBar {
                        BottomTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            val icon = when (tab) {
                                BottomTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                BottomTab.SEARCH -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                                BottomTab.REELS -> if (selected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
                                BottomTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("bottom_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (profileState is ZyloUiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else if (profileState is ZyloUiState.Error) {
                        val errMsg = (profileState as ZyloUiState.Error).message
                        Text(
                            text = errMsg,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        when (selectedTab) {
                            BottomTab.HOME -> HomeFeedScreen(
                                profile = profile,
                                userPosts = userPosts,
                                userHighlights = highlights,
                                feedItems = feedItems,
                                selectedFilter = homeFilter,
                                onFilterSelected = viewModel::setHomeFeedFilter,
                                onAddStoryClick = { viewModel.openOverlay(ZyloOverlay.CREATE_STUDIO) },
                                onStoryClick = viewModel::openStory,
                                onOpenOverlay = viewModel::openOverlay,
                                onLike = viewModel::toggleLike,
                                onComment = viewModel::addComment,
                                onFollow = viewModel::toggleFollow,
                                onSave = viewModel::savePost,
                                onRepost = viewModel::toggleRepost,
                                onRemix = viewModel::startRemix,
                                onHashtagClick = viewModel::selectHashtagFilter,
                                onPinPost = viewModel::togglePinPost,
                                onArchivePost = viewModel::toggleArchivePost,
                                onRestrictUser = { viewModel.toggleUserInList("restrictedUsers", it) },
                                onBlockUser = { viewModel.toggleUserInList("blockedUsers", it) },
                                onMuteUser = { viewModel.toggleUserInList("mutedUsers", it) }
                            )
                            BottomTab.SEARCH -> SearchExploreScreen(
                                feedItems = feedItems,
                                activeHashtag = selectedHashtag,
                                onHashtagSelected = viewModel::selectHashtagFilter,
                                onOpenOverlay = viewModel::openOverlay,
                                onFollow = viewModel::toggleFollow,
                                onMetaAiPrompt = { prompt ->
                                    viewModel.sendAiMessage(AiPersona.META_AI, prompt)
                                }
                            )
                            BottomTab.REELS -> ReelsScreen(
                                reels = feedItems,
                                padhaiMode = profile?.padhaiMode == true,
                                onLike = viewModel::toggleLike,
                                onFollow = viewModel::toggleFollow,
                                onSave = viewModel::savePost,
                                onRemix = viewModel::startRemix,
                                onOpenCamera = { viewModel.openOverlay(ZyloOverlay.CAMERA_FILTER) },
                                onOpenOverlay = viewModel::openOverlay
                            )
                            BottomTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                userPosts = userPosts,
                                savedItems = savedItems,
                                highlights = highlights,
                                padhaiSecondsLeft = padhaiSeconds,
                                padhaiRunning = padhaiRunning,
                                onTogglePadhaiTimer = viewModel::togglePadhaiTimer,
                                onResetPadhaiTimer = { viewModel.resetPadhaiTimer(25) },
                                onEditProfile = viewModel::updateProfile,
                                onUpdateFlag = viewModel::updateProfileFlag,
                                onSwitchAccount = viewModel::switchAccountMode,
                                onPinPost = viewModel::togglePinPost,
                                onArchivePost = viewModel::toggleArchivePost,
                                onOpenOverlay = viewModel::openOverlay,
                                onSignOut = {
                                    if (isGuestMode) {
                                        onExitGuestMode()
                                    } else {
                                        signOutUser(credentialManager, scope)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Full-screen Overlay Destinations
            when (activeOverlay) {
                ZyloOverlay.NONE -> Unit
                ZyloOverlay.CHATS -> ChatsHubScreen(
                    profile = profile,
                    conversations = conversations,
                    activeChatId = activeChatId,
                    activeMessages = activeMessages,
                    offlineMode = offlineSim,
                    onToggleOfflineMode = viewModel::toggleOfflineChatSimulation,
                    onSelectChat = viewModel::openChatThread,
                    onCreateChat = viewModel::createChat,
                    onSendMessage = viewModel::sendChatMessage,
                    onSyncOffline = viewModel::syncOfflineChat,
                    onUpdateNote = viewModel::updateNoteQuick,
                    onStartVoiceCall = { name -> viewModel.startCall(name, isVideo = false) },
                    onStartVideoCall = { name -> viewModel.startCall(name, isVideo = true) },
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.NOTIFICATIONS -> NotificationsScreen(
                    notifications = notifications,
                    onMarkAllRead = viewModel::markNotificationsRead,
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.AI_DOST -> AiAssistantScreen(
                    persona = AiPersona.AI_DOST,
                    messages = aiDostMsgs,
                    streamingText = if (aiLoading == AiPersona.AI_DOST) aiStreaming else null,
                    isLoading = aiLoading == AiPersona.AI_DOST,
                    errorMessage = aiError,
                    onSendPrompt = { viewModel.sendAiMessage(AiPersona.AI_DOST, it) },
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.META_AI -> AiAssistantScreen(
                    persona = AiPersona.META_AI,
                    messages = metaAiMsgs,
                    streamingText = if (aiLoading == AiPersona.META_AI) aiStreaming else null,
                    isLoading = aiLoading == AiPersona.META_AI,
                    errorMessage = aiError,
                    onSendPrompt = { viewModel.sendAiMessage(AiPersona.META_AI, it) },
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.CREATE_STUDIO -> CreateStudioScreen(
                    remixSource = remixSource,
                    onPublishPost = viewModel::publishPost,
                    onPublishStory = viewModel::publishStory,
                    onOpenCamera = { viewModel.openOverlay(ZyloOverlay.CAMERA_FILTER) },
                    onOpenLive = { viewModel.openOverlay(ZyloOverlay.LIVE_STREAM) },
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.CAMERA_FILTER -> FilterCameraScreen(
                    onSaveFilteredPhoto = { filter, uri ->
                        viewModel.publishPost(
                            caption = "Shot with $filter filter on ZYLO ✨",
                            mediaType = "photo",
                            mediaUri = uri,
                            filterName = filter,
                            musicTitle = null,
                            collabPartner = null,
                            productTag = null,
                            stickerLabel = "📷 $filter",
                            addYoursPrompt = null,
                            hashtagsRaw = "zylo filtercam",
                            trialReel = false
                        )
                    },
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.LIVE_STREAM -> LiveBroadcastScreen(onClose = viewModel::closeOverlay)
                ZyloOverlay.ZYLO_TV -> ZyloTvScreen(onClose = viewModel::closeOverlay)
                ZyloOverlay.COIN_GAME -> CoinGameScreen(
                    coins = profile?.zyloCoins ?: 250L,
                    onEarnCoins = viewModel::addCoins,
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.SECRET_VAULT -> SecretVaultScreen(
                    expectedPin = profile?.vaultPin ?: "1234",
                    vaultItems = vaultItems,
                    onAddVaultItem = viewModel::addVaultSecret,
                    onDeleteVaultItem = viewModel::deleteVaultSecret,
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.PRO_DASHBOARD -> CreatorDashboardScreen(
                    showInsightsFocus = false,
                    userPosts = userPosts,
                    coins = profile?.zyloCoins ?: 250L,
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.INSIGHTS -> CreatorDashboardScreen(
                    showInsightsFocus = true,
                    userPosts = userPosts,
                    coins = profile?.zyloCoins ?: 250L,
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.PRIVACY_SAFETY -> PrivacySafetyScreen(
                    profile = profile,
                    onUpdateFlag = viewModel::updateProfileFlag,
                    onToggleListUser = viewModel::toggleUserInList,
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.QR_CODE -> QrCodeScreen(
                    username = profile?.username ?: "zylo_user",
                    onClose = viewModel::closeOverlay
                )
                ZyloOverlay.VOICE_CALL -> ZyloCallOverlayScreen(
                    contactName = activeCallName,
                    isVideoCall = false,
                    onEndCall = viewModel::closeOverlay
                )
                ZyloOverlay.VIDEO_CALL -> ZyloCallOverlayScreen(
                    contactName = activeCallName,
                    isVideoCall = true,
                    onEndCall = viewModel::closeOverlay
                )
                ZyloOverlay.VOICE_COMMAND -> VoiceCommandScreen(
                    onExecuteCommand = viewModel::executeVoiceCommand,
                    onClose = viewModel::closeOverlay
                )
            }

            // Story Viewer Modal Overlay
            activeStory?.let { story ->
                StoryViewerOverlay(
                    story = story,
                    onAddYoursClick = {
                        viewModel.closeStory()
                        viewModel.openOverlay(ZyloOverlay.CREATE_STUDIO)
                    },
                    onClose = viewModel::closeStory
                )
            }
        }
    }
}
