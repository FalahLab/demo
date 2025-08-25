package com.falahlab.fencedroute.model

data class CachedPost(
    val post: PostModel = PostModel(),
    val user: UserModel = UserModel()
)
