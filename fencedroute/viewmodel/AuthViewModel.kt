package com.falahlab.fencedroute.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.*
import com.falahlab.fencedroute.model.UserModel
import com.falahlab.fencedroute.utils.SharedPref
import com.falahlab.fencedroute.utils.TebiStorageManager
import com.google.firebase.Firebase
import com.google.firebase.auth.*
import com.google.firebase.database.*
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()
    private val usersRef = db.getReference("users")

    private val _firebaseUser = MutableLiveData<FirebaseUser?>()
    val firebaseUser: LiveData<FirebaseUser?> get() = _firebaseUser

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    init {
        _firebaseUser.value = auth.currentUser
    }

    fun login(email: String, password: String, context: Context) {
        _isLoading.postValue(true)

        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
                _isLoading.postValue(false)
                if (it.isSuccessful) {
                    _firebaseUser.postValue(auth.currentUser)
                    getData(auth.currentUser!!.uid, context)
                } else {
                    val exception = it.exception
                    val errorMessage = when (exception) {
                        is FirebaseAuthInvalidUserException -> "No account found with this email. Please register first."

                        is FirebaseAuthInvalidCredentialsException -> "Incorrect password. Please try again."

                        is FirebaseAuthUserCollisionException -> "This email is already in use."

                        is FirebaseAuthWeakPasswordException -> "Password is too weak. Minimum 6 characters."

                        else -> exception?.localizedMessage ?: "Login failed. Please try again."
                    }
                    _error.postValue(errorMessage)
                }
            }
    }

    private fun getData(uid: String, context: Context) {


        usersRef.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val userData = snapshot.getValue(UserModel::class.java)
                userData?.let {
                    SharedPref.storeData(
                        it.name, it.email, it.bio, it.username, it.imageUrl, context
                    )
                } ?: run {
                    _error.postValue("User data not found.")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _error.postValue("Failed to retrieve user data: ${error.message}")
            }
        })
    }

    fun register(
        email: String,
        password: String,
        username: String,
        name: String,
        bio: String,
        imageUri: Uri,
        address: String,
        mobileNumber: String,
        context: Context
    ) {
        _isLoading.postValue(true)

        viewModelScope.launch {
            try {

                val mobileRef = db.getReference("mobileNumber").child(mobileNumber)
                val mobileSnapshot = mobileRef.get().await()
                if (mobileSnapshot.exists()) {
                    _error.postValue("This mobile number is already registered.")
                    _isLoading.postValue(false)
                    return@launch
                }


                // 1. Create user account
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val userId = authResult.user?.uid ?: throw Exception("User creation failed")

                Log.d("AuthViewModel", "User created successfully: $userId")


                // 2. First upload the image
                Log.d("AuthViewModel", "Starting image upload...")
                val tebi = TebiStorageManager(context)
                val imageUrl = withContext(Dispatchers.IO) {
                    tebi.uploadImage(imageUri, userId)
                }

                if (imageUrl == null) {
                    _error.postValue("Image upload failed. Please try again.")
                    _isLoading.postValue(false)
                    return@launch
                }

                Log.d("AuthViewModel", "Image uploaded successfully: $imageUrl")


                // 3. Save user data
                val userData = UserModel(
                    email = email, username = username, name = name, bio = bio, imageUrl = imageUrl, uid = userId, address = address, mobileNumber = mobileNumber
                )

                usersRef.child(userId).setValue(userData).await()
                db.getReference("mobileNumber").child(mobileNumber).setValue(userId).await()
                SharedPref.storeData(name, email, bio, username, imageUrl, context)

                Log.d("AuthViewModel", "User data saved successfully")

                // 4. Initialize Firestore following/followers
                val firestoreDb = Firebase.firestore
                val followersRef = firestoreDb.collection("followers").document(userId)
                val followingRef = firestoreDb.collection("following").document(userId)

                followersRef.set(mapOf("followersIds" to listOf<String>())).await()
                followingRef.set(mapOf("followingIds" to listOf<String>())).await()
                Log.d("AuthViewModel", "Firestore follower/following initialized")

                // 5. Notify UI
                _firebaseUser.postValue(auth.currentUser)
            } catch (dbError: Exception) {
                Log.e("AuthViewModel", "User data save failed. Deleting account...", dbError)
                auth.currentUser?.delete()?.addOnCompleteListener {
                    if (it.isSuccessful) {
                        Log.d("AuthViewModel", "User deleted due to failed DB write.")
                    } else {
                        Log.e("AuthViewModel", "Failed to delete user after DB failure.", it.exception)
                    }
                }
                _error.postValue("Registration failed during data save. Please try again.")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }


    fun logout() {
        auth.signOut()
        _firebaseUser.postValue(null)
    }

    fun clearError() {
        _error.postValue(null)
    }




}
