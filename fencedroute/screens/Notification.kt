package com.falahlab.fencedroute.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.falahlab.fencedroute.model.NotificationModel
import com.falahlab.fencedroute.viewmodel.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Notification(
      navController: NavController,
      viewModel: NotificationViewModel = viewModel()
) {
      val notifications by viewModel.notifications.observeAsState(emptyList())

      Scaffold(
            topBar = {
                  Box(
                        modifier = Modifier
                              .fillMaxWidth()
                              .height(64.dp)
                              .background(MaterialTheme.colorScheme.primary)
                              .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                  ) {
                        Row(
                              verticalAlignment = Alignment.CenterVertically,
                              horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                              Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onPrimary
                              )
                              Text(
                                    text = "Notifications",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                              )
                        }
                  }
            }
      ) { padding ->
            if (notifications.isEmpty()) {
                  Box(
                        modifier = Modifier
                              .fillMaxSize()
                              .padding(padding),
                        contentAlignment = Alignment.Center
                  ) {
                        Text("No notifications yet.")
                  }
            } else {
                  LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(padding)
                  ) {
                        items(notifications) { notification ->
                              NotificationItem(notification, viewModel) {
                                    when (notification.type) {
                                          "follow" -> navController.navigate("profile/${notification.fromUserId}")

                                          "like", "comment", "reply" -> {
                                                notification.postId?.let { postId ->
                                                      navController.navigate("postDetail/$postId")
                                                }
                                          }
                                    }
                              }
                        }
                  }
            }
      }
}




@Composable
fun NotificationItem(
      notification: NotificationModel,
      viewModel: NotificationViewModel,
      onClick: () -> Unit
) {

      Card(
            modifier = Modifier
                  .fillMaxWidth()
                  .padding(8.dp)
                  .clickable {
                        viewModel.markNotificationAsSeen(notification)
                        onClick()
                  },
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
      ) {
            Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                        text = buildNotificationText(notification),
                        style = if (notification.seen)
                              MaterialTheme.typography.bodyLarge
                        else
                              MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                  )

                  Spacer(modifier = Modifier.height(4.dp))
                  Text(text = formatTime(notification.timeStamp), style = MaterialTheme.typography.bodySmall)
            }
      }
}


fun buildNotificationText(notification: NotificationModel): String {
      return when (notification.type) {
            "like" -> "${notification.fromUserName} liked your post"
            "comment" -> "${notification.fromUserName} commented on your post"
            "reply" -> "${notification.fromUserName} also commented on a post you commented on"
            "follow" -> "${notification.fromUserName} followed you"
            else -> "You have a new notification"
      }
}


fun formatTime(timestamp: String): String {
      return try {
            val timeMillis = timestamp.toLong()
            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
            sdf.format(Date(timeMillis))
      } catch (e: Exception) {
            "Unknown time"
      }
}

