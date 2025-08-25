package com.falahlab.fencedroute.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.falahlab.fencedroute.model.PostModel
import com.falahlab.fencedroute.viewmodel.HomeViewModel
import com.google.firebase.database.FirebaseDatabase
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPostScreen(
    postUserId: String,
    postId: String,
    homeViewModel: HomeViewModel = viewModel(),
    navController: NavHostController
) {
    val context = LocalContext.current
    var post by remember { mutableStateOf<PostModel?>(null) }
    var text by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // ✅ Load post data once
    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance().getReference("posts")
            .child(postUserId)
            .child(postId)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.getValue(PostModel::class.java)?.let {
                    post = it
                    text = it.post
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Post") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) { // ✅ Works now
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (text.isNotBlank() && post != null) {
                                isSaving = true
                                val updated = post!!.copy(post = text)
                                homeViewModel.updatePost(postUserId, postId, updated) { success ->
                                    isSaving = false
                                    if (success) {
                                        Toast.makeText(context, "Post updated", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } else {
                                        Toast.makeText(context, "Failed to update", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Save", color = Color.Blue)
                    }
                }
            )
        }
    ) { padding ->
        if (post == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp) // ✅ Increased height (~5x default)
                        .verticalScroll(scrollState), // ✅ Scroll if overflow
                    label = { Text("Post content") },
                    maxLines = Int.MAX_VALUE, // ✅ Allow unlimited lines
                    singleLine = false
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isSaving) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
