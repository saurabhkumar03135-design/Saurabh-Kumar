package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AiChatBubble
import com.example.data.AiPersona
import com.example.data.FeedItemUi
import com.example.data.ZyloSampleCatalog
import com.example.ui.components.ZyloFilteredMedia
import com.example.ui.theme.ZyloLiveCrimson
import com.example.ui.theme.ZyloOrchidDark
import com.example.ui.theme.ZyloStoryRingMid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    persona: AiPersona,
    messages: List<AiChatBubble>,
    streamingText: String?,
    isLoading: Boolean,
    errorMessage: String?,
    onSendPrompt: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var input by remember { mutableStateOf("") }

    val quickPrompts = if (persona == AiPersona.AI_DOST) {
        listOf("Aaj ka vibe kaisa rakhein?", "Study motivation do yaar", "Ek funny caption batao")
    } else {
        listOf("5 trending Reel ideas", "Purple aesthetic bio", "Best hashtags for sunset")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_avatar),
                            contentDescription = persona.title,
                            modifier = Modifier.size(34.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(persona.title, style = MaterialTheme.typography.titleMedium)
                            Text("Powered by Gemini", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { bubble ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (bubble.fromUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (bubble.fromUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Text(
                                text = bubble.text,
                                color = if (bubble.fromUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                if (!streamingText.isNullOrBlank()) {
                    item(key = "streaming") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Text(
                                text = streamingText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                if (isLoading && streamingText.isNullOrBlank()) {
                    item(key = "loading") {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("${persona.title} is thinking...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (!errorMessage.isNullOrBlank()) {
                    item(key = "ai_error") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { qp ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.clickable { onSendPrompt(qp) }
                    ) {
                        Text(qp, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask ${persona.title}...") },
                    modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp)
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendPrompt(input)
                            input = ""
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to AI", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateStudioScreen(
    remixSource: FeedItemUi?,
    onPublishPost: (String, String, String?, String?, String?, String?, String?, String?, String?, String, Boolean) -> Unit,
    onPublishStory: (String, String, String?, String?, Boolean, String?) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenLive: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var mode by remember { mutableStateOf(if (remixSource != null) "remix" else "photo") }
    var caption by remember {
        mutableStateOf(
            if (remixSource != null) "Remixing @${remixSource.authorHandle} ✨ #remix #zylo" else ""
        )
    }
    var pickedUri by remember { mutableStateOf<String?>(null) }
    var selectedFilter by remember { mutableStateOf("Purple Haze") }
    var selectedMusic by remember { mutableStateOf(ZyloSampleCatalog.musicTracks.first()) }
    var selectedSticker by remember { mutableStateOf<String?>(null) }
    var collabPartner by remember { mutableStateOf("") }
    var productTag by remember { mutableStateOf("") }
    var addYoursPrompt by remember { mutableStateOf("") }
    var hashtagsRaw by remember { mutableStateOf("zylo purple vibes") }
    var trialReel by remember { mutableStateOf(false) }
    var closeFriendsStory by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { pickedUri = it.toString() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZYLO Create Studio") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("photo" to "Photo", "video" to "Video", "reel" to "Reel", "remix" to "Remix", "story" to "Story").forEach { (key, label) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (mode == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { mode = key }
                        ) {
                            Text(
                                label,
                                color = if (mode == key) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    OutlinedButton(onClick = onOpenCamera) { Text("Filter Cam") }
                    OutlinedButton(onClick = onOpenLive) { Text("Go Live") }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    ZyloFilteredMedia(
                        imageRes = remixSource?.imageRes ?: R.drawable.img_feed_rooftop,
                        localUri = pickedUri,
                        filterName = selectedFilter,
                        contentDescription = "Preview",
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Button(onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    }) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Pick Photo / Video")
                    }
                }
            }

            item {
                Text("Filters", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ZyloSampleCatalog.cameraFilters) { filter ->
                        Surface(
                            color = if (selectedFilter == filter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.clickable { selectedFilter = filter }
                        ) {
                            Text(
                                filter,
                                color = if (selectedFilter == filter) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text(if (mode == "story") "Story Text" else "Caption") },
                    modifier = Modifier.fillMaxWidth().testTag("create_caption_input")
                )
            }

            item {
                Text("Music Track", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ZyloSampleCatalog.musicTracks) { track ->
                        Surface(
                            color = if (selectedMusic == track) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.clickable { selectedMusic = track }
                        ) {
                            Text(
                                track,
                                color = if (selectedMusic == track) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                Text("Stickers", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ZyloSampleCatalog.stickers) { sticker ->
                        val active = selectedSticker == sticker
                        Surface(
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.clickable { selectedSticker = if (active) null else sticker }
                        ) {
                            Text(
                                sticker,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (mode == "story") {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Close Friends Only", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = closeFriendsStory, onCheckedChange = { closeFriendsStory = it })
                    }
                    OutlinedTextField(
                        value = addYoursPrompt,
                        onValueChange = { addYoursPrompt = it },
                        label = { Text("Add Yours Prompt (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = hashtagsRaw, onValueChange = { hashtagsRaw = it }, label = { Text("Hashtags") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = collabPartner, onValueChange = { collabPartner = it }, label = { Text("Collab Partner Handle (Optional)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = productTag, onValueChange = { productTag = it }, label = { Text("Product Tag (Optional)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = addYoursPrompt, onValueChange = { addYoursPrompt = it }, label = { Text("Add Yours Prompt (Optional)") }, modifier = Modifier.fillMaxWidth())
                        if (mode == "reel" || mode == "remix") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Share as Trial Reel (Non-followers first)", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = trialReel, onCheckedChange = { trialReel = it })
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (mode == "story") {
                            onPublishStory("My Story", caption, selectedSticker, selectedMusic, closeFriendsStory, addYoursPrompt.ifBlank { null })
                        } else {
                            onPublishPost(
                                caption,
                                if (trialReel && mode == "reel") "trial_reel" else mode,
                                pickedUri,
                                selectedFilter,
                                selectedMusic,
                                collabPartner.ifBlank { null },
                                productTag.ifBlank { null },
                                selectedSticker,
                                addYoursPrompt.ifBlank { null },
                                hashtagsRaw,
                                trialReel
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("publish_button")
                ) {
                    Text(if (mode == "story") "Share to Story & Highlights" else "Publish on ZYLO")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterCameraScreen(
    onSaveFilteredPhoto: (String, String?) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var selectedFilter by remember { mutableStateOf("Purple Haze") }
    var pickedUri by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> cameraGranted = granted }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { pickedUri = it.toString() } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filter wala Camera") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                ZyloFilteredMedia(
                    imageRes = R.drawable.img_feed_studio,
                    localUri = pickedUri,
                    filterName = selectedFilter,
                    contentDescription = "Camera filter preview",
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                ) {
                    Text(
                        text = if (cameraGranted) "Camera Ready • $selectedFilter" else "Preview • $selectedFilter",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ZyloSampleCatalog.cameraFilters) { filter ->
                    Surface(
                        color = if (selectedFilter == filter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.clickable { selectedFilter = filter }
                    ) {
                        Text(
                            filter,
                            color = if (selectedFilter == filter) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!cameraGranted) {
                    OutlinedButton(
                        onClick = { cameraLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Enable Camera")
                    }
                } else {
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Choose Photo")
                    }
                }
                Button(
                    onClick = { onSaveFilteredPhoto(selectedFilter, pickedUri) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Post with Filter")
                }
            }
        }
    }
}

@Composable
fun LiveBroadcastScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    var isLive by remember { mutableStateOf(false) }
    var viewers by remember { mutableIntStateOf(42) }
    var hearts by remember { mutableIntStateOf(128) }
    var comments by remember { mutableStateOf(listOf("aarav_fx: 💜 Looking awesome!", "meera_beats: Shoutout please!")) }
    var draft by remember { mutableStateOf("") }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) isLive = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140726))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_zylo_tv_banner),
            contentDescription = "Live Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x99000000), Color.Transparent, Color(0xCC0D041A))))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = if (isLive) ZyloLiveCrimson else ZyloOrchidDark, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = if (isLive) "LIVE • $viewers watching" else "READY TO GO LIVE",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Button(onClick = onClose) { Text("End") }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            comments.takeLast(4).forEach { line ->
                Surface(color = Color.Black.copy(alpha = 0.55f), shape = RoundedCornerShape(10.dp)) {
                    Text(line, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp))
                }
            }

            if (!isLive) {
                Button(
                    onClick = {
                        val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) {
                            isLive = true
                        } else {
                            permLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Filled.Podcasts, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Start ZYLO Live Broadcast")
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Reply to live chat...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    IconButton(onClick = {
                        if (draft.isNotBlank()) {
                            comments = comments + "you: $draft"
                            draft = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }
                    IconButton(onClick = {
                        hearts += 1
                        viewers += 1
                    }) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Send Heart", tint = ZyloStoryRingMid)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZyloTvScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    var activeShowId by remember { mutableStateOf(ZyloSampleCatalog.sampleTvShows.first().id) }
    val activeShow = ZyloSampleCatalog.sampleTvShows.first { it.id == activeShowId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZYLO TV") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                            Image(
                                painter = painterResource(id = activeShow.bannerRes),
                                contentDescription = activeShow.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                color = ZyloLiveCrimson,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                            ) {
                                Text("NOW PLAYING • ${activeShow.viewers}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(56.dp)
                                    .align(Alignment.Center)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    .padding(10.dp)
                            )
                        }
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(activeShow.title, style = MaterialTheme.typography.titleMedium)
                            Text("${activeShow.creator} • ${activeShow.category} • ${activeShow.duration}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            items(ZyloSampleCatalog.sampleTvShows, key = { it.id }) { show ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = if (show.id == activeShowId) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.fillMaxWidth().clickable { activeShowId = show.id }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(id = show.bannerRes),
                            contentDescription = show.title,
                            modifier = Modifier.size(84.dp, 56.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(show.title, style = MaterialTheme.typography.titleSmall)
                            Text("${show.creator} • ${show.duration}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceCommandScreen(
    onExecuteCommand: (String) -> String,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var lastStatus by remember { mutableStateOf("Tap mic or pick a voice command to control ZYLO!") }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                lastStatus = onExecuteCommand(spoken)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Voice se App Chalana") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a ZYLO command (e.g. Open Reels, AI Dost, Padhai Mode)")
                        }
                        try {
                            speechLauncher.launch(intent)
                        } catch (_: Exception) {
                            lastStatus = "Voice recognizer unavailable on this device — use quick commands below!"
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Mic, contentDescription = "Speak Command", modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            }

            Text(lastStatus, style = MaterialTheme.typography.titleSmall)

            Text("Quick Voice Commands (Tap to test)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "Open Reels",
                    "Open Search",
                    "Open Chat",
                    "Open AI Dost",
                    "Open Meta AI",
                    "Padhai Mode",
                    "Dark Mode",
                    "Open ZYLO TV",
                    "Open Secret Vault",
                    "Open Coin Game"
                ).forEach { cmd ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.clickable { lastStatus = onExecuteCommand(cmd) }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(cmd, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
