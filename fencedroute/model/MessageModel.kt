package com.falahlab.fencedroute.model

data class MessageModel(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
    var seenBy: Map<String, Boolean> = emptyMap()

)
