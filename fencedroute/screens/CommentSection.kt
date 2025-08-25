package com.falahlab.fencedroute.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import com.falahlab.fencedroute.utils.SharedPref
import com.falahlab.fencedroute.utils.getRelativeTime
import com.falahlab.fencedroute.viewmodel.HomeViewModel


@Composable
fun CommentSection(
    postUserId: String,
    postId: String,
    userId: String,
    userName: String,
    homeViewModel: HomeViewModel,
    onDismiss: () -> Unit,
    postText: String,
    postImageUrl: String = ""

) {
    val commentsLiveData = remember(postUserId, postId) {
        homeViewModel.getCommentsLive(postUserId, postId)
    }
    val comments by commentsLiveData.observeAsState(emptyList())

    LaunchedEffect(comments.size) {
        Log.d("UI_DEBUG", "Comments count changed: ${comments.size}")
    }

    var commentText by remember { mutableStateOf(TextFieldValue("")) }

    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 🔼 Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Comments", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onDismiss) { Text("Close") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 💬 Comments List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 25.dp)
            ) {
                comments.forEach { comment ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            val userLiveData = remember(comment.userId) {
                                homeViewModel.getUser(comment.userId)
                            }
                            val user by userLiveData.observeAsState()

                            val commenterImageUrl = user?.imageUrl.orEmpty()
                            Image(
                                painter = rememberAsyncImagePainter(model = commenterImageUrl),
                                contentDescription = "user post image",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop)


                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = comment.userName.ifBlank { "Unknown" },
                                    style = MaterialTheme.typography.labelLarge.copy(color = Color.Black)
                                )
                                Text(text = comment.text)
                                Text(
                                    getRelativeTime(comment.timeStamp.toLongOrNull() ?: 0L),
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
                                )
                            }
                        }
                        Divider(modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }

            // ✍️ Input Box
            // Input Box (positioned at bottom)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {



                    Image(
                        painter = rememberAsyncImagePainter(model = SharedPref.getImage(context)),
                        contentDescription = "user profile image",
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop)

                    Spacer(modifier = Modifier.width(8.dp))

                    // Text field with rounded background
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        TextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Write a comment...") },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent
                            ),
                            trailingIcon = {
                                if (commentText.text.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            val text = commentText.text.trim()
                                            if (text.isNotEmpty()) {
                                                homeViewModel.postComment(postUserId, postId, userId, userName, text)
                                                commentText = TextFieldValue("")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = "Send comment",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }



        }
    }
}




