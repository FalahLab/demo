package com.falahlab.fencedroute.viewmodel

import androidx.lifecycle.*
import com.falahlab.fencedroute.model.UserModel
import com.google.firebase.database.*
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FriendsViewModel : ViewModel() {

    private val db = FirebaseDatabase.getInstance().getReference("users")
    private val firestore = FirebaseFirestore.getInstance()

    private val _followers = MutableLiveData<List<UserModel>>()
    val followers: LiveData<List<UserModel>> = _followers

    private val _following = MutableLiveData<List<UserModel>>()
    val following: LiveData<List<UserModel>> = _following

    fun fetchFollowers(uid: String) {
        firestore.collection("followers").document(uid)
            .addSnapshotListener { snapshot, _ ->
                val ids = snapshot?.get("followersIds") as? List<String> ?: emptyList()
                fetchUsersByIds(ids) { users ->
                    _followers.postValue(users)
                }
            }
    }

    fun fetchFollowing(uid: String) {
        firestore.collection("following").document(uid)
            .addSnapshotListener { snapshot, _ ->
                val ids = snapshot?.get("followingIds") as? List<String> ?: emptyList()
                fetchUsersByIds(ids) { users ->
                    _following.postValue(users)
                }
            }
    }

    private fun fetchUsersByIds(ids: List<String>, callback: (List<UserModel>) -> Unit) {
        val result = mutableListOf<UserModel>()
        if (ids.isEmpty()) {
            callback(emptyList())
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val tasks = ids.map { id ->
                val task = db.child(id).get()
                task to id
            }

            for ((task, id) in tasks) {
                try {
                    val snap = task.await()
                    val user = snap.getValue(UserModel::class.java)
                    user?.let { result.add(it) }
                } catch (_: Exception) {
                    // skip
                }
            }

            callback(result)
        }
    }

    fun followUser(targetUserId: String, currentUserId: String) {
        val firestoreDb = FirebaseFirestore.getInstance()
        val followingRef = firestoreDb.collection("following").document(currentUserId)
        val followersRef = firestoreDb.collection("followers").document(targetUserId)

        followingRef.update("followingIds", FieldValue.arrayUnion(targetUserId))
        followersRef.update("followersIds", FieldValue.arrayUnion(currentUserId))
    }

    fun unfollowUser(targetUserId: String, currentUserId: String) {
        val firestoreDb = FirebaseFirestore.getInstance()
        val followingRef = firestoreDb.collection("following").document(currentUserId)
        val followersRef = firestoreDb.collection("followers").document(targetUserId)

        followingRef.update("followingIds", FieldValue.arrayRemove(targetUserId))
        followersRef.update("followersIds", FieldValue.arrayRemove(currentUserId))
    }



}
