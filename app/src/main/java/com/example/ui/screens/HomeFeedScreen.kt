package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FeedItemUi
import com.example.data.StoryHighlight
import com.example.data.StoryUi
import com.example.data.UserPost
import com.example.data.UserProfile
import com.example.data.ZyloSampleCatalog
import com.example.ui.ZyloOverlay
import com.example.ui.components.ZyloFilteredMedia
import com.example.ui.components.ZyloQuickStrip
import com.example.ui.components.ZyloStoriesRow
import com.example.ui.components.shareViaAndroidSheet
import com.example.ui.theme.ZyloCloseFriendGreen
import com.example.ui.theme.ZyloOrchidDark
import com.example.ui.theme.ZyloStoryRingMid
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    profile: UserProfile?,
    userPosts: List<UserPost>,
    userHighlights: List<StoryHighlight>,
    feedItems: List<FeedItemUi>,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    onAddStoryClick: () -> Unit,
    onStoryClick: (StoryUi) -> Unit,
    onOpenOverlay: (ZyloOverlay) -> Unit,
    onLike: (FeedItemUi) -> Unit,
    onComment: (FeedItemUi, String) -> Unit,
    onFollow: (String) -> Unit,
    onSave: (FeedItemUi) -> Unit,
    onRepost: (FeedItemUi) -> Unit,
    onRemix: (FeedItemUi) -> Unit,
    onHashtagClick: (String) -> Unit,
    onPinPost: (UserPost) -> Unit,
    onArchivePost: (UserPost) -> Unit,
    onRestrictUser: (String) -> Unit,
    onBlockUser: (String) -> Unit,
    onMuteUser: (String) -> Unit
) {
    val context = LocalContext.current
    var commentTarget by remember { mutableStateOf<FeedItemUi?>(null) }
    var productTarget by remember { mutableStateOf<FeedItemUi?>(null) }
    var optionsTarget by remember { mutableStateOf<FeedItemUi?>(null) }

    val filteredFeed = remember(feedItems, selectedFilter) {
        when (selectedFilter) {
            "Friends" -> feedItems.filter { it.isFriend }
            "Videos" -> feedItems.filter { it.mediaType == "video" || it.mediaType.contains("reel") }
            else -> feedItems
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "stories_row") {
            ZyloStoriesRow(
                profile = profile,
                userHighlights = userHighlights,
                stories = ZyloSampleCatalog.sampleStories,
                onAddStoryClick = onAddStoryClick,
                onStoryClick = onStoryClick
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        }

        item(key = "quick_strip") {
            ZyloQuickStrip(
                selectedFilter = selectedFilter,
                onFilterSelected = onFilterSelected,
                onOpenTv = { onOpenOverlay(ZyloOverlay.ZYLO_TV) },
                onOpenLive = { onOpenOverlay(ZyloOverlay.LIVE_STREAM) },
                onOpenCamera = { onOpenOverlay(ZyloOverlay.CAMERA_FILTER) },
                onOpenCoinGame = { onOpenOverlay(ZyloOverlay.COIN_GAME) },
                onOpenMetaAi = { onOpenOverlay(ZyloOverlay.META_AI) },
                kidsMode = profile?.kidsMode == true
            )
        }

        if (filteredFeed.isEmpty()) {
            item(key = "empty_feed") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No posts in $selectedFilter yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Create a photo, video, or reel with the + button above!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredFeed, key = { it.id }) { item ->
                FeedPostCard(
                    item = item,
                    onLike = { onLike(item) },
                    onOpenComments = { commentTarget = item },
                    onFollow = { onFollow(item.authorHandle) },
                    onSave = { onSave(item) },
                    onShare = {
                        shareViaAndroidSheet(
                            context,
                            "Check out @${item.authorHandle} on ZYLO: ${item.caption}"
                        )
                    },
                    onRepost = { onRepost(item) },
                    onRemix = { onRemix(item) },
                    onProductClick = { productTarget = item },
                    onAddYoursClick = { onOpenOverlay(ZyloOverlay.CREATE_STUDIO) },
                    onHashtagClick = onHashtagClick,
                    onMoreClick = { optionsTarget = item }
                )
            }
        }
    }

    // Comment Bottom Sheet
    commentTarget?.let { post ->
        var draft by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { commentTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Comments (${post.comments.size})", style = MaterialTheme.typography.titleMedium)
                post.comments.forEach { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("@${c.authorHandle}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(c.text, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (c.isRestrictedVisibleOnly) {
                            Text("Restricted", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Add a comment...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    IconButton(onClick = {
                        if (draft.isNotBlank()) {
                            onComment(post, draft)
                            draft = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Comment")
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Product Tag Sheet
    productTarget?.let { post ->
        ModalBottomSheet(onDismissRequest = { productTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Tagged Product", style = MaterialTheme.typography.titleMedium)
                }
                Text(post.productTag ?: "ZYLO Creator Merch", style = MaterialTheme.typography.titleLarge)
                Text("Price: ${post.productPrice ?: "₹999"} • Sold by @${post.authorHandle}", style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = {
                        onSave(post)
                        productTarget = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Product to Wishlist")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // More Options Sheet (Pin / Archive / Restrict / Block / Mute)
    optionsTarget?.let { post ->
        val matchingUserPost = userPosts.firstOrNull { it.id == post.id }
        ModalBottomSheet(onDismissRequest = { optionsTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Post & Account Actions", style = MaterialTheme.typography.titleMedium)
                if (matchingUserPost != null) {
                    TextButton(onClick = {
                        onPinPost(matchingUserPost)
                        optionsTarget = null
                    }) {
                        Text(if (matchingUserPost.pinned) "Unpin from Profile" else "Pin to Profile Top")
                    }
                    TextButton(onClick = {
                        onArchivePost(matchingUserPost)
                        optionsTarget = null
                    }) {
                        Text(if (matchingUserPost.archived) "Restore from Archive" else "Archive Post")
                    }
                }
                TextButton(onClick = {
                    onRemix(post)
                    optionsTarget = null
                }) { Text("Remix This Post / Reel") }
                TextButton(onClick = {
                    onRestrictUser(post.authorHandle)
                    optionsTarget = null
                }) { Text("Restrict @${post.authorHandle}") }
                TextButton(onClick = {
                    onMuteUser(post.authorHandle)
                    optionsTarget = null
                }) { Text("Mute @${post.authorHandle}") }
                TextButton(onClick = {
                    onBlockUser(post.authorHandle)
                    optionsTarget = null
                }) {
                    Text("Block @${post.authorHandle}", color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeedPostCard(
    item: FeedItemUi,
    onLike: () -> Unit,
    onOpenComments: () -> Unit,
    onFollow: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onRepost: () -> Unit,
    onRemix: () -> Unit,
    onProductClick: () -> Unit,
    onAddYoursClick: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onMoreClick: () -> Unit
) {
    var showDoubleTapHeart by remember { mutableStateOf(false) }
    var isVideoPlaying by remember { mutableStateOf(item.mediaType == "video" || item.mediaType.contains("reel")) }
    var isMuted by remember { mutableStateOf(false) }
    var videoProgress by remember { mutableFloatStateOf(0.25f) }

    val heartScale by animateFloatAsState(
        targetValue = if (item.isLiked) 1.15f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "heartScale"
    )

    LaunchedEffect(showDoubleTapHeart) {
        if (showDoubleTapHeart) {
            delay(650L)
            showDoubleTapHeart = false
        }
    }

    LaunchedEffect(isVideoPlaying, item.id) {
        if (item.mediaType == "video" || item.mediaType.contains("reel")) {
            while (isVideoPlaying) {
                delay(400L)
                videoProgress = if (videoProgress >= 1f) 0.05f else videoProgress + 0.04f
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.authorName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = if (!item.collabPartner.isNullOrBlank()) {
                                    "${item.authorHandle} × ${item.collabPartner}"
                                } else {
                                    item.authorHandle
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (item.isCloseFriend) {
                                Surface(color = ZyloCloseFriendGreen, shape = RoundedCornerShape(6.dp)) {
                                    Text("CF", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                            if (item.isPinned) {
                                Icon(Icons.Filled.PushPin, contentDescription = "Pinned", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        if (!item.musicTitle.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(item.musicTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!item.isUserCreated) {
                        TextButton(onClick = onFollow) {
                            Text(if (item.isFollowed) "Following" else "Follow")
                        }
                    }
                    IconButton(onClick = onMoreClick) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Post options")
                    }
                }
            }

            // Media Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .pointerInput(item.id) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (!item.isLiked) onLike()
                                showDoubleTapHeart = true
                            },
                            onTap = {
                                if (item.mediaType == "video" || item.mediaType.contains("reel")) {
                                    isVideoPlaying = !isVideoPlaying
                                }
                            }
                        )
                    }
            ) {
                ZyloFilteredMedia(
                    imageRes = item.imageRes,
                    localUri = item.localUri,
                    filterName = item.filterName,
                    contentDescription = item.caption,
                    modifier = Modifier.fillMaxSize()
                )

                // Video / Reel Controls Overlay
                if (item.mediaType == "video" || item.mediaType.contains("reel")) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    if (isVideoPlaying) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(item.durationLabel, style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = CircleShape,
                            modifier = Modifier.clickable { isMuted = !isMuted }
                        ) {
                            Icon(
                                if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                contentDescription = "Toggle audio",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(16.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { isVideoPlaying = !isVideoPlaying },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(
                            if (isVideoPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isVideoPlaying) "Pause video" else "Play video",
                            tint = Color.White
                        )
                    }

                    LinearProgressIndicator(
                        progress = { videoProgress },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp),
                        color = ZyloOrchidDark,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }

                // Sticker & Product Tag Chips
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!item.stickerLabel.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = item.stickerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (!item.productTag.isNullOrBlank()) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.clickable(onClick = onProductClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = "View product tag", tint = Color.White, modifier = Modifier.size(14.dp))
                                Text(item.productTag, style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }

                // Double Tap Heart Animation
                androidx.compose.animation.AnimatedVisibility(
                    visible = showDoubleTapHeart,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = ZyloStoryRingMid,
                        modifier = Modifier.size(92.dp)
                    )
                }
            }

            // Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onLike, modifier = Modifier.testTag("like_button_${item.id}")) {
                        Icon(
                            imageVector = if (item.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (item.isLiked) ZyloStoryRingMid else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.scale(heartScale)
                        )
                    }
                    IconButton(onClick = onOpenComments) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Comment")
                    }
                    IconButton(onClick = onRepost) {
                        Icon(
                            Icons.Filled.Repeat,
                            contentDescription = "Repost",
                            tint = if (item.isReposted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Share")
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onRemix) {
                        Text("Remix", style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(onClick = onSave) {
                        Icon(
                            imageVector = if (item.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Save"
                        )
                    }
                }
            }

            // Likes, Caption, Hashtags, Add Yours
            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "${item.likesCount} likes • ${item.comments.size} comments",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "${item.authorHandle}  ${item.caption}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (item.hashtags.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.hashtags.forEach { tag ->
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { onHashtagClick(tag) }
                            )
                        }
                    }
                }
                if (!item.addYoursPrompt.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable(onClick = onAddYoursClick)
                    ) {
                        Text(
                            text = "✨ Add Yours: ${item.addYoursPrompt}  •  Tap to join",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
