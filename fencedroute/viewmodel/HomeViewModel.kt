package com.falahlab.fencedroute.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.*
import com.falahlab.fencedroute.model.CachedPost
import com.falahlab.fencedroute.model.CommentModel
import com.falahlab.fencedroute.model.PostModel
import com.falahlab.fencedroute.model.UserModel
import com.falahlab.fencedroute.utils.deleteImageFromTebi
import com.google.firebase.database.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch

sealed class PostsUiState {
    object Loading : PostsUiState()
    data class Success(val data: List<Pair<PostModel, UserModel>>) : PostsUiState()
    data class Error(val message: String) : PostsUiState()
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseDatabase.getInstance()
    private val postRef = db.getReference("posts")
    private val usersRef = db.getReference("users")

    private val _postsState = MutableLiveData<PostsUiState>()
    val postsState: LiveData<PostsUiState> = _postsState

    private val _commentsMap = mutableMapOf<String, MutableLiveData<List<CommentModel>>>()

    private val gson = Gson()
    private val context = application.applicationContext

    init {
        try {
            db.setPersistenceEnabled(true)
        } catch (e: Exception) {
            Log.w("HomeViewModel", "Persistence already enabled")
        }

        // Load cached posts instantly
        val cachedPosts = loadCachedPosts()
        if (cachedPosts.isNotEmpty()) {
            _postsState.value = PostsUiState.Success(cachedPosts)
        } else {
            _postsState.value = PostsUiState.Loading
        }

        // Fetch fresh posts
        fetchPostsAndUsers()
    }

    /** Cache Handling **/
    private fun saveCachedPosts(posts: List<Pair<PostModel, UserModel>>) {
        val cached = posts.take(5).map { CachedPost(it.first, it.second) }
        val json = gson.toJson(cached)
        val prefs = context.getSharedPreferences("cached_posts", Context.MODE_PRIVATE)
        prefs.edit().putString("recent_posts", json).apply()
    }

    private fun loadCachedPosts(): List<Pair<PostModel, UserModel>> {
        val prefs = context.getSharedPreferences("cached_posts", Context.MODE_PRIVATE)
        val json = prefs.getString("recent_posts", null) ?: return emptyList()
        val type = object : TypeToken<List<CachedPost>>() {}.type
        return try {
            gson.fromJson<List<CachedPost>>(json, type).map { it.post to it.user }
        } catch (e: Exception) {
            emptyList()
        }
    }


    /** Fetch posts + user data **/
    private fun fetchPostsAndUsers() {
        postRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val postsList = mutableListOf<PostModel>()

                for (userPostsSnapshot in snapshot.children) {
                    for (postSnapshot in userPostsSnapshot.children) {
                        val post = postSnapshot.getValue(PostModel::class.java)
                        if (post != null) {
                            post.postId = postSnapshot.key ?: ""
                            postsList.add(post)
                        }
                    }
                }

                if (postsList.isEmpty()) {
                    _postsState.value = PostsUiState.Success(emptyList())
                    return
                }

                val sortedPosts = postsList.sortedByDescending { it.timeStamp.toLongOrNull() ?: 0L }

                usersRef.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(usersSnapshot: DataSnapshot) {
                        val userMap = usersSnapshot.children.associate { snap ->
                            snap.key!! to (snap.getValue(UserModel::class.java) ?: UserModel())
                        }

                        val result = sortedPosts.mapNotNull { post ->
                            userMap[post.userId]?.let { user -> post to user }
                        }

                        val finalSorted = result.sortedByDescending { it.first.timeStamp.toLongOrNull() ?: 0L }
                        _postsState.value = PostsUiState.Success(finalSorted)

                        // Save top 5 posts to cache
                        saveCachedPosts(finalSorted)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        _postsState.value = PostsUiState.Error(error.message)
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                _postsState.value = PostsUiState.Error(error.message)
            }
        })
    }

    /** Likes, comments, and other existing functions remain unchanged **/

    fun toggleLike(postUserId: String, postId: String, currentUserId: String) {
        val likesRef = postRef.child(postUserId).child(postId).child("likes")
        likesRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result {
                val likesMap = currentData.getValue(object : GenericTypeIndicator<MutableMap<String, Boolean>>() {})
                    ?: mutableMapOf()
                if (likesMap.containsKey(currentUserId)) {
                    likesMap.remove(currentUserId)
                } else {
                    likesMap[currentUserId] = true
                }
                currentData.value = likesMap
                return Transaction.success(currentData)
            }
            override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) {
                error?.let { Log.e("Firebase", "toggleLike error: ${it.message}") }
            }
        })
    }

    fun postComment(postUserId: String, postId: String, userId: String, userName: String, comment: String) {
        val commentId = db.reference.push().key ?: return
        val commentData = CommentModel(userId, userName, comment, System.currentTimeMillis().toString())
        postRef.child(postUserId).child(postId).child("comments").child(commentId)
            .setValue(commentData)
    }

    fun getCommentsLive(postUserId: String, postId: String): LiveData<List<CommentModel>> {
        val key = "$postUserId/$postId"
        if (!_commentsMap.containsKey(key)) {
            val liveData = MutableLiveData<List<CommentModel>>()
            _commentsMap[key] = liveData
            val ref = postRef.child(postUserId).child(postId).child("comments")
            ref.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val comments = snapshot.children.mapNotNull { it.getValue(CommentModel::class.java) }
                    liveData.postValue(comments.sortedBy { it.timeStamp.toLongOrNull() ?: 0L })
                }
                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseLog", "Listener cancelled: ${error.message}")
                }
            })
        }
        return _commentsMap[key]!!
    }

    fun getUser(userId: String): LiveData<UserModel> {
        val userLiveData = MutableLiveData<UserModel>()
        usersRef.child(userId).get().addOnSuccessListener { snapshot ->
            snapshot.getValue(UserModel::class.java)?.let { userLiveData.value = it }
        }
        return userLiveData
    }

    fun deletePost(postUserId: String, postId: String) {
        val postPath = postRef.child(postUserId).child(postId)
        postPath.get().addOnSuccessListener { snapshot ->
            val post = snapshot.getValue(PostModel::class.java)
            val imageUrl = post?.image
            postPath.removeValue().addOnSuccessListener {
                Log.d("HomeViewModel", "Post deleted successfully")
                imageUrl?.let { url ->
                    val fileKey = url.substringAfter("postpictures/")
                    viewModelScope.launch { deleteImageFromTebi(fileKey) }
                }
            }
        }
    }

    fun updatePost(postUserId: String, postId: String, updatedPost: PostModel, onComplete: (Boolean) -> Unit) {
        postRef.child(postUserId).child(postId).setValue(updatedPost)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
