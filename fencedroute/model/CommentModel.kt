package com.falahlab.fencedroute.model

data class CommentModel(
    val commentId: String = "",
    val parentCommentId: String? = null,
    val userId: String = "",
    val userName: String = "",
    val text: String = "",
    val timeStamp: String = "",
)
