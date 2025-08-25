package com.falahlab.fencedroute.item_view

import android.app.DownloadManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.falahlab.fencedroute.model.PostModel
import com.falahlab.fencedroute.model.UserModel
import com.falahlab.fencedroute.screens.CommentSection
import com.falahlab.fencedroute.utils.createBitmapFromText
import com.falahlab.fencedroute.utils.getRelativeTime
import com.falahlab.fencedroute.utils.saveBitmapToDownloads
import com.falahlab.fencedroute.viewmodel.HomeViewModel


@Composable
fun PostItem(
    post: PostModel,
    users: UserModel,
    navHostController: NavHostController,
    userId: String,
    userName: String,
    homeViewModel: HomeViewModel
) {
    var showDialog by remember { mutableStateOf(false) }
    var anchorPosition by remember { mutableStateOf(Offset.Zero) }
    var imageCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var anchorVisible by remember { mutableStateOf(false) }
    var showCommentDialog by remember { mutableStateOf(false) }
    var showCommentScreen by remember { mutableStateOf(false) }
    val bitmap = remember { mutableStateOf<Bitmap?>(null) }

    val relativeTime = try {
        getRelativeTime(post.timeStamp.toLong())
    } catch (e: Exception) {
        ""
    }

    Column {
        PostHeader(
            post = post,
            users = users,
            relativeTime = relativeTime,
            userId = userId,
            navHostController = navHostController,
            anchorVisible = anchorVisible,
            onAnchorVisibleChange = { anchorVisible = it },
            homeViewModel = homeViewModel
        )

        PostContent(
            post = post,
            bitmap = bitmap,
            showDialog = showDialog,
            onShowDialogChange = { showDialog = it },
            anchorVisible = anchorVisible,
            onAnchorVisibleChange = { anchorVisible = it },
            imageCoords = imageCoords,
            onImageCoordsChange = { imageCoords = it }
        )

        Divider(color = Color.LightGray, thickness = 1.dp)

        PostActions(
            post = post,
            userId = userId,
            homeViewModel = homeViewModel,
            onShowCommentScreenChange = { showCommentScreen = it }
        )

        PostDialogs(
            post = post,
            bitmap = bitmap,
            showDialog = showDialog,
            onShowDialogChange = { showDialog = it },
            showCommentScreen = showCommentScreen,
            onShowCommentScreenChange = { showCommentScreen = it },
            showCommentDialog = showCommentDialog,
            onShowCommentDialogChange = { showCommentDialog = it },
            userId = userId,
            userName = userName,
            homeViewModel = homeViewModel
        )
    }
}



@Composable
fun PostHeader(
    post: PostModel,
    users: UserModel,
    relativeTime: String,
    userId: String,
    navHostController: NavHostController,
    anchorVisible: Boolean,
    onAnchorVisibleChange: (Boolean) -> Unit,
    homeViewModel: HomeViewModel
) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        val (userImage, userName, date, moreOptionsIcon) = createRefs()

        UserImage(
            users = users,
            userId = userId,
            navHostController = navHostController,
            modifier = Modifier.constrainAs(userImage) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        )

        UserNameText(
            post = post,
            users = users,
            userId = userId,
            navHostController = navHostController,
            modifier = Modifier.constrainAs(userName) {
                top.linkTo(userImage.top, margin = (-2).dp)
                start.linkTo(userImage.end, margin = 12.dp)
            }
        )

        DateText(
            relativeTime = relativeTime,
            modifier = Modifier.constrainAs(date) {
                top.linkTo(userName.bottom, margin = 2.dp)
                start.linkTo(userName.start)
                end.linkTo(moreOptionsIcon.start, margin = 8.dp)
                width = androidx.constraintlayout.compose.Dimension.fillToConstraints
            }
        )

        MoreOptionsMenu(
            post = post,
            userId = userId,
            anchorVisible = anchorVisible,
            onAnchorVisibleChange = onAnchorVisibleChange,
            homeViewModel = homeViewModel,
            navHostController = navHostController,
            modifier = Modifier.constrainAs(moreOptionsIcon) {
                top.linkTo(userName.top)
                bottom.linkTo(date.bottom)
                end.linkTo(parent.end)
            }
        )
    }
}




