// File: CartViewModel.kt
package com.falahlab.fencedroute.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falahlab.fencedroute.model.CartItem
import com.falahlab.fencedroute.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CartViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    val totalPrice: StateFlow<Double> = _cartItems.map { items ->
        items.sumOf { it.product.productPrice * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val TAG = "CartViewModel"

    fun addToCart(product: Product) {
        _cartItems.update { currentItems ->
            val existing = currentItems.find { it.product.productId == product.productId }
            val updatedList = if (existing != null) {
                currentItems.map {
                    if (it.product.productId == product.productId) it.copy(quantity = it.quantity + 1)
                    else it
                }
            } else {
                currentItems + CartItem(product)
            }
            updatedList
        }
    }

    fun removeFromCart(productId: String) {

        _cartItems.update { currentItems ->
            val updated = currentItems.filterNot { it.product.productId == productId }

            updated
        }
    }

    fun updateQuantity(productId: String, quantity: Int) {
        if (quantity < 1) {

            return
        }

        _cartItems.update { currentItems ->
            val updated = currentItems.map {
                if (it.product.productId == productId) it.copy(quantity = quantity)
                else it
            }

            updated
        }
    }

    fun isProductInCart(productId: String): Boolean {
        val inCart = _cartItems.value.any { it.product.productId == productId }

        return inCart
    }

    fun clearCart() {

        _cartItems.value = emptyList()

    }



    fun placeOrder(
        deliveryMethod: String,
        paymentMethod: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val user = auth.currentUser
        if (user == null) {
            onError(Exception("User not logged in"))
            return
        }

        val userId = user.uid
        val currentCartItems = _cartItems.value
        if (currentCartItems.isEmpty()) {
            onError(Exception("Cart is empty"))
            return
        }

        val orderId = UUID.randomUUID().toString()

        val orderData = mapOf(
            "orderId" to orderId,
            "userId" to userId,
            "items" to currentCartItems.map { item ->
                mapOf(
                    "productId" to item.product.productId,
                    "productName" to item.product.productName,
                    "productPhoto" to item.product.productPhoto,
                    "quantity" to item.quantity,
                    "price" to item.product.productPrice,
                    "shopId" to item.product.shopId  // Use shopId instead of sellerId
                )
            },
            "totalPrice" to currentCartItems.sumOf { it.product.productPrice * it.quantity },
            "deliveryMethod" to deliveryMethod,
            "paymentMethod" to paymentMethod,
            "orderStatus" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )

        viewModelScope.launch {
            try {
                currentCartItems.forEach { item ->
                    Log.d(TAG, "Shop ID for product ${item.product.productId}: ${item.product.shopId}")
                }
                // Save order under buyer's orders
                db.getReference("orders")
                    .child(userId)
                    .child(orderId)
                    .setValue(orderData)
                    .await()

                // Group cart items by shopId to save orders per shop owner
                val ordersByShop = currentCartItems.groupBy { it.product.shopId }

                // Save order for each shop owner
                ordersByShop.forEach { (shopId, items) ->
                    val orderForShop = orderData.toMutableMap()
                    orderForShop["items"] = items.map { item ->
                        mapOf(
                            "productId" to item.product.productId,
                            "productName" to item.product.productName,
                            "productPhoto" to item.product.productPhoto,
                            "quantity" to item.quantity,
                            "price" to item.product.productPrice
                        )
                    }

                    // Assuming shopId corresponds to the node under sellerOrders
                    db.getReference("sellerOrders")
                        .child(shopId)
                        .child(orderId)
                        .setValue(orderForShop)
                        .await()
                }

                clearCart()
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }



}

