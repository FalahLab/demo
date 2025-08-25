package com.falahlab.fencedroute.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falahlab.fencedroute.model.GroupModel
import com.falahlab.fencedroute.model.MessageModel
import com.falahlab.fencedroute.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()
    private val databaseRef = db.getReference("users")

    val currentUserId = auth.currentUser?.uid ?: ""

    private val _singleChats = MutableStateFlow<List<UserModel>>(emptyList())
    val singleChats: StateFlow<List<UserModel>> = _singleChats

    private val _groupChats = MutableStateFlow<List<GroupModel>>(emptyList())
    val groupChats: StateFlow<List<GroupModel>> = _groupChats

    private val _messages = MutableStateFlow<List<MessageModel>>(emptyList())
    val messages: StateFlow<List<MessageModel>> = _messages

    private val _chatMembers = MutableStateFlow<Map<String, UserModel>>(emptyMap())
    val chatMembers: StateFlow<Map<String, UserModel>> = _chatMembers

    private var currentChatId: String? = null
    private var isGroupChat = false
    private val messageListeners = mutableMapOf<String, ValueEventListener>()

    init {
        listenToSingleChats()
        listenToGroupChats()
    }

    fun onSingleChatClick(user: UserModel) {
        isGroupChat = false
        currentChatId = generateChatId(currentUserId, user.uid)
        listenToMessages(currentChatId!!)
        loadChatMember(user.uid) { userModel ->
            val updatedMap = _chatMembers.value.toMutableMap()
            updatedMap[userModel.uid] = userModel
            _chatMembers.value = updatedMap
        }
    }
    private fun loadChatMember(uid: String, onResult: (UserModel) -> Unit) {
        db.getReference("users").child(uid).get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(UserModel::class.java)
                if (user != null) {
                    onResult(user)
                } else {
                    Log.e("ChatVM", "User not found for uid: $uid")
                }
            }
            .addOnFailureListener { e ->
                Log.e("ChatVM", "Failed to load user $uid: ${e.message}")
            }
    }

    fun onGroupChatClick(group: GroupModel) {
        isGroupChat = true
        currentChatId = group.groupId
        listenToMessages(currentChatId!!)
        loadGroupMembers(group.memberIds.keys)
    }

    fun listenToMessages(chatId: String) {
        currentChatId = chatId

        db.getReference("chats").child(chatId).child("messages")
            .orderByChild("timestamp")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<MessageModel>()
                    for (snap in snapshot.children) {
                        val msg = snap.getValue(MessageModel::class.java)
                        if (msg != null) list.add(msg)
                    }
                    _messages.value = list
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("ChatVM", "Error listening to messages: ${error.message}")
                }
            })
    }

    fun loadGroupMembers(uids: Set<String>) {
        if (uids.isEmpty()) return

        db.getReference("users").get().addOnSuccessListener { snapshot ->
            val map = mutableMapOf<String, UserModel>()
            uids.forEach { uid ->
                snapshot.child(uid).getValue(UserModel::class.java)?.let { user ->
                    map[uid] = user
                }
            }
            if (!map.containsKey(currentUserId)) {
                viewModelScope.launch {
                    getCurrentUserSuspend()?.let { map[it.uid] = it }
                }
            }
            _chatMembers.value = map
        }.addOnFailureListener {
            Log.e("ChatVM", "Error loading group members: ${it.message}")
        }
    }

    fun updateSingleChatMember(user: UserModel) {
        _chatMembers.value = mapOf(user.uid to user)
    }

    fun sendMessage(text: String) {
        val chatId = currentChatId ?: return
        val msgId = db.getReference("chats").child(chatId).child("messages").push().key ?: return

        val participants = if (isGroupChat) {
            _chatMembers.value.keys
        } else {
            val otherUid = currentChatId?.split("_")?.first { it != currentUserId }
            listOf(currentUserId, otherUid).filterNotNull()
        }

        val seenByMap = participants.associateWith { it == currentUserId }

        val msg = MessageModel(
            messageId = msgId,
            senderId = currentUserId,
            text = text,
            timestamp = System.currentTimeMillis(),
            seenBy = seenByMap
        )

        db.getReference("chats").child(chatId).child("messages").child(msgId).setValue(msg)
            .addOnSuccessListener {
                updateLastMessage(chatId, text)
            }
            .addOnFailureListener {
                Log.e("ChatVM", "Error sending message: ${it.message}")
            }
    }

    fun createGroup(groupName: String, members: List<UserModel>) {
        val groupId = db.getReference("groups").push().key ?: return

        viewModelScope.launch {
            try {
                val currentUser = getCurrentUserSuspend() ?: run {
                    return@launch
                }

                // Ensure no duplicates and include current user
                val allMembers = members
                    .filter { it.uid != currentUserId } // Remove if already in list
                    .plus(currentUser)

                val group = GroupModel(
                    groupId = groupId,
                    name = groupName,
                    memberIds = allMembers.associate { it.uid to true },
                    memberOnlineStatus = allMembers.associate { it.uid to it.isOnline },
                    imageUrl = "",
                    lastMessage = "",
                    lastMessageTimestamp = System.currentTimeMillis()
                )

                db.getReference("groups").child(groupId).setValue(group)
                    .addOnSuccessListener { Log.d("ChatVM", "Group created successfully!") }
                    .addOnFailureListener { e -> Log.e("ChatVM", "Failed to create group", e) }
            } catch (e: Exception) {
            }
        }
    }

    private fun listenToSingleChats() {
        val usersRef = db.getReference("users")
        usersRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                viewModelScope.launch {
                    val chatList = mutableListOf<UserModel>()

                    snapshot.children.mapNotNull { userSnap ->
                        val user = userSnap.getValue(UserModel::class.java)
                        if (user != null && user.uid != currentUserId) {
                            val chatId = generateChatId(currentUserId, user.uid)

                            val result = fetchLastMessageSuspend(chatId)
                            if (result != null) {
                                val (lastMsg, timestamp, unseen) = result
                                user.lastMessage = lastMsg ?: ""
                                user.lastMessageTimestamp = timestamp
                                user.hasUnseenMessages = unseen
                                chatList.add(user)
                                listenForLastMessages(user)
                            }
                        }
                        null
                    }

                    _singleChats.value = chatList.sortedByDescending { it.lastMessageTimestamp }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error (optional)
            }
        })
    }



    private fun updateLastMessage(chatId: String, text: String) {
        val updates = mapOf(
            "lastMessage" to text,
            "lastMessageTimestamp" to System.currentTimeMillis()
        )

        if (isGroupChat) {
            db.getReference("groups/$chatId").updateChildren(updates)
        } else {
            val participants = chatId.split("_")
            if (participants.size == 2) {
                db.getReference("users/${participants[0]}/chats/${participants[1]}").updateChildren(updates)
                db.getReference("users/${participants[1]}/chats/${participants[0]}").updateChildren(updates)
            }
        }
    }

    private suspend fun fetchLastMessageSuspend(chatId: String): Triple<String?, Long, Boolean>? {
        return try {
            val snapshot = db.getReference("chats/$chatId/messages").limitToLast(1).get().await()
            if (snapshot.exists()) {
                val msg = snapshot.children.first().getValue(MessageModel::class.java)
                Triple(msg?.text, msg?.timestamp ?: 0L, msg?.seenBy?.get(currentUserId) == false)
            } else {
                Triple(null, 0L, false)
            }
        } catch (e: Exception) {
            null
        }
    }


    private fun listenForLastMessages(user: UserModel) {
        val chatId = generateChatId(currentUserId, user.uid)

        messageListeners[user.uid]?.let { oldListener ->
            db.getReference("chats/$chatId/messages").removeEventListener(oldListener)
        }

        val newListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lastSnap = snapshot.children.lastOrNull()
                val message = lastSnap?.getValue(MessageModel::class.java)
                if (message != null) {
                    updateLastMessageForUser(user.uid, message.text, message.timestamp)
                    updateLastMessage(chatId, message.text)
                }
            }

            override fun onCancelled(error: DatabaseError) {
            }
        }

        db.getReference("chats/$chatId/messages")
            .limitToLast(1)
            .addValueEventListener(newListener)

        messageListeners[user.uid] = newListener
    }



    private fun updateLastMessageForUser(uid: String, message: String, timestamp: Long) {
        _singleChats.value = _singleChats.value.map { user ->
            if (user.uid == uid) {
                user.copy(lastMessage = message, lastMessageTimestamp = timestamp)
            } else {
                user
            }
        }.sortedByDescending { it.lastMessageTimestamp }
    }

    private fun listenToGroupChats() {
        val groupsRef = db.getReference("groups")
        groupsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val groupList = mutableListOf<GroupModel>()
                for (groupSnap in snapshot.children) {
                    val group = groupSnap.getValue(GroupModel::class.java)
                    if (group != null && group.memberIds.containsKey(currentUserId)) {
                        groupList.add(group)
                    }
                }
                _groupChats.value = groupList
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }


    fun markChatAsSeen(chatId: String) {
        viewModelScope.launch {
            val messagesRef = db.getReference("chats/$chatId/messages")
            val snapshot = messagesRef.limitToLast(1).get().await()
            val lastSnap = snapshot.children.firstOrNull() ?: return@launch
            val msgId = lastSnap.key ?: return@launch

            // Update seenBy for this message
            messagesRef.child(msgId).child("seenBy").child(currentUserId).setValue(true)

            // Optionally, update UI locally
            _singleChats.update { list ->
                list.map {
                    if (generateChatId(currentUserId, it.uid) == chatId) {
                        it.copy(hasUnseenMessages = false)
                    } else it
                }
            }
        }
    }


    suspend fun getCurrentUserSuspend(): UserModel? = runCatching {
        db.getReference("users").child(currentUserId).get().await()
            .getValue(UserModel::class.java)
    }.getOrElse {

        null
    }

    fun generateChatId(uid1: String, uid2: String): String {
        return if (uid1 < uid2) "${uid1}_$uid2" else "${uid2}_$uid1"
    }

    fun cleanupListeners() {
        messageListeners.forEach { (uid, listener) ->
            val chatId = generateChatId(currentUserId, uid)
            db.getReference("chats/$chatId/messages").removeEventListener(listener)
        }
        messageListeners.clear()
    }

    override fun onCleared() {
        super.onCleared()
        cleanupListeners()
    }

    fun onAddChatClick() {

    }

    fun onCreateGroupClick() {

    }
}