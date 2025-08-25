package com.falahlab.fencedroute.model

data class UserModel(

    val email: String = "",
    val password: String = "",
    val username: String = "",
    val name: String = "",
    val bio: String = "",
    val imageUrl: String = "",
    val uid: String = "",
    val address: String= "",
    val mobileNumber: String = "",
    var lastMessage: String? = null,
    var lastMessageTimestamp: Long = 0L,
    val isOnline: Boolean = false,
    var hasUnseenMessages: Boolean = false


)
