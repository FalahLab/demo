package com.falahlab.fencedroute.viewmodel


import androidx.lifecycle.*
import com.falahlab.fencedroute.model.PostModel
import com.falahlab.fencedroute.model.UserModel
import com.google.firebase.database.*


class SearchViewModel : ViewModel() {


    private val db = FirebaseDatabase.getInstance()
    private val users = db.getReference("users")

    private var _users = MutableLiveData<List<UserModel>>()
    val userList: LiveData<List<UserModel>> = _users

    init {
        fetchusers {
            _users.value = it
        }
    }

    private fun fetchusers(onResult: (List<UserModel>) -> Unit) {
        users.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val result = mutableListOf<UserModel>()
                for (postSnapshot in snapshot.children) {
                    val post = postSnapshot.getValue(UserModel::class.java)
                result.add(post!!)
                }
                onResult(result)
            }

            override fun onCancelled(error: DatabaseError) {

            }


        })
    }




}