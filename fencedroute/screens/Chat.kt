@file:OptIn(ExperimentalMaterial3Api::class)
package com.falahlab.fencedroute.screens


import android.util.Log
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.rememberAsyncImagePainter
import com.falahlab.fencedroute.item_view.AddChatDialog
import com.falahlab.fencedroute.item_view.CreateGroupDialog
import com.falahlab.fencedroute.model.GroupModel
import com.falahlab.fencedroute.model.UserModel
import com.falahlab.fencedroute.utils.getRelativeTime
import com.falahlab.fencedroute.viewmodel.ChatViewModel


@Composable
fun Chat(
    singleChats: List<UserModel>,
    groupChats: List<GroupModel>,
    onSingleChatClick: (UserModel) -> Unit,
    onGroupChatClick: (GroupModel) -> Unit,
    onAddChatClick: () -> Unit,
    onCreateGroupClick: (String, List<UserModel>) -> Unit

) {
    var selectedTab by remember { mutableStateOf("Single") }
    var showAddChat by remember { mutableStateOf(false) }
    var showCreateGroup by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {

        val transition = updateTransition(targetState = selectedTab, label = "TabTransition")

        val singleTabColor by transition.animateColor(label = "SingleTabColor") { state ->
            if (state == "Single") MaterialTheme.colorScheme.primary else Color.Transparent
        }

        val groupTabColor by transition.animateColor(label = "GroupTabColor") { state ->
            if (state == "Group") MaterialTheme.colorScheme.primary else Color.Transparent
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0xFFF0F0F0), shape = RoundedCornerShape(24.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(singleTabColor)
                    .clickable { selectedTab = "Single" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Single Chats",
                    color = if (selectedTab == "Single") Color.White else Color.Black,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(groupTabColor)
                    .clickable { selectedTab = "Group" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Group Chats",
                    color = if (selectedTab == "Group") Color.White else Color.Black,
                    fontWeight = FontWeight.Medium
                )
            }
        }


        // Main Content
        when (selectedTab) {
            "Single" -> {
                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)) {

                    LazyColumn {
                        items(singleChats.sortedByDescending { it.lastMessageTimestamp }) { user ->
                            ChatUserItem(user, onClick = { onSingleChatClick(user) })
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    FloatingActionButton(
                        onClick = {
                            onAddChatClick()
                            showAddChat = true

                        },
                        modifier = Modifier.align(Alignment.End)
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Chat")
                        Spacer(Modifier.width(8.dp))

                    }

                }
            }

            "Group" -> {
                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)) {

                    Spacer(Modifier.height(8.dp))

                    LazyColumn {
                        items(groupChats.sortedByDescending { it.lastMessageTimestamp }) { group ->
                            ChatGroupItem(group, onClick = { onGroupChatClick(group) })
                        }
                    }

                    FloatingActionButton(
                        onClick = {
                            showCreateGroup = true
                        },
                        modifier = Modifier.align(Alignment.End)
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Create Group")
                        Spacer(Modifier.width(8.dp))
                    }
                }
            }
        }
        if (showAddChat) {
            AddChatDialog(
                onDismiss = {
                    showAddChat = false
                },
                onUserSelected = {
                    showAddChat = false
                    onSingleChatClick(it)
                }
            )
        }

    }


    if (showCreateGroup) {
        CreateGroupDialog(
            onDismiss = { showCreateGroup = false },
            onCreateGroup = { groupName, selectedUsers ->
                showCreateGroup = false
                onCreateGroupClick(groupName.trim(), selectedUsers.toList())
            }
        )

    }

}


