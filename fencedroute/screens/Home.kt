package com.falahlab.fencedroute.screens


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.falahlab.fencedroute.item_view.PostItem
import com.falahlab.fencedroute.navigation.Routes
import com.falahlab.fencedroute.viewmodel.BotViewModel
import com.falahlab.fencedroute.viewmodel.HomeViewModel
import com.falahlab.fencedroute.viewmodel.PostsUiState
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.distinctUntilChanged



@OptIn(ExperimentalAnimationApi::class)
@Composable
fun Home(navHostController: NavHostController, botViewModel: BotViewModel) {
    val homeViewModel: HomeViewModel = viewModel()
    val postsState by homeViewModel.postsState.observeAsState(PostsUiState.Loading)

    val context = LocalContext.current
    val userId = FirebaseAuth.getInstance().currentUser!!.uid
    val userName = com.falahlab.fencedroute.utils.SharedPref.getUserName(context)


    val scrollState = rememberLazyListState()
    var showInput by remember { mutableStateOf(true) }
    var previousScrollOffset by remember { mutableStateOf(0) }

    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collect { offset ->
                val delta = offset - previousScrollOffset
                if (kotlin.math.abs(delta) > 10) {
                    showInput = delta < 0 || offset == 0
                    previousScrollOffset = offset
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // Bot input bar
        AnimatedContent(
            targetState = showInput,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) with fadeOut(animationSpec = tween(300))
            },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .animateContentSize()
        ) { isVisible ->
            if (isVisible) {
                BotInputHomePage(
                    viewModel = botViewModel,
                    onNavigateToChat = {
                        navHostController.navigate(Routes.ChatBot.routes)
                    }
                )
            }
        }


        when (postsState) {
            is PostsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }


            is PostsUiState.Error -> {
                // ✅ Show error message
                androidx.compose.material3.Text(
                    text = "Error: ${(postsState as PostsUiState.Error).message}",
                    modifier = Modifier.fillMaxSize()
                )
            }

            is PostsUiState.Success -> {
                val postsAndUsers = (postsState as PostsUiState.Success).data

                LazyColumn(
                    state = scrollState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp)
                ) {
                    items(postsAndUsers) { pair ->
                        PostItem(
                            post = pair.first,
                            users = pair.second,
                            navHostController = navHostController,
                            userId = userId,
                            userName = userName,
                            homeViewModel = homeViewModel
                        )
                    }
                }
            }
        }

    }
}

        @Composable
        fun BotInputHomePage(
            viewModel: BotViewModel,
            onNavigateToChat: () -> Unit
        ) {
            MessageInput(
                onMessageSend = { message ->
                    viewModel.sendMessage(message)
                    onNavigateToChat()
                }
            )
        }
