package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.R
import com.example.data.FeedItemUi
import com.example.data.ZyloSampleCatalog
import com.example.ui.ZyloOverlay
import com.example.ui.components.ZyloFilteredMedia
import com.example.ui.theme.ZyloOrchidDark
import com.example.ui.theme.ZyloStoryRingMid

@Composable
fun SearchExploreScreen(
    feedItems: List<FeedItemUi>,
    activeHashtag: String?,
    onHashtagSelected: (String?) -> Unit,
    onOpenOverlay: (ZyloOverlay) -> Unit,
    onFollow: (String) -> Unit,
    onMetaAiPrompt: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val allTags = remember(feedItems) {
        feedItems.flatMap { it.hashtags }.distinct()
    }

    val filteredItems = remember(feedItems, query, activeHashtag) {
        feedItems.filter { item ->
            val matchesTag = activeHashtag == null || activeHashtag in item.hashtags
            val q = query.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                item.caption.lowercase().contains(q) ||
                item.authorHandle.lowercase().contains(q) ||
                item.hashtags.any { it.lowercase().contains(q) } ||
                (item.musicTitle?.lowercase()?.contains(q) == true)
            matchesTag && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "search_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search users, #hashtags, music, or ask Meta AI...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_input")
                )
                IconButton(
                    onClick = { onOpenOverlay(ZyloOverlay.QR_CODE) },
                    modifier = Modifier
                        .size(50.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                ) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = "ZYLO QR Code", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Meta AI Smart Search Card
        item(key = "meta_ai_banner") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (query.isNotBlank()) onMetaAiPrompt(query)
                        onOpenOverlay(ZyloOverlay.META_AI)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ZyloStoryRingMid, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (query.isBlank()) "Ask Meta AI on ZYLO" else "Ask Meta AI about \"$query\"",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Generate captions, trending hashtags, or creator ideas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Hashtags Strip
        item(key = "hashtags_strip") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (activeHashtag == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { onHashtagSelected(null) }
                    ) {
                        Text(
                            text = "All Explore",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (activeHashtag == null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                items(allTags) { tag ->
                    val selected = activeHashtag == tag
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { onHashtagSelected(if (selected) null else tag) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Tag, contentDescription = null, modifier = Modifier.size(13.dp), tint = if (selected) Color.White else MaterialTheme.colorScheme.primary)
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // ZYLO TV Hero Banner
        item(key = "zylo_tv_card") {
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clickable { onOpenOverlay(ZyloOverlay.ZYLO_TV) }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_zylo_tv_banner),
                        contentDescription = "ZYLO TV Featured",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xCC2E0B5E), Color(0x44000000))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = Color.White)
                            Text("ZYLO TV", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                        Text(
                            text = "${ZyloSampleCatalog.sampleTvShows.size} live shows & music creator stages",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE9D5FF)
                        )
                    }
                }
            }
        }

        // Explore 2-Column Grid
        val rows = filteredItems.chunked(2)
        items(rows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.85f)
                            .clickable { onFollow(item.authorHandle) }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ZyloFilteredMedia(
                                imageRes = item.imageRes,
                                localUri = item.localUri,
                                filterName = item.filterName,
                                contentDescription = item.caption,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xCC1A0833))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Text("@${item.authorHandle}", style = MaterialTheme.typography.labelMedium, color = ZyloOrchidDark)
                                Text(item.caption, style = MaterialTheme.typography.bodySmall, color = Color.White, maxLines = 2)
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