@Composable
fun ChatUserItem(user: UserModel, onClick: () -> Unit) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(48.dp)) {
            Image(
                painter = rememberAsyncImagePainter(user.imageUrl),
                contentDescription = user.username,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .background(
                        color = if (user.isOnline) Color(0xFF4CAF50) else Color.Gray,
                        shape = CircleShape
                    )
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = user.username,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (user.lastMessageTimestamp > 0L) {
                    Text(
                        text = getRelativeTime(user.lastMessageTimestamp),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                } else {
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            user.lastMessage?.let {
                if (it.isNotBlank()) {

                } else {

                }

                Text(
                    text = it,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (user.hasUnseenMessages) FontWeight.Bold else FontWeight.Normal
                )

            }
        }
    }
}



@Composable
fun ChatGroupItem(group: GroupModel, onClick: () -> Unit) {
    val anyOnline = group.memberOnlineStatus.values.any { it }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = rememberAsyncImagePainter(group.imageUrl),
            contentDescription = group.name,
            modifier = Modifier.size(48.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(group.name, fontWeight = FontWeight.Bold)

                Text(
                    text = if (anyOnline) "Some members online" else "No one online",
                    fontSize = 12.sp,
                    color = if (anyOnline) Color(0xFF4CAF50) else Color.Gray
                )

                if (group.lastMessageTimestamp > 0L) {
                    Text(
                        text = getRelativeTime(group.lastMessageTimestamp),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            group.lastMessage?.let {
                Text(it, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
            }
        }
    }
}




@Composable
fun ChatListScreen(
    viewModel: ChatViewModel = viewModel(),
    onNavigateToChatRoom: (String) -> Unit
) {
    val singleChats by viewModel.singleChats.collectAsState()
    val groupChats by viewModel.groupChats.collectAsState()

    Chat(
        singleChats = singleChats,
        groupChats = groupChats,
        onSingleChatClick = { user ->
            val chatId = viewModel.generateChatId(viewModel.currentUserId, user.uid)
            viewModel.markChatAsSeen(chatId)
            viewModel.onSingleChatClick(user)
            onNavigateToChatRoom(chatId)
        },
        onGroupChatClick = { group ->
            viewModel.markChatAsSeen(group.groupId)
            viewModel.onGroupChatClick(group)
            onNavigateToChatRoom(group.groupId)
        },
        onAddChatClick = viewModel::onAddChatClick,
        onCreateGroupClick = { groupName, selectedUsers ->
            viewModel.createGroup(groupName, selectedUsers)
        }
    )
}



@Composable
fun ChatScreen(
    chatId: String,
    viewModel: ChatViewModel = viewModel(),
    onBack: () -> Unit
) {
    // State collection
    val messages by viewModel.messages.collectAsState()
    val chatMembers by viewModel.chatMembers.collectAsState()
    val groupChats by viewModel.groupChats.collectAsState()
    val singleChats by viewModel.singleChats.collectAsState()


    // Derived state
    val isGroupChat = remember(chatId, groupChats) {
        val result = groupChats.any { it.groupId == chatId }
        result
    }

    val chatPartner by remember(chatId, singleChats) {
        derivedStateOf {
            if (!isGroupChat) {
                val partner = singleChats.firstOrNull {
                    val generatedId = viewModel.generateChatId(viewModel.currentUserId, it.uid)
                    val isMatch = generatedId == chatId
                    isMatch
                }
                partner
            } else {
                null
            }
        }
    }

    val chatGroup by remember(chatId, groupChats) {
        derivedStateOf {
            if (isGroupChat) {
                val group = groupChats.firstOrNull { it.groupId == chatId }
                group
            } else {
                null
            }
        }
    }

    // Load data effects
    LaunchedEffect(chatId, isGroupChat, chatGroup, chatPartner) {
        viewModel.listenToMessages(chatId)

        if (isGroupChat) {
            chatGroup?.let {
                viewModel.loadGroupMembers(it.memberIds.keys)
            } ?: run {
            }
        } else {
            chatPartner?.let { partner ->
                viewModel.updateSingleChatMember(partner)
            } ?: run {
            }
        }
    }

    ChatItem(
        currentUserId = viewModel.currentUserId,
        chatPartner = chatPartner,
        chatGroup = chatGroup,
        chatMembers = chatMembers,
        messages = messages,
        onSendMessage = viewModel::sendMessage,
        onBack = onBack
    )
}




