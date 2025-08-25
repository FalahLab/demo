package com.falahlab.fencedroute.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.lifecycle.*
import com.falahlab.fencedroute.model.PostModel
import com.falahlab.fencedroute.utils.SharedPref
import com.falahlab.fencedroute.utils.TebiStorageManagerPostPicture
import com.falahlab.fencedroute.utils.fixImageOrientation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddPostViewModel : ViewModel() {
    private val TAG = "AddPostViewModel"

    private val db = FirebaseDatabase.getInstance()
    private val postsRef = db.getReference("posts")

    private val _isPosted = MutableLiveData<Boolean>()
    val isPosted: LiveData<Boolean> get() = _isPosted

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun savePost(postText: String, imageUri: Uri?, context: Context,  bannerColor: Color, fontSize: TextUnit,
                 rotationDegrees: Float) {
        viewModelScope.launch {
            _isLoading.postValue(true)
            val finalBitmap: Bitmap? = imageUri?.let {
                val baseBitmap = context.fixImageOrientation(it)
                baseBitmap?.let { bmp ->
                    if (rotationDegrees % 360f != 0f) {
                        val matrix = Matrix().apply { postRotate(rotationDegrees) }
                        Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
                    } else {
                        bmp
                    }
                }
            }
            try {
                val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
                    _isPosted.postValue(false)
                    _isLoading.postValue(false)
                    return@launch
                }

                val username = SharedPref.getUserName(context)
                val tebi = TebiStorageManagerPostPicture(context)

                val imageUrl = if (finalBitmap != null) {
                    withContext(Dispatchers.IO) {
                        tebi.uploadPostBitmap(finalBitmap, userId) ?: ""
                    }
                } else {
                    ""
                }


                val newPostRef = postsRef.child(userId).push()
                val postId = newPostRef.key
                Log.d(TAG, "Generated new postId: $postId")

                if (postId == null) {
                    Log.e(TAG, "Failed to generate postId")
                    _isPosted.postValue(false)
                    _isLoading.postValue(false)
                    return@launch
                }

                val postData = PostModel(
                    postId = postId,
                    post = postText,
                    image = imageUrl,
                    userId = userId,
                    userName = username,
                    timeStamp = System.currentTimeMillis().toString(),
                    bannerColor = bannerColor.toHex(),
                    fontSize = fontSize.value.toInt()
                )

                Log.d(TAG, "Saving post with data: $postData")
                newPostRef.setValue(postData)
                    .addOnSuccessListener {
                        Log.d(TAG, "Post saved successfully with id: $postId")
                        _isPosted.postValue(true)
                    }
                    .addOnFailureListener {
                        Log.e(TAG, "Failed to save post: ${it.message}")
                        _isPosted.postValue(false)
                    }


            } catch (e: Exception) {
                Log.e(TAG, "Post error: ${e.message}")
                _isPosted.postValue(false)
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

}

fun Color.toHex(): String {
    return String.format("#%02X%02X%02X",
        (red * 255).toInt(),
        (green * 255).toInt(),
        (blue * 255).toInt()
    )
}