@Composable
fun PostContent(
    post: PostModel,
    bitmap: MutableState<Bitmap?>,
    showDialog: Boolean,
    onShowDialogChange: (Boolean) -> Unit,
    anchorVisible: Boolean,
    onAnchorVisibleChange: (Boolean) -> Unit,
    imageCoords: LayoutCoordinates?,
    onImageCoordsChange: (LayoutCoordinates?) -> Unit
) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        val (title_banner, image, title) = createRefs()

        if (post.image.isEmpty()) {
            BannerContent(
                post = post,
                bitmap = bitmap,
                onShowDialogChange = onShowDialogChange,
                onAnchorVisibleChange = onAnchorVisibleChange,
                onImageCoordsChange = onImageCoordsChange,
                modifier = Modifier.constrainAs(title_banner) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )
        } else {
            NormalTextContent(
                post = post,
                modifier = Modifier.constrainAs(title) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                }
            )

            PostImage(
                post = post,
                onShowDialogChange = onShowDialogChange,
                onAnchorVisibleChange = onAnchorVisibleChange,
                onImageCoordsChange = onImageCoordsChange,
                modifier = Modifier.constrainAs(image) {
                    top.linkTo(title.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )
        }
    }
}


@Composable
fun PostActions(
    post: PostModel,
    userId: String,
    homeViewModel: HomeViewModel,
    onShowCommentScreenChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        LikeButton(post = post, userId = userId, homeViewModel = homeViewModel)

        CommentButton(
            post = post,
            homeViewModel = homeViewModel,
            onShowCommentScreenChange = onShowCommentScreenChange
        )
    }
}



@Composable
fun PostDialogs(
    post: PostModel,
    bitmap: MutableState<Bitmap?>,
    showDialog: Boolean,
    onShowDialogChange: (Boolean) -> Unit,
    showCommentScreen: Boolean,
    onShowCommentScreenChange: (Boolean) -> Unit,
    showCommentDialog: Boolean,
    onShowCommentDialogChange: (Boolean) -> Unit,
    userId: String,
    userName: String,
    homeViewModel: HomeViewModel
) {
    if (showDialog) {
        ImageDialog(
            post = post,
            bitmap = bitmap,
            onShowDialogChange = onShowDialogChange
        )
    }

    if (showCommentScreen) {
        CommentSection(
            postUserId = post.userId,
            postId = post.postId,
            userId = userId,
            userName = userName,
            homeViewModel = homeViewModel,
            onDismiss = { onShowCommentScreenChange(false) },
            postText = post.post,
            postImageUrl = post.image
        )
    }

    if (showCommentDialog) {
        CommentDialog(
            onDismissRequest = { onShowCommentDialogChange(false) },
            homeViewModel = homeViewModel,
            post = post,
            userId = userId,
            userName = userName
        )
    }
}



@Composable
fun UserImage(
    users: UserModel,
    userId: String,
    navHostController: NavHostController,
    modifier: Modifier = Modifier
) {
    Image(
        painter = rememberAsyncImagePainter(model = users.imageUrl),
        contentDescription = "user profile image",
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable {
                if (users.uid != userId) {
                    navHostController.navigate("other_users/${users.uid}")
                }
            },
        contentScale = ContentScale.Crop
    )
}



@Composable
fun UserNameText(
    post: PostModel,
    users: UserModel,
    userId: String,
    navHostController: NavHostController,
    modifier: Modifier = Modifier
) {
    Text(
        text = post.userName,
        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
        modifier = modifier.clickable {
            if (users.uid != userId) {
                navHostController.navigate("other_users/${users.uid}")
            }
        }
    )
}



@Composable
fun DateText(relativeTime: String, modifier: Modifier = Modifier) {
    Text(
        text = relativeTime,
        style = TextStyle(fontSize = 14.sp, color = Color.Gray),
        modifier = modifier
    )
}


