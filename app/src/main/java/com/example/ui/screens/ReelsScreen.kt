package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.FeedItemUi
import com.example.ui.ZyloOverlay
import com.example.ui.components.ZyloFilteredMedia
import com.example.ui.components.shareViaAndroidSheet
import com.example.ui.theme.ZyloOrchidDark
import com.example.ui.theme.ZyloStoryRingMid
import kotlinx.coroutines.delay

@Composable
fun ReelsScreen(
    reels: List<FeedItemUi>,
    padhaiMode: Boolean,
    onLike: (FeedItemUi) -> Unit,
    onFollow: (String) -> Unit,
    onSave: (FeedItemUi) -> Unit,
    onRemix: (FeedItemUi) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenOverlay: (ZyloOverlay) -> Unit
) {
    val context = LocalContext.current
    val reelList = remember(reels) {
        val r = reels.filter { it.mediaType.contains("reel") || it.mediaType == "video" || it.mediaType == "remix" }
        r.ifEmpty { reels }
    }
    val pagerState = rememberPagerState(pageCount = { reelList.size.coerceAtLeast(1) })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0412))
    ) {
        if (reelList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No Reels available yet", color = Color.White)
            }
        } else {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val reel = reelList[page]
                var playing by remember(reel.id) { mutableStateOf(true) }
                var progress by remember(reel.id) { mutableFloatStateOf(0.1f) }

                LaunchedEffect(playing, reel.id) {
                    while (playing) {
                        delay(300L)
                        progress = if (progress >= 1f) 0.05f else progress + 0.03f
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { playing = !playing }
                ) {
                    ZyloFilteredMedia(
                        imageRes = reel.imageRes,
                        localUri = reel.localUri,
                        filterName = reel.filterName,
                        contentDescription = reel.caption,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x66000000), Color.Transparent, Color(0xCC0D041A))
                                )
                            )
                    )

                    // Top Reels Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("ZYLO Reels", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            if (reel.isTrialReel) {
                                Surface(color = ZyloOrchidDark, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = "TRIAL REEL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenCamera,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = "Filter Camera", tint = Color.White)
                        }
                    }

                    if (!playing) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Paused",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(64.dp)
                                .align(Alignment.Center)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = null,
                            tint = Color.Transparent,
                            modifier = Modifier.size(1.dp)
                        )
                    }

                    // Bottom Creator & Caption
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 12.dp, bottom = 22.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (padhaiMode) {
                                Surface(color = Color(0xCC4C1D95), shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = "📚 Padhai Mode Reminder: Stay focused!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("@${reel.authorHandle}", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Surface(
                                    color = if (reel.isFollowed) Color.White.copy(alpha = 0.2f) else ZyloOrchidDark,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable { onFollow(reel.authorHandle) }
                                ) {
                                    Text(
                                        text = if (reel.isFollowed) "Following" else "Follow",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(reel.caption, style = MaterialTheme.typography.bodyMedium, color = Color.White, maxLines = 2)
                            if (!reel.musicTitle.isNullOrBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color(0xFFE9D5FF), modifier = Modifier.size(16.dp))
                                    Text(reel.musicTitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE9D5FF))
                                }
                            }
                            if (!reel.addYoursPrompt.isNullOrBlank()) {
                                Button(
                                    onClick = { onOpenOverlay(ZyloOverlay.CREATE_STUDIO) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("✨ Add Yours: ${reel.addYoursPrompt}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        // Right Action Rail
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(onClick = { onLike(reel) }) {
                                    Icon(
                                        imageVector = if (reel.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Like Reel",
                                        tint = if (reel.isLiked) ZyloStoryRingMid else Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Text("${reel.likesCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                            IconButton(onClick = { onOpenOverlay(ZyloOverlay.CHATS) }) {
                                Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Comment", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            IconButton(onClick = { onRemix(reel) }) {
                                Icon(Icons.Filled.Shuffle, contentDescription = "Remix Reel", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            IconButton(onClick = { onSave(reel) }) {
                                Icon(Icons.Filled.Bookmark, contentDescription = "Save Reel", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            IconButton(onClick = {
                                shareViaAndroidSheet(context, "Watch this ZYLO Reel by @${reel.authorHandle}: ${reel.caption}")
                            }) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Share Reel", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp),
                        color = ZyloOrchidDark,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }
        }
    }
}
