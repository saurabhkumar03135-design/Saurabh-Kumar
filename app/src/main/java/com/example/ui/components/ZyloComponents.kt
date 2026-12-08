package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StoryHighlight
import com.example.data.StoryUi
import com.example.data.UserProfile
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ZyloCloseFriendGreen
import com.example.ui.theme.ZyloLiveCrimson
import com.example.ui.theme.ZyloOrchidDark
import com.example.ui.theme.ZyloStoryRingEnd
import com.example.ui.theme.ZyloStoryRingMid
import com.example.ui.theme.ZyloStoryRingStart
import com.example.ui.theme.ZyloVioletLight

fun filterColorMatrix(filterName: String?): ColorFilter? {
    val matrix = ColorMatrix()
    return when (filterName) {
        "Purple Haze" -> {
            matrix.setToSaturation(1.25f)
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.05f, 0f, 0.12f, 0f, 12f,
                        0f, 0.90f, 0.08f, 0f, 0f,
                        0.15f, 0f, 1.25f, 0f, 22f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        "Neon Glow" -> {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.2f, 0f, 0.1f, 0f, 8f,
                        0f, 1.05f, 0.1f, 0f, 4f,
                        0.12f, 0.05f, 1.35f, 0f, 16f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        "Vintage Plum" -> {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.95f, 0.15f, 0f, 0f, 18f,
                        0.05f, 0.85f, 0.1f, 0f, 6f,
                        0.1f, 0.1f, 1.05f, 0f, 20f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        "Cyber Noir" -> {
            matrix.setToSaturation(0.35f)
            ColorFilter.colorMatrix(matrix)
        }
        "Golden Hour" -> {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.2f, 0.05f, 0f, 0f, 12f,
                        0.05f, 1.05f, 0f, 0f, 6f,
                        0f, 0f, 0.85f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        "Mono Silk" -> {
            matrix.setToSaturation(0f)
            ColorFilter.colorMatrix(matrix)
        }
        else -> null
    }
}

@Composable
fun ZyloFilteredMedia(
    imageRes: Int,
    localUri: String?,
    filterName: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val cf = filterColorMatrix(filterName)
    if (!localUri.isNullOrBlank()) {
        AsyncImage(
            model = localUri,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
            colorFilter = cf
        )
    } else {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
            colorFilter = cf
        )
    }
}

@Composable
fun ZyloTopAppBar(
    unreadNotifications: Int,
    profile: UserProfile?,
    onCreateClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onChatsClick: () -> Unit,
    onAiDostClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // ZYLO Brand Logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.zylo_launcher_fg),
                        contentDescription = "ZYLO Logo",
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = "ZYLO",
                        style = TextStyle(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp,
                            letterSpacing = 1.sp,
                            brush = Brush.linearGradient(
                                listOf(ZyloVioletLight, ZyloOrchidDark, ZyloStoryRingMid)
                            )
                        )
                    )
                    if (profile?.kidsMode == true) {
                        Surface(
                            color = ZyloCloseFriendGreen.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "KIDS",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZyloCloseFriendGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Action Icons: Create, Voice Control, AI Dost, Notifications, Chat
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCreateClick,
                        modifier = Modifier.testTag("top_create_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddBox,
                            contentDescription = "Create Post, Reel, Story or Live",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onVoiceClick,
                        modifier = Modifier.testTag("top_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Voice App Control",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onAiDostClick,
                        modifier = Modifier.testTag("top_ai_dost_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "AI Dost",
                            tint = ZyloStoryRingMid
                        )
                    }
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.testTag("top_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge { Text("$unreadNotifications") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    IconButton(
                        onClick = onChatsClick,
                        modifier = Modifier.testTag("top_chats_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Messages and Chats",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Active Modes Banner (Padhai Mode / Mummy-Papa Mode)
            if (profile?.padhaiMode == true || profile?.mummyPapaMode == true) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (profile.padhaiMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.School,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Padhai Mode Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    if (profile.mummyPapaMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Mummy-Papa Guard ON",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZyloStoriesRow(
    profile: UserProfile?,
    userHighlights: List<StoryHighlight>,
    stories: List<StoryUi>,
    onAddStoryClick: () -> Unit,
    onStoryClick: (StoryUi) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Own Story
        item(key = "your_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(74.dp)
                    .clickable(onClick = onAddStoryClick)
                    .testTag("your_story_button")
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(ZyloStoryRingStart, ZyloStoryRingMid)
                                ),
                                shape = CircleShape
                            )
                            .padding(4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_avatar),
                            contentDescription = "Your Story",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile?.noteText?.take(11)?.ifBlank { "Your Story" } ?: "Your Story",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // User's persisted Story Highlights
        items(userHighlights, key = { "hl_${it.id}" }) { hl ->
            val storyUi = StoryUi(
                id = hl.id,
                username = profile?.username ?: "you",
                displayName = hl.title,
                storyText = hl.storyText,
                isCloseFriends = hl.closeFriendsOnly,
                addYoursPrompt = hl.addYoursPrompt,
                music = hl.music,
                sticker = hl.sticker
            )
            StoryRingItem(story = storyUi, onClick = { onStoryClick(storyUi) })
        }

        // Community & Live Stories
        items(stories, key = { it.id }) { story ->
            StoryRingItem(story = story, onClick = { onStoryClick(story) })
        }
    }
}

@Composable
private fun StoryRingItem(story: StoryUi, onClick: () -> Unit) {
    val ringBrush = when {
        story.isCloseFriends -> Brush.linearGradient(listOf(ZyloCloseFriendGreen, Color(0xFF10B981)))
        story.isLive -> Brush.linearGradient(listOf(ZyloLiveCrimson, ZyloStoryRingMid))
        else -> Brush.linearGradient(listOf(ZyloStoryRingStart, ZyloStoryRingMid, ZyloStoryRingEnd))
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, ringBrush, CircleShape)
                    .padding(4.dp)
            ) {
                Image(
                    painter = painterResource(id = story.previewRes),
                    contentDescription = "${story.displayName} story",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
            if (story.isLive) {
                Surface(
                    color = ZyloLiveCrimson,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            } else if (story.isCloseFriends) {
                Surface(
                    color = ZyloCloseFriendGreen,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "CF",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = story.displayName,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ZyloQuickStrip(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    onOpenTv: () -> Unit,
    onOpenLive: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenCoinGame: () -> Unit,
    onOpenMetaAi: () -> Unit,
    kidsMode: Boolean
) {
    val chips = buildList {
        add("All")
        add("Friends")
        add("Videos")
    }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(chips) { chip ->
            val selected = selectedFilter == chip
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clickable { onFilterSelected(chip) }
            ) {
                Text(
                    text = chip,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
        item {
            QuickShortcutPill(icon = Icons.Filled.PlayArrow, label = "ZYLO TV", onClick = onOpenTv)
        }
        item {
            QuickShortcutPill(icon = Icons.Filled.Podcasts, label = "Go Live", onClick = onOpenLive)
        }
        item {
            QuickShortcutPill(icon = Icons.Filled.Videocam, label = "Filter Cam", onClick = onOpenCamera)
        }
        item {
            QuickShortcutPill(icon = Icons.Filled.AutoAwesome, label = "Meta AI", onClick = onOpenMetaAi)
        }
        if (!kidsMode) {
            item {
                QuickShortcutPill(icon = Icons.Filled.AutoAwesome, label = "Coin Game", onClick = onOpenCoinGame)
            }
        }
    }
}

@Composable
private fun QuickShortcutPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

fun shareViaAndroidSheet(context: android.content.Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share via ZYLO"))
}