@Composable
fun MoreOptionsMenu(
    post: PostModel,
    userId: String,
    anchorVisible: Boolean,
    onAnchorVisibleChange: (Boolean) -> Unit,
    homeViewModel: HomeViewModel,
    navHostController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Box(modifier = modifier) {
        IconButton(onClick = { onAnchorVisibleChange(true) }) {
            Icon(
                imageVector = Icons.Default.MoreHoriz,
                contentDescription = "More Options",
                tint = Color.Gray
            )
        }

        DropdownMenu(
            expanded = anchorVisible,
            onDismissRequest = { onAnchorVisibleChange(false) }
        ) {
            DropdownMenuItem(
                text = { Text("Download Image") },
                onClick = {
                    downloadImage(context, post.image)
                    onAnchorVisibleChange(false)
                }
            )
            DropdownMenuItem(
                text = { Text("Share Image") },
                onClick = {
                    shareImage(context, post.image)
                    onAnchorVisibleChange(false)
                }
            )
            if (post.userId == userId) {
                DropdownMenuItem(
                    text = { Text("Edit Post") },
                    onClick = {
                        onAnchorVisibleChange(false)
                        navHostController.navigate("editPost/${post.userId}/${post.postId}")
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete Post") },
                    onClick = {
                        homeViewModel.deletePost(post.userId, post.postId)
                        onAnchorVisibleChange(false)
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("Cancel") },
                onClick = { onAnchorVisibleChange(false) }
            )
        }
    }
}



@Composable
fun BannerContent(
    post: PostModel,
    bitmap: MutableState<Bitmap?>,
    onShowDialogChange: (Boolean) -> Unit,
    onAnchorVisibleChange: (Boolean) -> Unit,
    onImageCoordsChange: (LayoutCoordinates?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isExpanded = remember { mutableStateOf(false) }
    val bannerTextLayout = remember { mutableStateOf<TextLayoutResult?>(null) }
    val bannerColor = Color(android.graphics.Color.parseColor(post.bannerColor))
    val fontSize = post.fontSize.sp

    val animatedHeight by animateDpAsState(
        targetValue = if (isExpanded.value) Dp.Unspecified else 250.dp,
        label = "BannerHeight"
    )

    val maxLines = if (isExpanded.value) Int.MAX_VALUE else 10
    val bannerOverflows = remember(bannerTextLayout.value, isExpanded.value) {
        val lineCount = bannerTextLayout.value?.lineCount ?: 0
        lineCount >= maxLines && !isExpanded.value
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 250.dp)
            .height(animatedHeight)
            .background(color = bannerColor, shape = RoundedCornerShape(8.dp))
            .onGloballyPositioned { onImageCoordsChange(it) }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (bannerOverflows) {
                            isExpanded.value = true
                        } else {
                            try {
                                val bmp = createBitmapFromText(
                                    context = context,
                                    text = post.post,
                                    bgColor = android.graphics.Color.parseColor(post.bannerColor),
                                    fontSizeSp = post.fontSize.toFloat()
                                )
                                bitmap.value = bmp
                                onShowDialogChange(true)
                            } catch (_: Exception) { }
                        }
                    },
                    onLongPress = { onAnchorVisibleChange(true) }
                )
            }
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = post.post,
                fontSize = fontSize,
                lineHeight = fontSize * 1.1f,
                color = Color.Black,
                fontWeight = FontWeight.Medium,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { bannerTextLayout.value = it },
                modifier = Modifier.fillMaxWidth()
            )

            if (bannerOverflows || isExpanded.value) {
                Text(
                    text = if (isExpanded.value) "Show less" else "See more",
                    fontSize = 17.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.End).clickable {
                        isExpanded.value = !isExpanded.value
                    }
                )
            }
        }
    }
}


@Composable
fun NormalTextContent(post: PostModel, modifier: Modifier = Modifier) {
    val isExpanded = remember { mutableStateOf(false) }
    val normalTextLayout = remember { mutableStateOf<TextLayoutResult?>(null) }
    val maxLines = if (isExpanded.value) Int.MAX_VALUE else 3

    Column(modifier = modifier) {
        Text(
            text = post.post,
            fontSize = 17.sp,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { normalTextLayout.value = it }
        )

        val normalOverflow = remember(normalTextLayout.value, isExpanded.value) {
            normalTextLayout.value?.hasVisualOverflow == true && !isExpanded.value
        }

        if (normalOverflow || isExpanded.value) {
            Text(
                text = if (isExpanded.value) "Show less" else "See more",
                fontSize = 17.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.End).clickable {
                    isExpanded.value = !isExpanded.value
                }
            )
        }
    }
}


