package com.falahlab.fencedroute.model

data class GroupModel(
    val groupId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val lastMessage: String? = null,
    val lastMessageTimestamp: Long = 0L,
    val memberIds: Map<String, Boolean> = emptyMap(),
    val memberOnlineStatus: Map<String, Boolean> = emptyMap()

)
