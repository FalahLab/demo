package com.falahlab.fencedroute.screens



import android.content.pm.ActivityInfo
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.rememberAsyncImagePainter
import com.falahlab.fencedroute.model.YouTubeVideo
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    initialVideoId: String,
    suggestedVideos: List<YouTubeVideo>,
    onClose: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val systemUiController = rememberSystemUiController()

    var currentVideoId by remember { mutableStateOf(initialVideoId) }
    var youTubePlayer by remember { mutableStateOf<YouTubePlayer?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    val activity = context as ComponentActivity
    var currentOrientation by remember { mutableStateOf(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) }

    val youTubePlayerView = remember {
        YouTubePlayerView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            enableAutomaticInitialization = false
        }
    }

    val listState = rememberLazyListState()

    // Fullscreen handling
    LaunchedEffect(isFullscreen) {
        if (isFullscreen) {
            systemUiController.isSystemBarsVisible = false
            systemUiController.setSystemBarsColor(Color.Transparent, darkIcons = false)
            currentOrientation = activity.requestedOrientation
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        } else {
            systemUiController.isSystemBarsVisible = true
            activity.requestedOrientation = currentOrientation
        }
    }

    DisposableEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.addObserver(youTubePlayerView)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(youTubePlayerView)
            youTubePlayerView.release()
            systemUiController.isSystemBarsVisible = true
            activity.requestedOrientation = currentOrientation
        }
    }

    // Initialize or load new video when currentVideoId changes
    LaunchedEffect(currentVideoId) {
        if (youTubePlayer == null) {
            youTubePlayerView.initialize(object : AbstractYouTubePlayerListener() {
                override fun onReady(player: YouTubePlayer) {
                    youTubePlayer = player
                    player.loadVideo(currentVideoId, 0f)
                }
            })
        } else {
            youTubePlayer?.loadVideo(currentVideoId, 0f)
        }

        // Scroll to currently playing video
        val index = suggestedVideos.indexOfFirst { it.videoId == currentVideoId }
        if (index != -1) {
            listState.animateScrollToItem(index)
        }
    }

    BackHandler(enabled = isFullscreen) { isFullscreen = false }

    Column(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFullscreen) Modifier.fillMaxSize() else Modifier.aspectRatio(16f / 9f))
        ) {
            AndroidView(factory = { youTubePlayerView }, modifier = Modifier.fillMaxSize())

            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.CenterStart).padding(16.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }

            IconButton(
                onClick = { isFullscreen = !isFullscreen },
                modifier = Modifier.align(Alignment.CenterEnd).padding(16.dp)
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                    tint = Color.White
                )
            }
        }

        if (!isFullscreen) {
            LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
                items(suggestedVideos) { video ->
                    SuggestedVideoItem(
                        video = video,
                        isPlaying = video.videoId == currentVideoId
                    ) {
                        currentVideoId = video.videoId
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestedVideoItem(video: YouTubeVideo, isPlaying: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(if (isPlaying) Color(0xFF1C1C1C) else Color.Transparent)
            .padding(8.dp)
    ) {
        Image(
            painter = rememberAsyncImagePainter(video.thumbnailUrl),
            contentDescription = video.title,
            modifier = Modifier.size(120.dp, 70.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = video.title,
                maxLines = 2,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isPlaying) Color.White else Color.Unspecified
            )
            Text(
                text = video.channelName,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPlaying) Color.LightGray else Color.Unspecified
            )
        }
    }
}
