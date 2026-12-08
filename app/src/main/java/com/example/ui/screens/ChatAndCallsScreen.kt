package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.UserProfile
import com.example.ui.theme.ZyloLiveCrimson
import com.example.ui.theme.ZyloOrchidDark
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsHubScreen(
    profile: UserProfile?,
    conversations: List<ChatThread>,
    activeChatId: String?,
    activeMessages: List<ChatMessage>,
    offlineMode: Boolean,
    onToggleOfflineMode: (Boolean) -> Unit,
    onSelectChat: (String?) -> Unit,
    onCreateChat: (String, String, String) -> Unit,
    onSendMessage: (String, String, String?) -> Unit,
    onSyncOffline: (String, List<ChatMessage>) -> Unit,
    onUpdateNote: (String) -> Unit,
    onStartVoiceCall: (String) -> Unit,
    onStartVideoCall: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler {
        if (activeChatId != null) onSelectChat(null) else onClose()
    }

    var filterType by remember { mutableStateOf("All") }
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }

    val activeThread = conversations.firstOrNull { it.id == activeChatId }

    if (activeThread != null) {
        ChatThreadScreen(
            thread = activeThread,
            messages = activeMessages,
            offlineMode = offlineMode,
            onToggleOfflineMode = onToggleOfflineMode,
            onSend = { text, uri -> onSendMessage(activeThread.id, text, uri) },
            onSync = { onSyncOffline(activeThread.id, activeMessages) },
            onVoiceCall = { onStartVoiceCall(activeThread.title) },
            onVideoCall = { onStartVideoCall(activeThread.title) },
            onBack = { onSelectChat(null) }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZYLO Chats & Channels") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showNewChatDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "New Chat, Group, or Channel")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bina Internet wala Chat Banner
            item(key = "offline_toggle") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Bina Internet wala Chat", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Queue messages offline & sync when back online",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Switch(checked = offlineMode, onCheckedChange = onToggleOfflineMode)
                    }
                }
            }

            // 33 Notes Row
            item(key = "notes_row") {
                Text("24h Notes", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { showNoteDialog = true }
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = profile?.noteText?.ifBlank { "Leave note..." } ?: "Leave note...",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Image(
                                painter = painterResource(id = R.drawable.img_ai_avatar),
                                contentDescription = "Your Note",
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Text("Your Note", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    items(listOf("aarav_fx" to "Rooftop at 6? 🌇", "meera_beats" to "New beat out 🎧", "zara_live" to "Going live soon 💜")) { (name, note) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
                            }
                            Text(name, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Filter Pills: All, DMs, Groups, Broadcast Channels, Offline
            item(key = "chat_filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All" to "All", "dm" to "DMs", "group" to "Groups", "channel" to "Channels", "offline" to "Offline")) { (key, label) ->
                        val selected = filterType == key
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { filterType = key }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            val visibleThreads = conversations.filter { filterType == "All" || it.threadType == filterType }
            items(visibleThreads, key = { it.id }) { thread ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChat(thread.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (thread.threadType) {
                                    "group" -> Icons.Filled.Group
                                    "channel" -> Icons.Filled.Podcasts
                                    "offline" -> Icons.Filled.WifiOff
                                    else -> Icons.Filled.Call
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(thread.title, style = MaterialTheme.typography.titleSmall)
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = thread.threadType.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(thread.lastMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        IconButton(onClick = { onStartVoiceCall(thread.title) }) {
                            Icon(Icons.Filled.Call, contentDescription = "Voice Call", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onStartVideoCall(thread.title) }) {
                            Icon(Icons.Filled.Videocam, contentDescription = "Video Call", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (showNewChatDialog) {
        var title by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("dm") }
        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            title = { Text("Create Chat / Group / Channel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Name") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("dm", "group", "channel", "offline").forEach { t ->
                            Surface(
                                color = if (type == t) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable { type = t }
                            ) {
                                Text(t.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (type == t) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onCreateChat(title, title.lowercase().replace(" ", "_"), type)
                        showNewChatDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showNoteDialog) {
        var note by remember { mutableStateOf(profile?.noteText ?: "") }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Share a 24h Note") },
            text = {
                OutlinedTextField(value = note, onValueChange = { note = it.take(60) }, label = { Text("What's on your mind?") })
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateNote(note)
                    showNoteDialog = false
                }) { Text("Share") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatThreadScreen(
    thread: ChatThread,
    messages: List<ChatMessage>,
    offlineMode: Boolean,
    onToggleOfflineMode: (Boolean) -> Unit,
    onSend: (String, String?) -> Unit,
    onSync: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    onBack: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { pickedPhotoUri = it.toString() }
    }

    val pendingCount = messages.count { it.offlinePending }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(thread.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (offlineMode) "Bina Internet Mode (Offline Queue)" else "${thread.threadType.uppercase()} • ${thread.memberCount} members",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Chats")
                    }
                },
                actions = {
                    if (pendingCount > 0) {
                        IconButton(onClick = onSync) {
                            Icon(Icons.Filled.Sync, contentDescription = "Sync offline messages", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    IconButton(onClick = onVoiceCall) {
                        Icon(Icons.Filled.Call, contentDescription = "Voice Call")
                    }
                    IconButton(onClick = onVideoCall) {
                        Icon(Icons.Filled.Videocam, contentDescription = "Video Call")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (pendingCount > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onSync)
                ) {
                    Text(
                        text = "$pendingCount message(s) queued offline • Tap to Sync Online",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.fromSelf) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.fromSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (!msg.mediaUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = msg.mediaUri,
                                        contentDescription = "Sent photo",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Text(
                                    text = msg.body,
                                    color = if (msg.fromSelf) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (msg.offlinePending) {
                                    Text(
                                        text = "Queued (Bina Internet)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFDE68A)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (pickedPhotoUri != null) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = pickedPhotoUri,
                        contentDescription = "Selected photo attachment",
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text("Photo attached", style = MaterialTheme.typography.labelSmall)
                    TextButton(onClick = { pickedPhotoUri = null }) { Text("Remove") }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Send Photo", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { onToggleOfflineMode(!offlineMode) }) {
                    Icon(
                        Icons.Filled.WifiOff,
                        contentDescription = "Toggle Offline Chat",
                        tint = if (offlineMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (offlineMode) "Queue offline message..." else "Message ${thread.title}...") },
                    modifier = Modifier.weight(1f).testTag("chat_message_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank() || pickedPhotoUri != null) {
                            onSend(draft.ifBlank { "📷 Sent a photo" }, pickedPhotoUri)
                            draft = ""
                            pickedPhotoUri = null
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Message", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun ZyloCallOverlayScreen(
    contactName: String,
    isVideoCall: Boolean,
    onEndCall: () -> Unit
) {
    BackHandler(onBack = onEndCall)
    var seconds by remember { mutableIntStateOf(0) }
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(isVideoCall) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            seconds += 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2E0B5E), Color(0xFF140726))
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isVideoCall) "ZYLO Video Call" else "ZYLO Voice Call",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFD8C6FF)
            )
            Image(
                painter = painterResource(id = if (isVideoCall) R.drawable.img_feed_rooftop else R.drawable.img_ai_avatar),
                contentDescription = contactName,
                modifier = Modifier
                    .size(if (isVideoCall) 180.dp else 130.dp)
                    .clip(if (isVideoCall) RoundedCornerShape(28.dp) else CircleShape),
                contentScale = ContentScale.Crop
            )
            Text(contactName, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(
                text = String.format("Connected • %02d:%02d", seconds / 60, seconds % 60),
                style = MaterialTheme.typography.bodyMedium,
                color = ZyloOrchidDark
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { muted = !muted },
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Icon(if (muted) Icons.Filled.MicOff else Icons.Filled.Mic, contentDescription = "Mute", tint = Color.White)
            }
            if (isVideoCall) {
                IconButton(
                    onClick = { speaker = !speaker },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch Camera", tint = Color.White)
                }
            } else {
                IconButton(
                    onClick = { speaker = !speaker },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = "Speaker", tint = if (speaker) ZyloOrchidDark else Color.White)
                }
            }
            IconButton(
                onClick = onEndCall,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ZyloLiveCrimson)
            ) {
                Icon(Icons.Filled.CallEnd, contentDescription = "End Call", tint = Color.White)
            }
        }
    }
}
