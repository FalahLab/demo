package com.falahlab.fencedroute.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.rememberAsyncImagePainter
import com.falahlab.fencedroute.item_view.PostItem
import com.falahlab.fencedroute.model.UserModel
import com.falahlab.fencedroute.navigation.Routes
import com.falahlab.fencedroute.utils.SharedPref
import com.falahlab.fencedroute.viewmodel.AuthViewModel
import com.falahlab.fencedroute.viewmodel.HomeViewModel
import com.falahlab.fencedroute.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun OtherUsers(navHostController: NavHostController, uid: String) {
    val authViewModel: AuthViewModel = viewModel()
    val firebaseUser by authViewModel.firebaseUser.observeAsState(null)

    val userViewModel: UserViewModel = viewModel()
    val posts by userViewModel.posts.observeAsState(null)
    val users by userViewModel.users.observeAsState(null)
    val followersList by userViewModel.followersList.observeAsState(null)
    val followingList by userViewModel.followingList.observeAsState(null)

    val context = LocalContext.current
    val homeViewModel: HomeViewModel = viewModel()
    val userName = SharedPref.getUserName(context)
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val isFollowingState = remember { mutableStateOf(false) }



    // Only fetch data once
    LaunchedEffect(uid) {
        userViewModel.fetchPosts(uid)
        userViewModel.fetchUsers(uid)
        userViewModel.getfollowers(uid)
        userViewModel.getfollowing(uid)
        if (currentUserId.isNotEmpty()) {
            userViewModel.isFollowing(currentUserId, uid) { result ->
                isFollowingState.value = result
            }
        }
    }

    // Redirect to login if user is not logged in
    LaunchedEffect(firebaseUser) {
        if (firebaseUser == null) {
            navHostController.navigate(Routes.Login.routes) {
                popUpTo(navHostController.graph.startDestinationId)
                launchSingleTop = true
            }
        }
    }

    LazyColumn {
        item {
            if (users != null) {
                ConstraintLayout(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    val (nameRef, imageRef, usernameRef, bioRef, followersRef, followingRef, buttonRef) = createRefs()

                    Text(
                        text = users!!.name,
                        style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 35.sp),
                        modifier = Modifier.constrainAs(nameRef) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                        }
                    )

                    Image(
                        painter = rememberAsyncImagePainter(model = users!!.imageUrl),
                        contentDescription = "User Profile Image",
                        modifier = Modifier
                            .constrainAs(imageRef) {
                                top.linkTo(nameRef.bottom)
                                end.linkTo(parent.end)
                            }
                            .size(120.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    Text(
                        text = users!!.username,
                        fontSize = 20.sp,
                        modifier = Modifier.constrainAs(usernameRef) {
                            top.linkTo(nameRef.bottom)
                            start.linkTo(parent.start)
                        }
                    )

                    Text(
                        text = users!!.bio,
                        fontSize = 20.sp,
                        modifier = Modifier.constrainAs(bioRef) {
                            top.linkTo(usernameRef.bottom)
                            start.linkTo(parent.start)
                        }
                    )

                    Text(
                        text = "${followersList?.size ?: 0} followers",
                        fontSize = 20.sp,
                        modifier = Modifier.constrainAs(followersRef) {
                            top.linkTo(bioRef.bottom)
                            start.linkTo(parent.start)
                        }
                    )

                    Text(
                        text = "${followingList?.size ?: 0} following",
                        fontSize = 20.sp,
                        modifier = Modifier.constrainAs(followingRef) {
                            top.linkTo(followersRef.bottom)
                            start.linkTo(parent.start)
                        }
                    )

                    ElevatedButton(
                        onClick = {
                            if (currentUserId.isNotEmpty()) {
                                if (isFollowingState.value) {
                                    userViewModel.unfollowUser(uid, currentUserId)
                                } else {
                                    userViewModel.followUsers(uid, currentUserId)
                                }
                                isFollowingState.value = !isFollowingState.value
                            }
                        },
                        modifier = Modifier.constrainAs(buttonRef) {
                            top.linkTo(followingRef.bottom)
                            start.linkTo(parent.start)
                        }
                    ) {
                        Text(text = if (isFollowingState.value) "Unfollow" else "Follow")
                    }

                }
            }
        }

        if (posts != null && users != null) {
            items(posts!!) { post ->
                PostItem(
                    post = post,
                    users = users!!,
                    navHostController = navHostController,
                    userId = currentUserId,
                    userName = userName,
                    homeViewModel = homeViewModel
                )
            }
        }
    }
}
