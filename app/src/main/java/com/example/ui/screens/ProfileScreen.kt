package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavedItem
import com.example.data.StoryHighlight
import com.example.data.UserPost
import com.example.data.UserProfile
import com.example.data.ZyloSampleCatalog
import com.example.ui.ZyloOverlay
import com.example.ui.components.ZyloFilteredMedia
import com.example.ui.theme.ZyloCoinGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    userPosts: List<UserPost>,
    savedItems: List<SavedItem>,
    highlights: List<StoryHighlight>,
    padhaiSecondsLeft: Int,
    padhaiRunning: Boolean,
    onTogglePadhaiTimer: () -> Unit,
    onResetPadhaiTimer: () -> Unit,
    onEditProfile: (String, String, String, String, String) -> Unit,
    onUpdateFlag: (String, Any) -> Unit,
    onSwitchAccount: (String) -> Unit,
    onPinPost: (UserPost) -> Unit,
    onArchivePost: (UserPost) -> Unit,
    onOpenOverlay: (ZyloOverlay) -> Unit,
    onSignOut: () -> Unit
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var showSwitchSheet by remember { mutableStateOf(false) }
    var selectedGridTab by remember { mutableIntStateOf(0) }

    val activePosts = remember(userPosts) {
        userPosts.filter { !it.archived }.sortedByDescending { it.pinned }
    }
    val archivedPosts = remember(userPosts) {
        userPosts.filter { it.archived }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account Switcher + Top Actions
        item(key = "profile_top") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { showSwitchSheet = true }
                        .testTag("account_switcher_button")
                ) {
                    Text(
                        text = "@${profile?.username ?: "zylo_user"}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch Account", tint = MaterialTheme.colorScheme.primary)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onOpenOverlay(ZyloOverlay.QR_CODE) }) {
                        Icon(Icons.Filled.QrCode2, contentDescription = "Profile QR Code")
                    }
                    IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out")
                    }
                }
            }
        }

        // Avatar, Stats, Bio & Status
        item(key = "profile_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_avatar),
                        contentDescription = "Profile Avatar",
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCol("${activePosts.size}", "Posts")
                        StatCol("1.8K", "Followers")
                        StatCol("${profile?.zyloCoins ?: 250}", "Coins")
                    }
                }

                Text(
                    text = "${profile?.displayName ?: "Zylo Creator"} (${profile?.accountMode?.uppercase() ?: "PERSONAL"})",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = profile?.bio ?: "Living in purple vibes ✨",
                    style = MaterialTheme.typography.bodyMedium
                )

                // Quick Status Selector
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ZyloSampleCatalog.quickStatuses) { st ->
                        val active = profile?.statusText == st
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onUpdateFlag("statusText", st) }
                        ) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showEditSheet = true },
                        modifier = Modifier.weight(1f).testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Edit Profile")
                    }
                    OutlinedButton(
                        onClick = { onOpenOverlay(ZyloOverlay.PRO_DASHBOARD) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Dashboard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Dashboard")
                    }
                }
            }
        }

        // Highlights Row
        item(key = "highlights") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Story Highlights", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenOverlay(ZyloOverlay.CREATE_STUDIO) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("New", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    items(highlights, key = { it.id }) { hl ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(hl.title.take(2).uppercase(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(hl.title.take(10), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Padhai Mode Focus Timer Widget
        if (profile?.padhaiMode == true) {
            item(key = "padhai_widget") {
                val mins = padhaiSecondsLeft / 60
                val secs = padhaiSecondsLeft % 60
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Padhai Mode Focus Timer", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = String.format("%02d:%02d", mins, secs),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onTogglePadhaiTimer) {
                                Text(if (padhaiRunning) "Pause" else "Start")
                            }
                            OutlinedButton(onClick = onResetPadhaiTimer) {
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        }

        // ZYLO Modes & Quick Feature Hub (All Special Features!)
        item(key = "modes_and_features") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Modes & Safety Controls", style = MaterialTheme.typography.titleMedium)
                    ModeSwitchRow(Icons.Filled.DarkMode, "Dark Mode", profile?.darkMode == true) {
                        onUpdateFlag("darkMode", it)
                    }
                    ModeSwitchRow(Icons.Filled.School, "Padhai Mode (Study Focus)", profile?.padhaiMode == true) {
                        onUpdateFlag("padhaiMode", it)
                    }
                    ModeSwitchRow(Icons.Filled.Shield, "Mummy-Papa Mode (Parent Guard)", profile?.mummyPapaMode == true) {
                        onUpdateFlag("mummyPapaMode", it)
                    }
                    ModeSwitchRow(Icons.Filled.ChildCare, "Kids Mode (Safe Feed)", profile?.kidsMode == true) {
                        onUpdateFlag("kidsMode", it)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HubPill(Icons.Filled.Lock, "Secret Vault") { onOpenOverlay(ZyloOverlay.SECRET_VAULT) }
                        if (profile?.kidsMode != true) {
                            HubPill(Icons.Filled.MonetizationOn, "Coin Game", ZyloCoinGold) {
                                onOpenOverlay(ZyloOverlay.COIN_GAME)
                            }
                        }
                        HubPill(Icons.Filled.Analytics, "Insights") { onOpenOverlay(ZyloOverlay.INSIGHTS) }
                        HubPill(Icons.Filled.Security, "Privacy & Block") { onOpenOverlay(ZyloOverlay.PRIVACY_SAFETY) }
                        HubPill(Icons.Filled.AutoAwesome, "AI Dost") { onOpenOverlay(ZyloOverlay.AI_DOST) }
                        HubPill(Icons.Filled.AutoAwesome, "Meta AI") { onOpenOverlay(ZyloOverlay.META_AI) }
                    }
                }
            }
        }

        // Posts / Saved / Archive Tabs
        item(key = "profile_tabs") {
            TabRow(selectedTabIndex = selectedGridTab) {
                Tab(selected = selectedGridTab == 0, onClick = { selectedGridTab = 0 }, text = { Text("Posts (${activePosts.size})") })
                Tab(selected = selectedGridTab == 1, onClick = { selectedGridTab = 1 }, text = { Text("Saved (${savedItems.size})") })
                Tab(selected = selectedGridTab == 2, onClick = { selectedGridTab = 2 }, text = { Text("Archive (${archivedPosts.size})") })
            }
        }

        when (selectedGridTab) {
            0 -> {
                if (activePosts.isEmpty()) {
                    item {
                        Text(
                            "Tap + at the top to publish your first photo, reel, or trial reel!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(activePosts, key = { it.id }) { post ->
                        ProfilePostRow(
                            post = post,
                            onPin = { onPinPost(post) },
                            onArchive = { onArchivePost(post) }
                        )
                    }
                }
            }
            1 -> {
                if (savedItems.isEmpty()) {
                    item {
                        Text(
                            "Tap the bookmark icon on any post or reel to save it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(savedItems, key = { it.id }) { saved ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(saved.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text("@${saved.authorHandle} • ${saved.collectionName}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                if (archivedPosts.isEmpty()) {
                    item {
                        Text(
                            "Archived posts appear here privately.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(archivedPosts, key = { it.id }) { post ->
                        ProfilePostRow(
                            post = post,
                            onPin = { onPinPost(post) },
                            onArchive = { onArchivePost(post) }
                        )
                    }
                }
            }
        }
    }

    // Profile Editor Modal (#24 Profile banana)
    if (showEditSheet) {
        var name by remember { mutableStateOf(profile?.displayName ?: "Zylo Creator") }
        var username by remember { mutableStateOf(profile?.username ?: "zylo_user") }
        var bio by remember { mutableStateOf(profile?.bio ?: "") }
        var status by remember { mutableStateOf(profile?.statusText ?: "") }
        var note by remember { mutableStateOf(profile?.noteText ?: "") }

        ModalBottomSheet(onDismissRequest = { showEditSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Edit ZYLO Profile", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("24h Note") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onEditProfile(name, username, bio, status, note)
                        showEditSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Profile") }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Account Switcher Modal (#56 Account Switching)
    if (showSwitchSheet) {
        ModalBottomSheet(onDismissRequest = { showSwitchSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Switch ZYLO Account", style = MaterialTheme.typography.titleLarge)
                listOf(
                    Triple("personal", "@${profile?.username ?: "zylo_user"}", "Personal Profile"),
                    Triple("creator", "@${profile?.username ?: "zylo_user"}_studio", "Creator & Reels Mode"),
                    Triple("studio", "@zylo_brand_hub", "Business & Product Tags")
                ).forEach { (mode, handle, desc) ->
                    val isCurrent = profile?.accountMode == mode
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSwitchAccount(mode)
                                showSwitchSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(handle, style = MaterialTheme.typography.titleSmall)
                                Text(desc, style = MaterialTheme.typography.bodySmall)
                            }
                            if (isCurrent) {
                                Text("Active", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                TextButton(
                    onClick = {
                        showSwitchSheet = false
                        onSignOut()
                    }
                ) {
                    Text("Switch Google Account / Sign Out")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatCol(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModeSwitchRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun HubPill(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ProfilePostRow(
    post: UserPost,
    onPin: () -> Unit,
    onArchive: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ZyloFilteredMedia(
                imageRes = R.drawable.img_feed_rooftop,
                localUri = post.mediaUri,
                filterName = post.filterName,
                contentDescription = post.caption,
                modifier = Modifier
                    .size(64.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(post.caption, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                Text(
                    text = "${post.mediaType.uppercase()} • ${post.likesCount} likes" + if (post.pinned) " • Pinned" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onPin) {
                Icon(
                    Icons.Filled.PushPin,
                    contentDescription = "Pin Post",
                    tint = if (post.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onArchive) {
                Icon(
                    Icons.Filled.Archive,
                    contentDescription = "Archive Post",
                    tint = if (post.archived) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