@Composable
fun PostImage(
    post: PostModel,
    onShowDialogChange: (Boolean) -> Unit,
    onAnchorVisibleChange: (Boolean) -> Unit,
    onImageCoordsChange: (LayoutCoordinates?) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .onGloballyPositioned { onImageCoordsChange(it) }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onShowDialogChange(true) },
                    onLongPress = { onAnchorVisibleChange(true) }
                )
            }
    ) {
        Image(
            painter = rememberAsyncImagePainter(model = post.image),
            contentDescription = "post image",
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )
    }
}


@Composable
fun LikeButton(post: PostModel, userId: String, homeViewModel: HomeViewModel) {
    Text(
        text = "❤️ ${post.likes?.size ?: 0}",
        modifier = Modifier.padding(start = 20.dp).clickable {
            homeViewModel.toggleLike(post.userId, post.postId, userId)
        }
    )
}


@Composable
fun CommentButton(
    post: PostModel,
    homeViewModel: HomeViewModel,
    onShowCommentScreenChange: (Boolean) -> Unit
) {
    val commentsLiveData = remember(post.postId) {
        homeViewModel.getCommentsLive(post.userId, post.postId)
    }
    val comments by commentsLiveData.observeAsState(emptyList())
    val commentCount = comments.size

    Text(
        text = "💬 $commentCount Comment",
        modifier = Modifier.clickable { onShowCommentScreenChange(true) }
    )
}


@Composable
fun ImageDialog(
    post: PostModel,
    bitmap: MutableState<Bitmap?>,
    onShowDialogChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scale = remember { mutableStateOf(1f) }
    val offset = remember { mutableStateOf(Offset.Zero) }
    val transformableState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale.value *= zoomChange
        offset.value += offsetChange
    }

    Dialog(onDismissRequest = { onShowDialogChange(false) }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer(
                    scaleX = scale.value,
                    scaleY = scale.value,
                    translationX = offset.value.x,
                    translationY = offset.value.y
                )
                .transformable(state = transformableState)
        ) {
            if (post.image.isEmpty() && bitmap.value != null) {
                Image(
                    bitmap = bitmap.value!!.asImageBitmap(),
                    contentDescription = "banner image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AsyncImage(
                    model = post.image,
                    contentDescription = "enlarged image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 220.dp, start = 30.dp, end = 50.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    if (post.image.isEmpty() && bitmap.value != null) {
                        saveBitmapToDownloads(context, bitmap.value!!)
                    } else {
                        downloadImage(context, post.image)
                    }
                }) {
                    Icon(Icons.Default.Download, contentDescription = "Download", tint = Color.White)
                }
                IconButton(onClick = { onShowDialogChange(false) }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}


@Composable
fun CommentDialog(
    onDismissRequest: () -> Unit,
    homeViewModel: HomeViewModel,
    post: PostModel,
    userId: String,
    userName: String
) {
    var commentText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Add a comment") },
        text = {
            TextField(value = commentText, onValueChange = { commentText = it })
        },
        confirmButton = {
            Button(onClick = {
                homeViewModel.postComment(post.userId, post.postId, userId, userName, commentText)
                onDismissRequest()
            }) {
                Text("Post")
            }
        },
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}




private fun downloadImage(context: Context, imageUrl: String) {
    val request = DownloadManager.Request(Uri.parse(imageUrl))
        .setTitle("Downloading Image")
        .setDescription("Image is being downloaded...")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "image_${System.currentTimeMillis()}.jpg")
        .setAllowedOverRoaming(true)

    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    manager.enqueue(request)

    Toast.makeText(context, "Downloading started...", Toast.LENGTH_SHORT).show()
}


private fun shareImage(context: Context, imageUrl: String) {
    val intent = android.content.Intent().apply {
        action = android.content.Intent.ACTION_SEND
        putExtra(android.content.Intent.EXTRA_TEXT, imageUrl)
        type = "text/plain"
    }
    val chooser = android.content.Intent.createChooser(intent, "Share Image")
    context.startActivity(chooser)
}



