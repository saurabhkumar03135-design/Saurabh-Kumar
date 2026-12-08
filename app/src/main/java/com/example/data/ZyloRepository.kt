package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ZyloRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> safeSnapshotFlow(path: String, upstream: Flow<T>): Flow<T> =
        upstream.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser != null) {
                handleFirestoreError(toLog, OperationType.LIST, path)
            }
            throw error
        }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            safeSnapshotFlow(
                path,
                db.collection("users").document(userId)
                    .snapshots()
                    .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    fun observePosts(userId: String): Flow<List<UserPost>> = flow {
        val path = "users/$userId/posts"
        emitAll(
            safeSnapshotFlow(
                path,
                db.collection("users").document(userId).collection("posts")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(UserPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    fun observeSavedItems(userId: String): Flow<List<SavedItem>> = flow {
        val path = "users/$userId/savedItems"
        emitAll(
            safeSnapshotFlow(
                path,
                db.collection("users").document(userId).collection("savedItems")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(SavedItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    fun observeVaultItems(userId: String): Flow<List<VaultItem>> = flow {
        val path = "users/$userId/vaultItems"
        emitAll(
            safeSnapshotFlow(
                path,
                db.collection("users").document(userId).collection("vaultItems")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(VaultItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    fun observeHighlights(userId: String): Flow<List<StoryHighlight>> = flow {
        val path = "users/$userId/highlights"
        emitAll(
            safeSnapshotFlow(
                path,
                db.collection("users").document(userId).collection("highlights")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(StoryHighlight::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    fun observeConversations(userId: String): Flow<List<ChatThread>> = flow {
        val path = "users/$userId/conversations"
        emitAll(
            safeSnapshotFlow(
                path,
                db.collection("users").document(userId).collection("conversations")
                    .orderBy("updatedAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    fun observeMessages(userId: String, chatId: String): Flow<List<ChatMessage>> = flow {
        val path = "users/$userId/conversations/$chatId/messages"
        emitAll(
            safeSnapshotFlow(
                path,
                db.collection("users").document(userId)
                    .collection("conversations").document(chatId)
                    .collection("messages")
                    .orderBy("createdAt", Query.Direction.ASCENDING)
                    .snapshots()
                    .map { it.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    suspend fun ensureUserInitialized(defaultDisplayName: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val safeName = defaultDisplayName.ifBlank { "Zylo Creator" }.take(50)
                val safeUsername = safeName.lowercase()
                    .replace(Regex("[^a-z0-9_]"), "_")
                    .trim('_')
                    .ifBlank { "zylo_user" }
                    .take(24)
                val profilePayload = mapOf(
                    "userId" to uid,
                    "username" to safeUsername,
                    "displayName" to safeName,
                    "bio" to "Living in purple vibes ✨ #ZYLO",
                    "statusText" to "Vibing on ZYLO",
                    "noteText" to "Drop a hi! 👋",
                    "accountMode" to "personal",
                    "darkMode" to false,
                    "padhaiMode" to false,
                    "kidsMode" to false,
                    "mummyPapaMode" to false,
                    "privateAccount" to false,
                    "activityStatus" to true,
                    "storySharing" to true,
                    "zyloCoins" to 250L,
                    "closeFriends" to listOf("aarav_fx", "meera_beats"),
                    "restrictedUsers" to emptyList<String>(),
                    "blockedUsers" to emptyList<String>(),
                    "mutedUsers" to emptyList<String>(),
                    "vaultPin" to "1234",
                    "parentPin" to "0000",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(profilePayload).await()
                seedDefaultConversations(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun seedDefaultConversations(uid: String) {
        val seeds = listOf(
            Triple("chat_aarav", "Aarav Sharma", "dm") to ("aarav_fx" to "Hey! Saw your rooftop reel 🔥"),
            Triple("chat_squad", "ZYLO Purple Squad", "group") to ("squad_group" to "Meera: Studio session at 8 PM!"),
            Triple("chat_channel", "ZYLO Creators Hub", "channel") to ("zylo_official" to "New Trial Reels & Remix features live!"),
            Triple("chat_offline", "Nearby Mesh Chat", "offline") to ("mesh_peer" to "Ready for Bina Internet Chat")
        )
        for ((idTitleType, handleMsg) in seeds) {
            val (chatId, title, type) = idTitleType
            val (handle, msg) = handleMsg
            val convRef = db.collection("users").document(uid).collection("conversations").document(chatId)
            val convData = mapOf(
                "userId" to uid,
                "title" to title,
                "handle" to handle,
                "threadType" to type,
                "lastMessage" to msg,
                "memberCount" to if (type == "group") 6L else if (type == "channel") 1240L else 2L,
                "offlineQueueCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            convRef.set(convData).await()
            convRef.collection("messages").document("seed_msg_1").set(
                mapOf(
                    "userId" to uid,
                    "chatId" to chatId,
                    "senderName" to title,
                    "body" to msg,
                    "fromSelf" to false,
                    "offlinePending" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val payload = fields.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createPost(
        authorName: String,
        authorHandle: String,
        caption: String,
        mediaType: String,
        mediaUri: String?,
        filterName: String?,
        musicTitle: String?,
        collabPartner: String?,
        productTag: String?,
        stickerLabel: String?,
        addYoursPrompt: String?,
        hashtags: List<String>,
        trialReel: Boolean
    ): Result<Unit> {
        var docPath = "users/unknown/posts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("posts").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "authorName" to authorName.ifBlank { "Zylo Creator" }.take(50),
                "authorHandle" to authorHandle.ifBlank { "zylo_user" }.take(35),
                "caption" to caption.take(500),
                "mediaType" to mediaType,
                "mediaUri" to mediaUri?.take(600),
                "filterName" to filterName?.take(40),
                "musicTitle" to musicTitle?.take(80),
                "collabPartner" to collabPartner?.take(50)?.ifBlank { null },
                "productTag" to productTag?.take(80)?.ifBlank { null },
                "stickerLabel" to stickerLabel?.take(60)?.ifBlank { null },
                "addYoursPrompt" to addYoursPrompt?.take(80)?.ifBlank { null },
                "hashtags" to hashtags.take(15).map { it.take(55) },
                "pinned" to false,
                "archived" to false,
                "trialReel" to trialReel,
                "reposted" to false,
                "likesCount" to 1L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePostFlags(postId: String, updates: Map<String, Any>): Result<Unit> {
        var docPath = "users/unknown/posts/$postId"
        return try {
            val uid = requireUserId()
            require(postId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("posts").document(postId)
            docPath = ref.path
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveItem(postId: String, title: String, authorHandle: String, collectionName: String): Result<Unit> {
        var docPath = "users/unknown/savedItems"
        return try {
            val uid = requireUserId()
            val safeId = postId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank { "saved_item" }
            val ref = db.collection("users").document(uid).collection("savedItems").document(safeId)
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "postId" to postId.take(120),
                    "title" to title.ifBlank { "Saved Post" }.take(100),
                    "authorHandle" to authorHandle.ifBlank { "zylo" }.take(40),
                    "collectionName" to collectionName.ifBlank { "Favorites" }.take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addVaultItem(title: String, body: String, category: String): Result<Unit> {
        var docPath = "users/unknown/vaultItems"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("vaultItems").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(80).ifBlank { "Secret Note" },
                    "secretBody" to body.trim().take(1000).ifBlank { "..." },
                    "category" to category.trim().take(30).ifBlank { "Note" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVaultItem(vaultId: String): Result<Unit> {
        var docPath = "users/unknown/vaultItems/$vaultId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("vaultItems").document(vaultId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStoryHighlight(
        title: String,
        storyText: String,
        sticker: String?,
        music: String?,
        closeFriendsOnly: Boolean,
        addYoursPrompt: String?
    ): Result<Unit> {
        var docPath = "users/unknown/highlights"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("highlights").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(40).ifBlank { "Story" },
                "storyText" to storyText.trim().take(200),
                "sticker" to sticker?.take(60)?.ifBlank { null },
                "music" to music?.take(80)?.ifBlank { null },
                "closeFriendsOnly" to closeFriendsOnly,
                "addYoursPrompt" to addYoursPrompt?.take(80)?.ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createConversation(title: String, handle: String, threadType: String): Result<String> {
        var docPath = "users/unknown/conversations"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("conversations").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(60).ifBlank { "New Chat" },
                    "handle" to handle.trim().take(40).ifBlank { "zylo_friend" },
                    "threadType" to threadType,
                    "lastMessage" to "Started a new $threadType",
                    "memberCount" to if (threadType == "group") 4L else if (threadType == "channel") 120L else 2L,
                    "offlineQueueCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chatId: String,
        senderName: String,
        body: String,
        mediaUri: String? = null,
        offlinePending: Boolean = false
    ): Result<Unit> {
        var docPath = "users/unknown/conversations/$chatId/messages"
        return try {
            val uid = requireUserId()
            val convRef = db.collection("users").document(uid).collection("conversations").document(chatId)
            val msgRef = convRef.collection("messages").document()
            docPath = msgRef.path
            val msgPayload = mapOf(
                "userId" to uid,
                "chatId" to chatId,
                "senderName" to senderName.take(50).ifBlank { "You" },
                "body" to body.trim().take(1000).ifBlank { "📷 Photo" },
                "mediaUri" to mediaUri?.take(600),
                "fromSelf" to true,
                "offlinePending" to offlinePending,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            msgRef.set(msgPayload).await()
            convRef.update(
                mapOf(
                    "lastMessage" to body.trim().take(300).ifBlank { "📷 Photo sent" },
                    "offlineQueueCount" to if (offlinePending) FieldValue.increment(1) else 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ZyloRepo", "Send message failed", e)
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncOfflineMessages(chatId: String, messageIds: List<String>): Result<Unit> {
        var docPath = "users/unknown/conversations/$chatId"
        return try {
            val uid = requireUserId()
            val convRef = db.collection("users").document(uid).collection("conversations").document(chatId)
            docPath = convRef.path
            for (msgId in messageIds) {
                convRef.collection("messages").document(msgId).update("offlinePending", false).await()
            }
            convRef.update(
                mapOf(
                    "offlineQueueCount" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
