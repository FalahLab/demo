package com.falahlab.fencedroute.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.falahlab.fencedroute.model.UserModel
import com.falahlab.fencedroute.viewmodel.FriendsViewModel
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
fun Friends() {
    val viewModel: FriendsViewModel = viewModel()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

    val followers by viewModel.followers.observeAsState(emptyList())
    val following by viewModel.following.observeAsState(emptyList())

    var selectedTabIndex by remember { mutableStateOf(0) }

    LaunchedEffect(currentUserId) {
        viewModel.fetchFollowers(currentUserId)
        viewModel.fetchFollowing(currentUserId)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val tabs = listOf("All", "Followers", "Following")
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val usersToShow = when (selectedTabIndex) {
            0 -> (followers + following).distinctBy { it.uid }
            1 -> followers
            2 -> following
            else -> emptyList()
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(usersToShow) { user ->
                FriendItem(
                    user = user,
                    currentUserFollowers = followers,
                    currentUserFollowing = following,
                    onFollow = { userId -> viewModel.followUser(userId, currentUserId) },
                    onUnfollow = { userId -> viewModel.unfollowUser(userId, currentUserId) }
                )
            }
        }
    }
}

@Composable
fun FriendItem(
    user: UserModel,
    currentUserFollowers: List<UserModel>,
    currentUserFollowing: List<UserModel>,
    onFollow: (String) -> Unit,
    onUnfollow: (String) -> Unit
) {
    val isFollower = currentUserFollowers.any { it.uid == user.uid }
    val isFollowing = currentUserFollowing.any { it.uid == user.uid }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = user.imageUrl,
                contentDescription = "Profile Image",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(text = user.name ?: "Unknown", style = MaterialTheme.typography.bodyLarge)
                Text(text = "@${user.username}", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Column(
            modifier = Modifier
                .width(100.dp) // or .size(width = 150.dp, height = 100.dp)
        )  {
            // Left button (follower/not followed) - NON clickable
            Box(

                modifier = Modifier.padding(end = 4.dp)
                    .background(color = Color.DarkGray.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp))
            ) {
                Text(text = if (isFollower) "Follower" else "Not Followed",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp))
            }


            Spacer(modifier = Modifier.height(4.dp))
            // Right button (follow back/following) - CLICKABLE
            TextButton(
                onClick = {
                    if (isFollowing) {
                        onUnfollow(user.uid!!)
                    } else {
                        onFollow(user.uid!!)
                    }
                }
                ,
                modifier = Modifier
                    .background(
                        color = if (isFollowing) Color.Gray.copy(alpha = 0.1f) else Color(0xFF1976D2), // example: blue if not following
                        shape = RoundedCornerShape(6.dp)
                    )
                    .height(32.dp) // Optional: control height
            ) {
                Text(
                    text = if (isFollowing) "Following" else "Follow Back",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isFollowing) Color.Black else Color.White, // or MaterialTheme.colorScheme.onPrimary
                        fontSize = 12.sp
                    )
                )
            }

        }
    }
}
