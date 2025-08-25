package com.falahlab.fencedroute.model

data class NotificationModel(
    val id: String = "",
    val type: String = "", // follow, like, comment, reply
    val fromUserId: String = "",
    val fromUserName: String = "",
    val postId: String? = null,
    val timeStamp: String = "",
    val seen: Boolean = false,
    val compositeKey: String? = null
)
