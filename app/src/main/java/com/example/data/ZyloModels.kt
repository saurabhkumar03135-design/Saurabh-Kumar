package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "zylo_user",
    val displayName: String = "Zylo Creator",
    val bio: String = "Living in purple vibes ✨ #ZYLO",
    val statusText: String = "Vibing on ZYLO",
    val noteText: String = "Drop a hi! 👋",
    val accountMode: String = "personal",
    val darkMode: Boolean = false,
    val padhaiMode: Boolean = false,
    val kidsMode: Boolean = false,
    val mummyPapaMode: Boolean = false,
    val privateAccount: Boolean = false,
    val activityStatus: Boolean = true,
    val storySharing: Boolean = true,
    val zyloCoins: Long = 250L,
    val closeFriends: List<String> = listOf("aarav_fx", "meera_beats"),
    val restrictedUsers: List<String> = emptyList(),
    val blockedUsers: List<String> = emptyList(),
    val mutedUsers: List<String> = emptyList(),
    val vaultPin: String = "1234",
    val parentPin: String = "0000",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val caption: String = "",
    val mediaType: String = "photo",
    val mediaUri: String? = null,
    val filterName: String? = null,
    val musicTitle: String? = null,
    val collabPartner: String? = null,
    val productTag: String? = null,
    val stickerLabel: String? = null,
    val addYoursPrompt: String? = null,
    val hashtags: List<String> = emptyList(),
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val trialReel: Boolean = false,
    val reposted: Boolean = false,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postId: String = "",
    val title: String = "",
    val authorHandle: String = "",
    val collectionName: String = "Favorites",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VaultItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val secretBody: String = "",
    val category: String = "Private Note",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoryHighlight(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val storyText: String = "",
    val sticker: String? = null,
    val music: String? = null,
    val closeFriendsOnly: Boolean = false,
    val addYoursPrompt: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val handle: String = "",
    val threadType: String = "dm",
    val lastMessage: String = "",
    val memberCount: Long = 2L,
    val offlineQueueCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chatId: String = "",
    val senderName: String = "",
    val body: String = "",
    val mediaUri: String? = null,
    val fromSelf: Boolean = true,
    val offlinePending: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class FeedItemUi(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val isFriend: Boolean,
    val isCloseFriend: Boolean,
    val isKidsSafe: Boolean,
    val mediaType: String,
    @DrawableRes val imageRes: Int,
    val localUri: String? = null,
    val filterName: String? = null,
    val caption: String,
    val hashtags: List<String>,
    val musicTitle: String?,
    val collabPartner: String?,
    val productTag: String?,
    val productPrice: String?,
    val stickerLabel: String?,
    val addYoursPrompt: String?,
    val likesCount: Long,
    val comments: List<CommentUi>,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isFollowed: Boolean = false,
    val isReposted: Boolean = false,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isTrialReel: Boolean = false,
    val isUserCreated: Boolean = false,
    val durationLabel: String = "0:24"
)

data class CommentUi(
    val id: String,
    val authorHandle: String,
    val text: String,
    val isRestrictedVisibleOnly: Boolean = false
)

data class StoryUi(
    val id: String,
    val username: String,
    val displayName: String,
    val storyText: String,
    val isLive: Boolean = false,
    val isCloseFriends: Boolean = false,
    val addYoursPrompt: String? = null,
    val music: String? = null,
    val sticker: String? = null,
    @DrawableRes val previewRes: Int = R.drawable.img_feed_rooftop
)

data class NotificationUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val timeAgo: String,
    val unread: Boolean = true
)

data class ZyloTvShow(
    val id: String,
    val title: String,
    val creator: String,
    val category: String,
    val duration: String,
    val viewers: String,
    @DrawableRes val bannerRes: Int
)

object ZyloSampleCatalog {
    val musicTracks = listOf(
        "Midnight Purple Synth • NeonPulse",
        "Hawaon Mein • Aarav Beats",
        "Dil Ki Vibe • LoFi Studio",
        "Electric Lavender • DJ Zara",
        "Study Lo-Fi Rain • ChillCraft"
    )

    val stickers = listOf(
        "🔥 Vibe Check",
        "💜 Purple Mood",
        "📍 Mumbai Rooftop",
        "🎵 Now Playing",
        "✨ Add Yours",
        "📊 Poll: Yes / No"
    )

    val cameraFilters = listOf(
        "Original",
        "Purple Haze",
        "Neon Glow",
        "Vintage Plum",
        "Cyber Noir",
        "Golden Hour",
        "Mono Silk"
    )

    val quickStatuses = listOf(
        "🎵 Vibing",
        "📚 Padhai Mode",
        "🔥 Creating Reels",
        "☕ Chai Break",
        "🚀 Hustling"
    )

    val sampleStories = listOf(
        StoryUi(
            id = "s_live_1",
            username = "zara_live",
            displayName = "Zara LIVE",
            storyText = "Acoustic Night Live Q&A! Join now 💜",
            isLive = true,
            music = "Midnight Purple Synth",
            sticker = "🔥 Vibe Check",
            previewRes = R.drawable.img_feed_studio
        ),
        StoryUi(
            id = "s_cf_1",
            username = "aarav_fx",
            displayName = "Aarav",
            storyText = "Close Friends rooftop sunset dump 🌇",
            isCloseFriends = true,
            addYoursPrompt = "Your 6 PM Sky",
            previewRes = R.drawable.img_feed_rooftop
        ),
        StoryUi(
            id = "s_ay_1",
            username = "meera_beats",
            displayName = "Meera",
            storyText = "Making beats at 2 AM ✨",
            addYoursPrompt = "Drop your studio setup",
            music = "Electric Lavender • DJ Zara",
            previewRes = R.drawable.img_feed_studio
        ),
        StoryUi(
            id = "s_kids_1",
            username = "zylo_artclub",
            displayName = "Art Club",
            storyText = "Learn 3D purple origami in 60s! 🎨",
            sticker = "✨ Creative",
            previewRes = R.drawable.img_ai_avatar
        )
    )

