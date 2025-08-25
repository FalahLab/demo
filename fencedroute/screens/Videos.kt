package com.falahlab.fencedroute.screens

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.rememberAsyncImagePainter
import com.falahlab.fencedroute.model.YouTubeVideo
import com.falahlab.fencedroute.navigation.Routes
import com.falahlab.fencedroute.viewmodel.VideoViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun Videos(
    navController: NavController,
    videoViewModel: VideoViewModel = viewModel()
) {
    val videos by videoViewModel.videos.collectAsState()

    if (videos.isEmpty()) {
        // Show loading indicator while videos are being fetched
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            CircularProgressIndicator()
        }
    } else {
        // Show video list once data is available
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(videos) { video ->
                VideoItem(
                    video = video,
                    onClick = {
                        navController.navigate(Routes.VideoPlayer.createRoute(video.videoId))
                    }
                )
            }
        }
    }
}



@Composable
private fun VideoItem(video: YouTubeVideo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            Image(
                painter = rememberAsyncImagePainter(video.thumbnailUrl),
                contentDescription = video.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(8.dp)
            )
            VideoMetadata(
                channelName = video.channelName,
                publishedAt = video.publishedAt,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun VideoMetadata(
    channelName: String,
    publishedAt: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = "$channelName • ${getTimeAgo(publishedAt)}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

private fun getTimeAgo(isoDate: String): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    val time = formatter.parse(isoDate)?.time ?: return ""
    val diff = System.currentTimeMillis() - time

    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> "$days day${if (days > 1) "s" else ""} ago"
        hours > 0 -> "$hours hour${if (hours > 1) "s" else ""} ago"
        minutes > 0 -> "$minutes minute${if (minutes > 1) "s" else ""} ago"
        else -> "Just now"
    }
}