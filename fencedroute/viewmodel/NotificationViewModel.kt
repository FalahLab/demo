package com.falahlab.fencedroute.viewmodel

import android.util.Log
import androidx.lifecycle.*
import com.falahlab.fencedroute.model.CommentModel
import com.falahlab.fencedroute.model.NotificationModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class NotificationViewModel : ViewModel() {

    private val db = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val notiRef = db.getReference("notifications")
    private val userRef = db.getReference("users")

    private val _notifications = MutableLiveData<List<NotificationModel>>()
    val notifications: LiveData<List<NotificationModel>> = _notifications

    private val currentUserId = auth.currentUser?.uid
    private val activeListeners = mutableMapOf<String, Any>()
    private val usernameCache = ConcurrentHashMap<String, String>()
    private val lastNotificationMap = mutableMapOf<String, Long>()
    private val _unseenCount = MutableLiveData<Int>()
    val unseenCount: LiveData<Int> = _unseenCount


    init {
        listenToNotifications()
        listenToFollowers()
        listenToLikesAndComments()
    }

    override fun onCleared() {
        super.onCleared()
        activeListeners.forEach { (key, listener) ->
            if (listener is ValueEventListener) db.reference.removeEventListener(listener)
            if (listener is ChildEventListener) db.reference.removeEventListener(listener)
        }
        activeListeners.clear()
    }

    private fun listenToNotifications() {
        currentUserId?.let { uid ->
            notiRef.child(uid).addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<NotificationModel>()
                    var unseen = 0
                    for (child in snapshot.children) {
                        child.getValue(NotificationModel::class.java)?.let  { model ->
                            list.add(model)
                            if (!model.seen) unseen++
                        }
                    }
                    _notifications.postValue(list.sortedByDescending { it.timeStamp.toLongOrNull() ?: 0L })
                    _unseenCount.postValue(unseen)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("NotificationViewModel", "Notifications listener cancelled: ${error.message}")
                }
            })
        }
    }
    fun markNotificationAsSeen(notification: NotificationModel) {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance().getReference("notifications")

        db.child(currentUserId).child(notification.id ?: return)
            .child("seen").setValue(true)
    }

    private fun shouldAllowNotification(key: String): Boolean {
        val now = System.currentTimeMillis()
        val last = lastNotificationMap[key] ?: 0L
        val allowed = now - last >= 1000
        Log.d("ThrottleCheck", "Key: $key | Allowed: $allowed | LastTime: $last | Now: $now")
        if (allowed) lastNotificationMap[key] = now
        return allowed
    }


    private fun addNotification(toUserId: String, model: NotificationModel) {
        val key = "${model.fromUserId}_${model.type}_${model.postId ?: ""}"

        val notificationQuery = notiRef.child(toUserId)
            .orderByChild("fromUserId")
            .equalTo(model.fromUserId)

        notificationQuery.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val alreadyExists = snapshot.children.any { snap ->
                    val existing = snap.getValue(NotificationModel::class.java)
                    existing?.type == model.type && existing.postId == model.postId
                }

                if (alreadyExists) {
                    Log.d("AddNotification", "Duplicate detected. Skipping notification for key: $key")
                    return
                }

                val notiId = notiRef.child(toUserId).push().key ?: UUID.randomUUID().toString()
                val finalModel = model.copy(id = notiId)
                notiRef.child(toUserId).child(notiId).setValue(finalModel)
                    .addOnSuccessListener {
                        Log.d("AddNotification", "Notification added: $finalModel")
                    }
                    .addOnFailureListener {
                        Log.e("AddNotification", "Failed to add notification", it)
                    }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("AddNotification", "Notification check failed: ${error.message}")
            }
        })
    }



    private fun fetchUserName(uid: String, callback: (String) -> Unit) {
        usernameCache[uid]?.let {
            callback(it)
            return
        }

        userRef.child(uid).child("username")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.getValue(String::class.java) ?: "Unknown"
                    usernameCache[uid] = name
                    callback(name)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("NotificationViewModel", "Username fetch cancelled: ${error.message}")
                    callback("Unknown")
                }
            })
    }

    private fun listenToFollowers() {
        currentUserId?.let { uid ->
            firestore.collection("followers").addSnapshotListener { snapshots, error ->
                error?.let {
                    Log.e("NotificationViewModel", "Followers listener error: ${it.message}")
                    return@addSnapshotListener
                }

                snapshots?.documentChanges?.forEach { change ->
                    val toUserId = change.document.id
                    val followers = change.document.get("followersIds") as? List<String> ?: return@forEach
                    if (uid in followers && uid != toUserId) {
                        fetchUserName(uid) { userName ->
                            val model = NotificationModel(
                                type = "follow",
                                fromUserId = uid,
                                fromUserName = userName,
                                timeStamp = System.currentTimeMillis().toString()
                            )
                            addNotification(toUserId, model)
                        }
                    }
                }
            }
        }
    }

    private fun listenToLikesAndComments() {
        val postsRef = db.getReference("posts")

        val postListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val postUserId = snapshot.key ?: return

                snapshot.children.forEach { postSnap ->
                    val postId = postSnap.key ?: return@forEach
                    val likeKey = "$postId/likes"
                    val commentKey = "$postId/comments"

                    if (!activeListeners.containsKey(likeKey)) {
                        val likeListener = postSnap.child("likes").ref.addValueEventListener(object : ValueEventListener {
                            override fun onDataChange(snap: DataSnapshot) {
                                val likes = snap.children.mapNotNull { it.key }
                                    .filter { userId ->
                                        userId != currentUserId && userId != postUserId
                                    }

                                likes.forEach { userId ->
                                    Log.d("LikeDebug", "Processing like from userId: $userId")
                                    fetchUserName(userId) { userName ->
                                        Log.d("LikeDebug", "Fetched username: $userName for userId: $userId")

                                        val model = NotificationModel(
                                            type = "like",
                                            fromUserId = userId,
                                            fromUserName = userName,
                                            postId = postId,
                                            timeStamp = System.currentTimeMillis().toString()
                                        )
                                        addNotification(postUserId, model)
                                        Log.d("LikeDebug", "Notification sent for like from $userName to $postUserId")
                                    }
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                Log.e("LikeDebug", "Like listener cancelled: ${error.message}")
                            }
                        })
                        activeListeners[likeKey] = likeListener
                    }

                    if (!activeListeners.containsKey(commentKey)) {
                        val commentListener = postSnap.child("comments").ref.addChildEventListener(object : ChildEventListener {
                            override fun onChildAdded(commentSnap: DataSnapshot, previousChildName: String?) {
                                val comment = commentSnap.getValue(CommentModel::class.java) ?: return

                                if (comment.userId == postUserId || comment.userId == currentUserId) return

                                val model = NotificationModel(
                                    type = "comment",
                                    fromUserId = comment.userId,
                                    fromUserName = comment.userName ?: "Unknown",
                                    postId = postId,
                                    timeStamp = comment.timeStamp ?: System.currentTimeMillis().toString()
                                )
                                addNotification(postUserId, model)

                                if (comment.parentCommentId != null) {
                                    notifyParentCommenter(postSnap, comment, postId)
                                }
                            }

                            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
                            override fun onChildRemoved(snapshot: DataSnapshot) {}
                            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
                            override fun onCancelled(error: DatabaseError) {
                                Log.e("NotificationViewModel", "Comment listener error: ${error.message}")
                            }
                        })
                        activeListeners[commentKey] = commentListener
                    }
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationViewModel", "Post listener cancelled: ${error.message}")
            }
        }

        postsRef.addChildEventListener(postListener)
        activeListeners["posts"] = postListener
    }

    private fun notifyParentCommenter(postSnap: DataSnapshot, comment: CommentModel, postId: String) {
        val parentId = comment.parentCommentId ?: return

        postSnap.child("comments").child(parentId)
            .ref.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val parentComment = snapshot.getValue(CommentModel::class.java) ?: return

                    if (parentComment.userId == comment.userId || parentComment.userId == postSnap.key) return

                    val model = NotificationModel(
                        type = "reply",
                        fromUserId = comment.userId,
                        fromUserName = comment.userName ?: "Unknown",
                        postId = postId,
                        timeStamp = comment.timeStamp ?: System.currentTimeMillis().toString()
                    )
                    addNotification(parentComment.userId, model)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("NotificationViewModel", "Parent comment fetch failed: ${error.message}")
                }
            })
    }
}