    val sampleFeed = listOf(
        FeedItemUi(
            id = "feed_1",
            authorName = "Aarav Sharma",
            authorHandle = "aarav_fx",
            isFriend = true,
            isCloseFriend = true,
            isKidsSafe = true,
            mediaType = "photo",
            imageRes = R.drawable.img_feed_rooftop,
            caption = "Golden hour rooftop vibes with the squad! Purple lights hit different 💜✨",
            hashtags = listOf("zylo", "rooftop", "purplevibes", "sunset"),
            musicTitle = "Hawaon Mein • Aarav Beats",
            collabPartner = "meera_beats",
            productTag = "ZYLO Lavender Oversized Hoodie",
            productPrice = "₹1,499",
            stickerLabel = "📍 Mumbai Rooftop",
            addYoursPrompt = "Your Weekend Squad",
            likesCount = 1284,
            comments = listOf(
                CommentUi("c1", "meera_beats", "Best evening ever!! 💜"),
                CommentUi("c2", "kabir_lens", "Those lights look cinematic 🔥")
            ),
            isFollowed = true
        ),
        FeedItemUi(
            id = "feed_2",
            authorName = "Meera Kapoor",
            authorHandle = "meera_beats",
            isFriend = true,
            isCloseFriend = true,
            isKidsSafe = true,
            mediaType = "video",
            imageRes = R.drawable.img_feed_studio,
            caption = "Cooking a fresh synth-pop track in the Sonic Sanctuary 🎹🎧 Tap to listen!",
            hashtags = listOf("music", "synthpop", "studio", "zylo"),
            musicTitle = "Midnight Purple Synth • NeonPulse",
            collabPartner = null,
            productTag = "Neon Studio Headphones Pro",
            productPrice = "₹4,999",
            stickerLabel = "🎵 Now Playing",
            addYoursPrompt = "Show Your Setup",
            likesCount = 3420,
            comments = listOf(
                CommentUi("c3", "aarav_fx", "Drop this reel audio ASAP!")
            ),
            isFollowed = true,
            durationLabel = "0:42"
        ),
        FeedItemUi(
            id = "feed_3",
            authorName = "ZYLO Creators",
            authorHandle = "zylo_official",
            isFriend = false,
            isCloseFriend = false,
            isKidsSafe = true,
            mediaType = "reel",
            imageRes = R.drawable.img_zylo_tv_banner,
            caption = "Inside ZYLO TV's futuristic violet stage — watch creators go live & remix!",
            hashtags = listOf("zylotv", "creators", "remix", "trending"),
            musicTitle = "Electric Lavender • DJ Zara",
            collabPartner = "zara_live",
            productTag = null,
            productPrice = null,
            stickerLabel = "✨ Add Yours",
            addYoursPrompt = "Your Creator Dream",
            likesCount = 8910,
            comments = listOf(
                CommentUi("c4", "rohan_tech", "ZYLO TV looks next level! 🚀")
            ),
            durationLabel = "0:19"
        ),
        FeedItemUi(
            id = "feed_4",
            authorName = "Science & Art Lab",
            authorHandle = "zylo_artclub",
            isFriend = false,
            isCloseFriend = false,
            isKidsSafe = true,
            mediaType = "reel",
            imageRes = R.drawable.img_ai_avatar,
            caption = "Meet ZYLO's creative study orb! Build cool 3D art & study smarter 📚💜",
            hashtags = listOf("padhai", "kids", "art", "creative"),
            musicTitle = "Study Lo-Fi Rain • ChillCraft",
            collabPartner = null,
            productTag = null,
            productPrice = null,
            stickerLabel = "📚 Study Buddy",
            addYoursPrompt = null,
            likesCount = 2150,
            comments = listOf(
                CommentUi("c5", "ananya_draws", "So cute and helpful for revision!")
            ),
            isTrialReel = true,
            durationLabel = "0:31"
        )
    )

    val sampleTvShows = listOf(
        ZyloTvShow("tv_1", "Neon Nights: Creator Unplugged", "@zara_live", "Music", "18:40", "14.2K watching", R.drawable.img_zylo_tv_banner),
        ZyloTvShow("tv_2", "Beatmaking in 15 Minutes", "@meera_beats", "Studio", "15:12", "8.6K watching", R.drawable.img_feed_studio),
        ZyloTvShow("tv_3", "Rooftop Sunset Acoustic Set", "@aarav_fx", "Lifestyle", "22:05", "5.1K watching", R.drawable.img_feed_rooftop)
    )

    val sampleNotifications = listOf(
        NotificationUi("n1", "aarav_fx liked your reel", "Purple Haze Rooftop • 2m ago", "Likes", "2m", true),
        NotificationUi("n2", "meera_beats invited you to a Collab Post", "Accept collab invite to co-author", "Collab", "14m", true),
        NotificationUi("n3", "zara_live is LIVE now on ZYLO TV", "Acoustic Night Q&A started", "Live", "32m", true),
        NotificationUi("n4", "kabir_lens commented: \"Fire edits!\"", "Reply or restrict comment", "Comments", "1h", false),
        NotificationUi("n5", "ananya_draws started following you", "Follow back to connect", "Follows", "3h", false)
    )
}
