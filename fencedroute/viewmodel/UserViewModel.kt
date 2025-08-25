package com.falahlab.fencedroute.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.*
import com.falahlab.fencedroute.model.PostModel
import com.falahlab.fencedroute.model.UserModel
import com.google.firebase.Firebase
import com.google.firebase.database.*
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class CachedPost(val post: PostModel = PostModel())

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val db = FirebaseDatabase.getInstance()
    private val postRef = db.getReference("posts")
    private val userRef = db.getReference("users")
    private val gson = Gson()

    private val _posts = MutableLiveData(listOf<PostModel>())
    val posts: LiveData<List<PostModel>> get() = _posts

    private val _followersList = MutableLiveData(listOf<String>())
    val followersList: LiveData<List<String>> get() = _followersList

    private val _followingList = MutableLiveData(listOf<String>())
    val followingList: LiveData<List<String>> get() = _followingList

    private val _users = MutableLiveData(UserModel())
    val users: LiveData<UserModel> get() = _users

    val firestoreDb = Firebase.firestore

    /** ------------------- Cached Posts Handling ------------------- **/
    private fun saveCachedPosts(posts: List<PostModel>) {
        val cached = posts.take(5).map { CachedPost(it) }
        val json = gson.toJson(cached)
        val prefs = context.getSharedPreferences("user_cached_posts", Context.MODE_PRIVATE)
        prefs.edit().putString("recent_posts", json).apply()
    }

    private fun loadCachedPosts(): List<PostModel> {
        val prefs = context.getSharedPreferences("user_cached_posts", Context.MODE_PRIVATE)
        val json = prefs.getString("recent_posts", null) ?: return emptyList()
        val type = object : TypeToken<List<CachedPost>>() {}.type
        return try {
            gson.fromJson<List<CachedPost>>(json, type).map { it.post }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** ------------------- Fetch User Info ------------------- **/
    fun fetchUsers(uid: String) {
        userRef.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(UserModel::class.java)
                _users.postValue(user!!)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    /** ------------------- Fetch Posts ------------------- **/
    fun fetchPosts(uid: String) {
        // Load cached posts instantly
        val cached = loadCachedPosts()
        if (cached.isNotEmpty()) _posts.postValue(cached)

        val userPostsRef = postRef.child(uid)
        userPostsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val postList = mutableListOf<PostModel>()
                for (postSnapshot in snapshot.children) {
                    val post = postSnapshot.getValue(PostModel::class.java)
                    if (post != null) postList.add(post)
                }
                _posts.postValue(postList)
                // Save top 5 posts to cache
                saveCachedPosts(postList)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    /** ------------------- Follow / Unfollow ------------------- **/
    fun followUsers(userId: String, currentUserId: String) {
        val ref = firestoreDb.collection("following").document(currentUserId)
        val followerRef = firestoreDb.collection("followers").document(userId)
        ref.update("followingIds", FieldValue.arrayUnion(userId))
        followerRef.update("followersIds", FieldValue.arrayUnion(currentUserId))
    }

    fun isFollowing(currentUserId: String, targetUserId: String, onResult: (Boolean) -> Unit) {
        firestoreDb.collection("following").document(currentUserId)
            .get()
            .addOnSuccessListener { document ->
                val followingIds = document.get("followingIds") as? List<String> ?: emptyList()
                onResult(followingIds.contains(targetUserId))
            }
            .addOnFailureListener { onResult(false) }
    }

    fun unfollowUser(userId: String, currentUserId: String) {
        val ref = firestoreDb.collection("following").document(currentUserId)
        val followerRef = firestoreDb.collection("followers").document(userId)
        ref.update("followingIds", FieldValue.arrayRemove(userId))
        followerRef.update("followersIds", FieldValue.arrayRemove(currentUserId))
    }

    /** ------------------- Followers / Following ------------------- **/
    fun getfollowers(userId: String) {
        firestoreDb.collection("followers").document(userId)
            .addSnapshotListener { value, _ ->
                val followersIds = value?.get("followersIds") as? List<String> ?: listOf()
                _followersList.postValue(followersIds)
            }
    }

    fun getfollowing(userId: String) {
        firestoreDb.collection("following").document(userId)
            .addSnapshotListener { value, _ ->
                val followingIds = value?.get("followingIds") as? List<String> ?: listOf()
                _followingList.postValue(followingIds)
            }
    }
}
