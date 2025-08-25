package com.falahlab.fencedroute.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.*
import com.falahlab.fencedroute.model.Product
import com.falahlab.fencedroute.model.Shop
import com.falahlab.fencedroute.utils.TebiStorageManagerProductPicture
import com.falahlab.fencedroute.utils.TebiStorageManagerShopPicture
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.*

class MarketViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()

    // Shop Form state
    val shopName = MutableLiveData("")
    val shopDescription = MutableLiveData("")
    val shopAddress = MutableLiveData("")
    val shopPhotoUri = MutableLiveData<Uri?>(null)
    val deliveryFee = MutableLiveData("")


    // Product Form state
    val productCategory = MutableLiveData("")
    val productSubCategory = MutableLiveData("")
    val productName = MutableLiveData("")
    val productDescription = MutableLiveData("")
    val productPrice = MutableLiveData("")
    val productQuantity = MutableLiveData("")
    val productStock = MutableLiveData("")
    val productPhotoUri = MutableLiveData<Uri?>(null)
    val productDiscount = MutableLiveData("")

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _shopCreated = MutableLiveData(false)
    val shopCreated: LiveData<Boolean> = _shopCreated

    private val _productAdded = MutableLiveData(false)
    val productAdded: LiveData<Boolean> = _productAdded

    private val currentUserId: String? get() = auth.currentUser?.uid

    private val _lastCreatedShopId = MutableStateFlow<String?>(null)
    val lastCreatedShopId: StateFlow<String?> = _lastCreatedShopId

    private val _shopData = MutableStateFlow<Map<String, Map<String, Shop>>>(emptyMap())
    val shopData: StateFlow<Map<String, Map<String, Shop>>> = _shopData

    private val _hasExistingShop = MutableLiveData<Boolean>(false)
    val hasExistingShop: LiveData<Boolean> = _hasExistingShop

    fun checkIfShopExists() {
        val userId = currentUserId ?: return

        db.getReference("market")
            .child(userId)
            .get()
            .addOnSuccessListener { snapshot ->
                val exists = snapshot.childrenCount > 0
                _hasExistingShop.value = exists

                if (exists) {
                    val shopId = snapshot.children.first().key
                    _lastCreatedShopId.value = shopId
                }
            }
    }

    fun fetchShops() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ref = db.getReference("market")
                val dataSnapshot = ref.get().await()

                val allShops = mutableMapOf<String, MutableMap<String, Shop>>()

                for (userSnapshot in dataSnapshot.children) {
                    val userId = userSnapshot.key ?: continue
                    val shopMap = mutableMapOf<String, Shop>()

                    for (shopSnapshot in userSnapshot.children) {
                        val shopId = shopSnapshot.key ?: continue
                        val shop = shopSnapshot.getValue(Shop::class.java) ?: continue

                        // Handle nested categories
                        val categoriesSnapshot = shopSnapshot.child("categories")
                        val categoryMap = mutableMapOf<String, MutableMap<String, MutableMap<String, Product>>>()

                        for (categorySnapshot in categoriesSnapshot.children) {
                            val categoryName = categorySnapshot.key ?: continue
                            val subcategoryMap = mutableMapOf<String, MutableMap<String, Product>>()

                            for (subCategorySnapshot in categorySnapshot.children) {
                                val subCategoryName = subCategorySnapshot.key ?: continue
                                val productMap = mutableMapOf<String, Product>()

                                for (productSnapshot in subCategorySnapshot.children) {
                                    val product = productSnapshot.getValue(Product::class.java)
                                    if (product != null && product.productId.isNotEmpty()) {
                                        productMap[product.productId] = product
                                    }
                                }

                                subcategoryMap[subCategoryName] = productMap
                            }

                            categoryMap[categoryName] = subcategoryMap
                        }

                        shopMap[shopId] = shop.copy(categories = categoryMap)
                    }

                    allShops[userId] = shopMap
                }

                _shopData.value = allShops
            } catch (e: Exception) {
                _error.postValue("Failed to fetch shops: ${e.localizedMessage}")
            }
        }
    }







    fun clearErrors() {
        _error.value = null
    }



    fun createShop(context: Context) {
        val userId = currentUserId ?: run {
            _error.value = "User not logged in"
            return
        }

        val name = shopName.value?.trim()
        val description = shopDescription.value?.trim()
        val address = shopAddress.value?.trim()
        val photoUri = shopPhotoUri.value

        if (name.isNullOrEmpty() || description.isNullOrEmpty() || address.isNullOrEmpty() || photoUri == null) {
            _error.value = "Please fill all shop fields and select a photo"
            return
        }

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val tebiStorage = TebiStorageManagerShopPicture(context)
                val shopId = "shopId_${UUID.randomUUID()}"
                val photoUrl = withContext(Dispatchers.IO) {
                    tebiStorage.uploadImage(photoUri, "$userId/$shopId")
                } ?: throw Exception("Shop photo upload failed")

                val shopData = mapOf(
                    "shopId" to shopId,
                    "shopName" to name,
                    "shopDescription" to description,
                    "shopAddress" to address,
                    "shopPhoto" to photoUrl,
                    "userId" to userId,
                    "timestamp" to System.currentTimeMillis(),
                    "rating" to 0.0,
                    "deliveryFee" to (deliveryFee.value?.toDoubleOrNull() ?: 0.0)
                )

                db.getReference("market")
                    .child(userId)
                    .child(shopId)
                    .setValue(shopData)
                    .await()

                // <-- Set the last created shopId here:
                _lastCreatedShopId.value = shopId
                _hasExistingShop.value = true
                _hasExistingShop.value = true
                _shopCreated.value = true
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to create shop"
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun addProduct(context: Context, shopId: String) {
        val userId = currentUserId ?: run {
            _error.value = "User not logged in"
            return
        }

        val category = productCategory.value?.trim()
        val subCategory = productSubCategory.value?.trim()
        val name = productName.value?.trim()
        val description = productDescription.value?.trim()
        val priceText = productPrice.value?.trim()
        val quantity = productQuantity.value?.trim()
        val stockText = productStock.value?.trim()
        val photoUri = productPhotoUri.value

        if (category.isNullOrEmpty() || subCategory.isNullOrEmpty() || name.isNullOrEmpty() ||
            description.isNullOrEmpty() || priceText.isNullOrEmpty() || quantity.isNullOrEmpty() ||
            stockText.isNullOrEmpty() || photoUri == null
        ) {
            _error.value = "Please fill all product fields and select a photo"
            return
        }

        val price = priceText.toDoubleOrNull()
        val stock = stockText.toIntOrNull()
        if (price == null || stock == null) {
            _error.value = "Please enter valid price and stock values"
            return
        }

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val tebiStorage = TebiStorageManagerProductPicture(context)
                val productId = "productId_${UUID.randomUUID()}"
                val photoUrl = withContext(Dispatchers.IO) {
                    tebiStorage.uploadImage(photoUri, "$userId/$shopId/$productId")
                } ?: throw Exception("Product photo upload failed")

                val productData = mapOf(
                    "productId" to productId,
                    "productName" to name,
                    "productDescription" to description,
                    "productPhoto" to photoUrl,
                    "productQuantity" to quantity,
                    "productPrice" to price,
                    "stock" to stock,
                    "timestamp" to System.currentTimeMillis(),
                    "rating" to 0.0,
                    "discount" to (productDiscount.value ?: "0%"),
                    "shopId" to shopId
                )

                db.getReference("market")
                    .child(userId)
                    .child(shopId)
                    .child("categories")
                    .child(category)
                    .child(subCategory)
                    .child(productId)
                    .setValue(productData)
                    .await()

                _productAdded.value = true
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to add product"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
