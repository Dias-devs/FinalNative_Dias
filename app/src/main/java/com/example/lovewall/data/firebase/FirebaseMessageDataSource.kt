package com.example.lovewall.data.firebase

import com.example.lovewall.domain.model.LoveMessage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseMessageDataSource @Inject constructor(
    db: FirebaseDatabase,
    private val auth: FirebaseAuth
) {
    private val wallRef: DatabaseReference = db.getReference("wallMessages")
    private val likesRef: DatabaseReference = db.getReference("likes")
    private val usersRef: DatabaseReference = db.getReference("users")

    fun observeWallMessages(): Flow<List<LoveMessage>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(FirebaseLoveMessage::class.java) }
                    .map {
                        LoveMessage(
                            id = it.id,
                            text = it.text,
                            authorUid = it.authorUid,
                            authorName = it.authorName,
                            createdAt = it.createdAt,
                            likeCount = it.likeCount,
                            tags = it.tags
                        )
                    }
                    .sortedByDescending { it.createdAt }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        wallRef.addValueEventListener(listener)
        awaitClose { wallRef.removeEventListener(listener) }
    }

    fun observeFavorites(uid: String): Flow<Set<String>> = callbackFlow {
        val favRef = usersRef.child(uid).child("favorites")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val set = snapshot.children.mapNotNull { it.key }.toSet()
                trySend(set)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        favRef.addValueEventListener(listener)
        awaitClose { favRef.removeEventListener(listener) }
    }

    suspend fun createMessage(text: String, tags: List<String>) {
        val user = auth.currentUser ?: throw IllegalStateException("Not logged in")
        val id = wallRef.push().key ?: throw IllegalStateException("No key")
        val now = System.currentTimeMillis()
        val msg = FirebaseLoveMessage(
            id = id,
            text = text,
            authorUid = user.uid,
            authorName = user.email ?: "Anonymous",
            createdAt = now,
            likeCount = 0,
            tags = tags
        )
        wallRef.child(id).setValue(msg).await()
        usersRef.child(user.uid).child("myMessages").child(id).setValue(true).await()
    }

    suspend fun deleteMessage(messageId: String) {
        val user = auth.currentUser ?: throw IllegalStateException("Not logged in")
        wallRef.child(messageId).removeValue().await()
        usersRef.child(user.uid).child("myMessages").child(messageId).removeValue().await()
        likesRef.child(messageId).child(user.uid).removeValue().await()
    }

    suspend fun toggleLike(messageId: String) {
        val user = auth.currentUser ?: throw IllegalStateException("Not logged in")
        val uid = user.uid
        val userLikeRef = likesRef.child(messageId).child(uid)
        val snap = userLikeRef.get().await()

        val msgRef = wallRef.child(messageId)
        val msgSnap = msgRef.get().await()
        val current = msgSnap.getValue(FirebaseLoveMessage::class.java) ?: return

        if (snap.exists()) {
            // unlike
            userLikeRef.removeValue().await()
            msgRef.child("likeCount").setValue((current.likeCount - 1).coerceAtLeast(0)).await()
        } else {
            // like
            userLikeRef.setValue(true).await()
            msgRef.child("likeCount").setValue(current.likeCount + 1).await()
        }
    }

    suspend fun toggleFavorite(messageId: String) {
        val user = auth.currentUser ?: throw IllegalStateException("Not logged in")
        val favRef = usersRef.child(user.uid).child("favorites").child(messageId)
        val snap = favRef.get().await()
        if (snap.exists()) favRef.removeValue().await() else favRef.setValue(true).await()
    }
}