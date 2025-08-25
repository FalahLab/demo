package com.falahlab.fencedroute.model

data class PostModel(
    val id: String = "",
    var postId: String = "",
    val post: String = "",
    val image: String = "",
    val userId: String = "",
    val userName: String = "",
    val timeStamp: String = "",
    val bannerColor: String = "#FFFFFF",
    val fontSize:  Int = 60,

    val likes: Map<String, Boolean>? = null, // userId -> true
    val comments: Map<String, CommentModel>? = null
)
