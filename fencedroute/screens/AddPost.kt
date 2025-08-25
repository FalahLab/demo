package com.falahlab.fencedroute.screens



import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.rememberAsyncImagePainter
import com.falahlab.fencedroute.R
import com.falahlab.fencedroute.navigation.Routes
import com.falahlab.fencedroute.ui.theme.bannerColors
import com.falahlab.fencedroute.utils.SharedPref
import com.falahlab.fencedroute.utils.fixImageOrientation
import com.falahlab.fencedroute.viewmodel.AddPostViewModel
import java.io.File


@Composable
fun AddPost(navHostController: NavHostController) {

    val postViewModel: AddPostViewModel = viewModel()
    val isPosted by postViewModel.isPosted.observeAsState()
    val isUploading by postViewModel.isLoading.observeAsState(false)

    var rotationDegrees by remember { mutableStateOf(0f) }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current
    var post by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var selectedColor by remember { mutableStateOf(bannerColors[0]) }

    var expanded by remember { mutableStateOf(false) }


    val permissionRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else Manifest.permission.READ_EXTERNAL_STORAGE

    val launcher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? ->
            imageUri = uri
            imageBitmap = uri?.let { context.fixImageOrientation(it) }
        }


    val permissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) {

                isGranted: Boolean ->
            if (isGranted) {

            } else {


            }

        }

    val cameraImageUri = remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            val uri = cameraImageUri.value
            imageUri = uri
            imageBitmap = uri?.let { context.fixImageOrientation(it) } // Load corrected bitmap
        }
    }


    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                launchCamera(context, cameraImageUri, cameraLauncher)
            } else {
                Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }



    var textSize by remember { mutableStateOf(60.sp) }
    val minFontSize = 17.sp
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val scrollState = rememberScrollState()

    var boxHeightPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current
    val boxHeightDp = with(density) { boxHeightPx.toDp() }


    LaunchedEffect(textLayoutResult) {
        textLayoutResult?.let { layout ->
            if (layout.hasVisualOverflow && textSize > minFontSize) {
                textSize = (textSize.value - 2).coerceAtLeast(minFontSize.value).sp
            }
        }
    }


    LaunchedEffect(boxHeightDp, post) {
        if (boxHeightDp >= 350.dp) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }


    LaunchedEffect(isPosted) {
        if (isPosted == true) {
            post = ""
            imageUri = null
            Toast.makeText(context, "Post Added", Toast.LENGTH_SHORT).show()

            navHostController.navigate(Routes.Home.routes) {
                popUpTo(Routes.AddPost.routes) {
                    inclusive = true
                }

            }

        }


    }



    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {

        val (crossPic, text, logo, userName, editText, camera, colorPicker, attachMedia, replyText, button, imageBox) = createRefs()




        Image(
            painter = rememberAsyncImagePainter(model = SharedPref.getImage(context)),
            contentDescription = "user profile image",
            modifier = Modifier
                .constrainAs(logo) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                }
                .size(36.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop)
        Text(
            text = SharedPref.getUserName(context), style = TextStyle(
                fontSize = 20.sp
            ), modifier = Modifier.constrainAs(userName) {
                top.linkTo(logo.top)
                start.linkTo(logo.end, margin = 16.dp)
                bottom.linkTo(logo.bottom)

            })

/*  Text(
       text = "Add Post",
       style = TextStyle(
           fontWeight = FontWeight.Bold,
           fontSize = 20.sp
       ),
       modifier = Modifier.constrainAs(text) {
           top.linkTo(logo.top)
           bottom.linkTo(logo.bottom)
           end.linkTo(parent.end)


       }
   )
*/

        Box(
            modifier = Modifier

                .fillMaxWidth()
                .height(250.dp)
                .background(
                    color = selectedColor,
                    shape = RoundedCornerShape(8.dp)
                )
                .constrainAs(editText) {
                    top.linkTo(userName.bottom, margin = 12.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }

        ) {
       BasicTextFieldWithHint(
           hint = "What should be on your mind?",
           value = post,
           onValueChange = { post = it },
           modifier = Modifier.fillMaxSize().padding(8.dp).size(46.dp)
       )
   }



// Horizontal popup dialog for color choices
   if (expanded) {
       androidx.compose.material3.AlertDialog(
           onDismissRequest = { expanded = false },
           confirmButton = {},
           text = {
               LazyRow(
                   horizontalArrangement = Arrangement.spacedBy(12.dp),
                   modifier = Modifier.padding(vertical = 16.dp)
               ) {
                   items(bannerColors.size) { index ->
                       val color = bannerColors[index]
                       Box(
                           modifier = Modifier
                               .size(40.dp)
                               .clip(CircleShape)
                               .background(color)
                               .border(
                                   width = if (selectedColor == color) 3.dp else 1.dp,
                                   color = if (selectedColor == color) Color.Black else Color.Gray,
                                   shape = CircleShape
                               )
                               .clickable {
                                   selectedColor = color
                                   expanded = false
                               }
                       )
                   }
               }
           }
       )
   }


        Image(
            painter = painterResource(id = R.drawable.baseline_camera_alt_24),
            contentDescription = "Take Photo",
            modifier = Modifier
                .constrainAs(camera) {
                    top.linkTo(editText.bottom)
                    start.linkTo(editText.start)
                }
                .padding(top = 10.dp, start = 40.dp)
                .size(40.dp)
                .clickable {
                    val isGranted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED

                    if (isGranted) {
                        launchCamera(context, cameraImageUri, cameraLauncher)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }

        )

        // rainbow color picker button
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .constrainAs(colorPicker) {
                    top.linkTo(editText.bottom)
                    start.linkTo(camera.start)
                    end.linkTo(attachMedia.end)
                },
            contentAlignment = Alignment.Center
        ) {
            // Rainbow circle button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(brush = Brush.sweepGradient(bannerColors))
                    .border(2.dp, Color.Black, RoundedCornerShape(10.dp))
                    .clickable { expanded = true }
            )
        }

   Image(
       painter = painterResource(id = R.drawable.baseline_attachment_24),
       contentDescription = "Attach Image",
       modifier = Modifier
           .constrainAs(attachMedia) {
               top.linkTo(editText.bottom)
               end.linkTo(editText.end)
           }
           .padding(top = 4.dp, end = 20.dp)
           .size(50.dp)
           .clickable {
               val isGranted = ContextCompat.checkSelfPermission(
                   context, permissionRequest
               ) == PackageManager.PERMISSION_GRANTED
               if (isGranted) {
                   launcher.launch("image/*")
               } else {
                   permissionLauncher.launch(permissionRequest)
               }
           }

   )


   //logic

   if (imageUri == null) {
       if (post.isNotBlank()) {

           Box(
               modifier = Modifier
                   .fillMaxWidth()
                   .then(
                       if (textSize == minFontSize) Modifier.heightIn(min = 250.dp, max = 350.dp)
                       else Modifier.height(250.dp)
                   )
                   .onSizeChanged { layoutSize ->
                       boxHeightPx = layoutSize.height
                   }
                   .background(
                       color = selectedColor,
                       shape = RoundedCornerShape(8.dp)
                   )
                   .constrainAs(imageBox) {
                       top.linkTo(userName.bottom, margin = 12.dp)
                       start.linkTo(parent.start)
                       end.linkTo(parent.end)
                   }


           ) {
               Text(
                   text = post,
                   style = TextStyle(
                       color = Color.Black,
                       fontSize = textSize,
                       fontWeight = FontWeight.Medium
                   ),
                   modifier = Modifier
                       .padding(8.dp)
                       .align(Alignment.Center)
                       .then(
                           if (boxHeightDp >= 350.dp) Modifier.verticalScroll(scrollState)
                           else Modifier
                       ),
                   maxLines = Int.MAX_VALUE,
                   softWrap = true,
                   onTextLayout = { textLayoutResult = it }
               )
           }
       }

   } else {

       Box(
           modifier = Modifier
               .fillMaxWidth()
               .height(250.dp)
               .background(
                   color = selectedColor,
                   shape = RoundedCornerShape(8.dp)
               )
               .constrainAs(imageBox) {
                   top.linkTo(editText.bottom, margin = 11.dp)
                   start.linkTo(editText.start)
                   end.linkTo(parent.end)
               }

       ) {
           imageBitmap?.let { bitmap ->
               Image(
                   bitmap = bitmap.asImageBitmap(),
                   contentDescription = "Selected Image",
                   modifier = Modifier
                       .fillMaxWidth()
                       .fillMaxHeight()
                       .graphicsLayer(rotationZ = rotationDegrees),
                   contentScale = ContentScale.Crop
               )
           }

           Icon(
               imageVector = Icons.Default.Close,
               contentDescription = "Remove Image",
               tint = Color.White,
               modifier = Modifier
                   .size(32.dp)
                   .align(Alignment.TopEnd)
                   .clickable { imageUri = null
                       imageBitmap = null
                   }
           )
           Row(
               modifier = Modifier
                   .fillMaxWidth()
                   .padding(top = 8.dp)
                   .align(Alignment.BottomCenter),
               horizontalArrangement = Arrangement.Center
           ) {
               IconButton(onClick = { rotationDegrees -= 90f }) {
                   Icon(
                       imageVector = Icons.Default.RotateLeft,
                       contentDescription = "Rotate Left",
                       tint = Color.White,
                       modifier = Modifier.size(32.dp)
                   )
               }
               IconButton(onClick = { rotationDegrees += 90f }) {
                   Icon(
                       imageVector = Icons.Default.RotateRight,
                       contentDescription = "Rotate Right",
                       tint = Color.White,
                       modifier = Modifier.size(32.dp)
                   )
               }

           }
       }
   }

   Text(
       text = "Anyone can reply", style = TextStyle(
           fontSize = 20.sp
       ), modifier = Modifier.constrainAs(replyText) {
           start.linkTo(parent.start, margin = 12.dp)
           bottom.linkTo(parent.bottom, margin = 12.dp)

       })
   TextButton(onClick = {

       if (post.isNotBlank() || imageUri != null) {
           postViewModel.savePost(post, imageUri, context, bannerColor = selectedColor, fontSize = textSize, rotationDegrees = rotationDegrees)
       } else {
           Toast.makeText(context, "Please write something or add an image", Toast.LENGTH_SHORT).show()
       }

   }, enabled = !isUploading,
       modifier = Modifier.constrainAs(button) {
       end.linkTo(parent.end, margin = 12.dp)
       bottom.linkTo(parent.bottom, margin = 12.dp)
   })
   {
       if (isUploading) {
           androidx.compose.material3.CircularProgressIndicator(
               modifier = Modifier.size(20.dp),
               strokeWidth = 2.dp,
           )
       } else {
           Text(
               text = "Post",
               style = TextStyle(
                   fontSize = 20.sp
               ),
           )
       }
   }
}
}






fun launchCamera(
context: Context,
cameraImageUri: MutableState<Uri?>,
cameraLauncher: androidx.activity.result.ActivityResultLauncher<Uri>
) {
val photoFile = File.createTempFile("camera_img_", ".jpg", context.cacheDir).apply {
   createNewFile()
   deleteOnExit()
}
val uri = FileProvider.getUriForFile(
   context,
   "${context.packageName}.provider",
   photoFile
)
cameraImageUri.value = uri
cameraLauncher.launch(uri)
}






@Composable
fun BasicTextFieldWithHint(
hint: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier
) {

Box(modifier = modifier) {
   if (value.isEmpty()) {
       Text(
           text = hint, color = Color.Gray
       )
   }

   BasicTextField(
       value = value,
       onValueChange = onValueChange,
       textStyle = TextStyle(color = Color.Black),
       modifier = Modifier.fillMaxWidth()
   )

}
}





