package com.falahlab.fencedroute.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.falahlab.fencedroute.item_view.PostItem
import com.falahlab.fencedroute.utils.SharedPref
import com.falahlab.fencedroute.viewmodel.HomeViewModel
import com.falahlab.fencedroute.viewmodel.PostsUiState
import com.google.firebase.auth.FirebaseAuth


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: String?,
    homeViewModel: HomeViewModel = viewModel(),
    navHostController: NavHostController
) {
    val postsState by homeViewModel.postsState.observeAsState(PostsUiState.Loading)
    val context = LocalContext.current
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val userName = SharedPref.getUserName(context)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Post Detail") }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when (postsState) {
                is PostsUiState.Loading -> {
                    CircularProgressIndicator()
                }

                is PostsUiState.Error -> {
                    Text(
                        text = "Error: ${(postsState as PostsUiState.Error).message}"
                    )
                }

                is PostsUiState.Success -> {
                    val postsAndUsers = (postsState as PostsUiState.Success).data
                    val postWithUser = postsAndUsers.find { it.first.postId == postId }

                    when {
                        postWithUser != null -> {
                            PostItem(
                                post = postWithUser.first,
                                users = postWithUser.second,
                                navHostController = navHostController,
                                userId = userId,
                                userName = userName,
                                homeViewModel = homeViewModel
                            )
                        }

                        postId == null -> {
                            Text(text = "Post ID is missing")
                        }

                        else -> {
                            Text(text = "Post not found.")
                        }
                    }
                }
            }
        }
    }
}