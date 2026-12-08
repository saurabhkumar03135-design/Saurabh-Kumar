package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.NotificationUi
import com.example.data.StoryUi
import com.example.data.UserPost
import com.example.data.UserProfile
import com.example.data.VaultItem
import com.example.ui.components.shareViaAndroidSheet
import com.example.ui.theme.ZyloCoinGold
import com.example.ui.theme.ZyloOrchidDark
import com.example.ui.theme.ZyloStoryRingMid
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinGameScreen(
    coins: Long,
    onEarnCoins: (Long) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var lastReward by remember { mutableStateOf("Spin the wheel or answer trivia to earn virtual ZYLO Coins!") }
    var quizIndex by remember { mutableIntStateOf(0) }
    val quizzes = listOf(
        Triple("Which theme powers ZYLO?", listOf("Purple", "Green", "Gray"), 0),
        Triple("Which feature lets you chat without internet?", listOf("Bina Internet Chat", "Trial Reels", "Archive"), 0),
        Triple("What does Padhai Mode help with?", listOf("Focus & Study", "Video Filters", "Shopping"), 0)
    )
    val currentQuiz = quizzes[quizIndex % quizzes.size]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZYLO Coin Arena (Paise wala Game)") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = ZyloCoinGold, modifier = Modifier.size(30.dp))
                            Text("$coins ZYLO Coins", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("Virtual in-app Creator Rewards coins for unlocking stickers & badges (No real-money gambling).", style = MaterialTheme.typography.bodySmall)
                        Text(lastReward, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Button(
                            onClick = {
                                val won = listOf(25L, 50L, 75L, 100L, 150L)[Random.nextInt(5)]
                                onEarnCoins(won)
                                lastReward = "You spun & won +$won ZYLO Coins! 🎉"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Casino, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Spin Purple Lucky Wheel")
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Creator Quiz (+30 Coins)", style = MaterialTheme.typography.titleMedium)
                        Text(currentQuiz.first, style = MaterialTheme.typography.bodyLarge)
                        currentQuiz.second.forEachIndexed { idx, opt ->
                            OutlinedButton(
                                onClick = {
                                    if (idx == currentQuiz.third) {
                                        onEarnCoins(30L)
                                        lastReward = "Correct answer! +30 ZYLO Coins!"
                                    } else {
                                        lastReward = "Nice try! Try the next trivia question."
                                    }
                                    quizIndex += 1
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(opt) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretVaultScreen(
    expectedPin: String,
    vaultItems: List<VaultItem>,
    onAddVaultItem: (String, String, String) -> Unit,
    onDeleteVaultItem: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secret Vault") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!unlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Enter Vault PIN (Default: $expectedPin)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it.take(6); pinError = null },
                    label = { Text("4-Digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                if (pinError != null) {
                    Text(pinError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = {
                    if (pinInput == expectedPin) unlocked = true else pinError = "Incorrect PIN"
                }) {
                    Text("Unlock Secret Vault")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Add Private Note / Secret Draft", style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Secret Content") }, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    if (title.isNotBlank() && body.isNotBlank()) {
                                        onAddVaultItem(title, body, "Private Note")
                                        title = ""
                                        body = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Lock Inside Vault") }
                        }
                    }
                }
                items(vaultItems, key = { it.id }) { item ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall)
                                Text(item.secretBody, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { onDeleteVaultItem(item.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Secret")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorDashboardScreen(
    showInsightsFocus: Boolean,
    userPosts: List<UserPost>,
    coins: Long,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val totalLikes = userPosts.sumOf { it.likesCount } + 1280L
    val trialReelsCount = userPosts.count { it.trialReel }
    val barValues = listOf(0.45f, 0.72f, 0.58f, 0.88f, 0.96f, 0.68f, 0.92f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (showInsightsFocus) "ZYLO Insights" else "Professional Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox("Reach", "24.8K", Modifier.weight(1f))
                    MetricBox("Engagement", "$totalLikes", Modifier.weight(1f))
                    MetricBox("Trial Reels", "$trialReelsCount", Modifier.weight(1f))
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("7-Day Purple Reach & Views", style = MaterialTheme.typography.titleMedium)
                        val barColor = MaterialTheme.colorScheme.primary
                        Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                            val barWidth = size.width / (barValues.size * 2f)
                            barValues.forEachIndexed { idx, frac ->
                                val h = size.height * frac
                                val x = idx * barWidth * 2f + barWidth * 0.5f
                                drawRect(
                                    color = if (idx == 4) ZyloStoryRingMid else barColor,
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barWidth, h)
                                )
                            }
                        }
                        Text("Accounts Reached: +38% vs last week • Coins Earned: $coins", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySafetyScreen(
    profile: UserProfile?,
    onUpdateFlag: (String, Any) -> Unit,
    onToggleListUser: (String, String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    var handleInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy, Close Friends & Safety") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Privacy Settings", style = MaterialTheme.typography.titleMedium)
                        PrivacyRow("Private Account", profile?.privateAccount == true) { onUpdateFlag("privateAccount", it) }
                        PrivacyRow("Show Activity Status", profile?.activityStatus != false) { onUpdateFlag("activityStatus", it) }
                        PrivacyRow("Allow Story Sharing", profile?.storySharing != false) { onUpdateFlag("storySharing", it) }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Manage Close Friends / Restrict / Block / Mute", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = handleInput,
                            onValueChange = { handleInput = it },
                            label = { Text("Enter @username") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { onToggleListUser("closeFriends", handleInput); handleInput = "" }, modifier = Modifier.weight(1f)) { Text("Close Friend") }
                            OutlinedButton(onClick = { onToggleListUser("restrictedUsers", handleInput); handleInput = "" }, modifier = Modifier.weight(1f)) { Text("Restrict") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onToggleListUser("mutedUsers", handleInput); handleInput = "" }, modifier = Modifier.weight(1f)) { Text("Mute") }
                            OutlinedButton(onClick = { onToggleListUser("blockedUsers", handleInput); handleInput = "" }, modifier = Modifier.weight(1f)) { Text("Block") }
                        }
                    }
                }
            }

            item {
                SafetyListSection("Close Friends", profile?.closeFriends.orEmpty()) { onToggleListUser("closeFriends", it) }
            }
            item {
                SafetyListSection("Restricted Accounts", profile?.restrictedUsers.orEmpty()) { onToggleListUser("restrictedUsers", it) }
            }
            item {
                SafetyListSection("Muted Accounts", profile?.mutedUsers.orEmpty()) { onToggleListUser("mutedUsers", it) }
            }
            item {
                SafetyListSection("Blocked Accounts", profile?.blockedUsers.orEmpty()) { onToggleListUser("blockedUsers", it) }
            }
        }
    }
}

@Composable
private fun PrivacyRow(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}

@Composable
private fun SafetyListSection(title: String, users: List<String>, onRemove: (String) -> Unit) {
    Card(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$title (${users.size})", style = MaterialTheme.typography.titleSmall)
            if (users.isEmpty()) {
                Text("None", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                users.forEach { u ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("@$u", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { onRemove(u) }) { Text("Remove") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrCodeScreen(username: String, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZYLO QR Code") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val hash = username.hashCode()
                    Canvas(modifier = Modifier.size(200.dp)) {
                        val grid = 9
                        val cell = size.width / grid
                        for (r in 0 until grid) {
                            for (c in 0 until grid) {
                                val corner = (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3)
                                val active = corner || (((hash + r * 31 + c * 17) and 1) == 0)
                                if (active) {
                                    drawRect(
                                        color = if (corner) Color(0xFF4C1D95) else Color(0xFF7C3AED),
                                        topLeft = Offset(c * cell + 2f, r * cell + 2f),
                                        size = Size(cell - 4f, cell - 4f)
                                    )
                                }
                            }
                        }
                    }
                    Text("@$username", style = MaterialTheme.typography.titleLarge, color = Color(0xFF4C1D95), fontWeight = FontWeight.Bold)
                    Text("Scan on ZYLO to Follow Instantly", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B21A8))
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Button(onClick = { shareViaAndroidSheet(context, "Follow me on ZYLO: @$username") }) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Share QR Profile Link")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notifications: List<NotificationUi>,
    onMarkAllRead: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onMarkAllRead) { Text("Mark Read") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(notifications, key = { it.id }) { notif ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.unread) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.title, style = MaterialTheme.typography.titleSmall)
                            Text(notif.subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(notif.timeAgo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun StoryViewerOverlay(
    story: StoryUi,
    onAddYoursClick: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140726))
            .clickable(onClick = onClose)
            .padding(20.dp)
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = story.previewRes),
            contentDescription = story.displayName,
            modifier = Modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        Column(modifier = Modifier.align(Alignment.TopStart)) {
            Text("@${story.username}", style = MaterialTheme.typography.titleMedium, color = Color.White)
            if (!story.music.isNullOrBlank()) {
                Text("🎵 ${story.music}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE9D5FF))
            }
        }
        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!story.sticker.isNullOrBlank()) {
                Surface(color = ZyloOrchidDark, shape = RoundedCornerShape(12.dp)) {
                    Text(story.sticker, color = Color.White, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
            Text(story.storyText, style = MaterialTheme.typography.titleLarge, color = Color.White)
            if (!story.addYoursPrompt.isNullOrBlank()) {
                Button(onClick = onAddYoursClick) {
                    Text("✨ Add Yours: ${story.addYoursPrompt}")
                }
            }
        }
    }
}
