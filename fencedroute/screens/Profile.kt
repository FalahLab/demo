package com.falahlab.fencedroute.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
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
fun Profile(navHostController: NavHostController) {

    val authViewModel: AuthViewModel = viewModel()
    val firebaseUser by authViewModel.firebaseUser.observeAsState(null)


    val context = LocalContext.current

    val userViewModel: UserViewModel = viewModel()
    val posts by userViewModel.posts.observeAsState(null)

    val followersList by userViewModel.followersList.observeAsState(null)
    val followingList by userViewModel.followingList.observeAsState(null)


    val homeViewModel: HomeViewModel = viewModel()
    val userName = SharedPref.getUserName(context)
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var currentUserId = ""

    if (FirebaseAuth.getInstance().currentUser != null)
        currentUserId = FirebaseAuth.getInstance().currentUser!!.uid
    if (currentUserId!="") {
        userViewModel.getfollowers(currentUserId)
        userViewModel.getfollowing(currentUserId)
    }

    val user = UserModel(
        name = SharedPref.getName(context),
        username = SharedPref.getUserName(context),
        bio = SharedPref.getBio(context),
        imageUrl = SharedPref.getImage(context)
    )

    if (firebaseUser != null)
        userViewModel.fetchPosts(firebaseUser!!.uid)


    LaunchedEffect(firebaseUser) {
        if (firebaseUser == null) {
            navHostController.navigate(Routes.Login.routes) {
                popUpTo(navHostController.graph.startDestinationId)
                launchSingleTop = true
            }
        }
    }


    LazyColumn() {
        item {

            ConstraintLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                val (text, logo, userName, bio, followers, following,
                    editProfile, logout, button, shop, shopsoled,ordered) = createRefs()



                Text(
                    text = SharedPref.getName(context), style = TextStyle(
                        fontWeight = FontWeight.Bold, fontSize = 35.sp
                    ), modifier = Modifier.constrainAs(text) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)


                    })

                Image(
                    painter = rememberAsyncImagePainter(model = SharedPref.getImage(context)),
                    contentDescription = "user profile image",
                    modifier = Modifier
                        .constrainAs(logo) {
                            top.linkTo(text.bottom)
                            end.linkTo(parent.end)
                        }
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop)
                Text(
                    text = SharedPref.getUserName(context), style = TextStyle(
                        fontSize = 20.sp
                    ), modifier = Modifier.constrainAs(userName) {
                        top.linkTo(text.bottom)
                        start.linkTo(parent.start)

                    })


                Text(
                    text = SharedPref.getBio(context), style = TextStyle(
                        fontSize = 20.sp
                    ), modifier = Modifier.constrainAs(bio) {
                        top.linkTo(userName.bottom)
                        start.linkTo(parent.start)

                    })


                Text(
                    text = "${followersList!!.size} followers", style = TextStyle(
                        fontSize = 20.sp
                    ), modifier = Modifier.constrainAs(followers) {
                        top.linkTo(bio.bottom)
                        start.linkTo(parent.start)

                    })

                Text(
                    text = "${followingList!!.size} following", style = TextStyle(
                        fontSize = 20.sp
                    ), modifier = Modifier.constrainAs(following) {
                        top.linkTo(followers.bottom)
                        start.linkTo(parent.start)
                    })



                ElevatedButton(
                    onClick = { authViewModel.logout() },
                    modifier = Modifier.constrainAs(button) {
                        top.linkTo(following.bottom)
                        start.linkTo(parent.start)
                    }) { Text("Logout") }

                ElevatedButton(
                    onClick = { navHostController.navigate(Routes.orderedProducts.routes) },
                    modifier = Modifier.constrainAs(ordered) {
                        top.linkTo(logo.bottom, margin = 16.dp)
                        end.linkTo(parent.end)
                    }
                ) {
                    Text("Orderd Products")
                }


            }


        }
        items(posts ?: emptyList()) { pair ->
            PostItem(
                post = pair,
                users = user,
                navHostController = navHostController,
                userId = userId,
                userName = userName,
                homeViewModel = homeViewModel
            )
        }
    }


}