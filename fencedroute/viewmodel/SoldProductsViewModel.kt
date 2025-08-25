package com.falahlab.fencedroute.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falahlab.fencedroute.model.SoldOrder
import com.falahlab.fencedroute.model.SoldOrderItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SoldProductsViewModel : ViewModel() {
    private val db = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _soldOrders = MutableStateFlow<List<SoldOrder>>(emptyList())
    val soldOrders: StateFlow<List<SoldOrder>> = _soldOrders

    fun fetchSoldOrders() {
        val userId = auth.currentUser?.uid ?: return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Step 1: Look up shopId from market/{userId}
                val shopSnapshot = db.getReference("market").child(userId).get().await()
                val shopId = shopSnapshot.children.firstOrNull()?.key ?: return@launch

                // Step 2: Now fetch orders under sellerOrders/{shopId}
                val snapshot = db.getReference("sellerOrders").child(shopId).get().await()
                val orderList = mutableListOf<SoldOrder>()

                for (orderSnap in snapshot.children) {
                    val orderId =
                        orderSnap.child("orderId").getValue(String::class.java) ?: continue
                    val userIdFromOrder =
                        orderSnap.child("userId").getValue(String::class.java) ?: ""
                    val deliveryMethod =
                        orderSnap.child("deliveryMethod").getValue(String::class.java) ?: ""
                    val paymentMethod =
                        orderSnap.child("paymentMethod").getValue(String::class.java) ?: ""
                    val status =
                        orderSnap.child("orderStatus").getValue(String::class.java) ?: "Pending"
                    val timestamp = orderSnap.child("timestamp").getValue(Long::class.java) ?: 0L
                    val totalPrice =
                        orderSnap.child("totalPrice").getValue(Double::class.java) ?: 0.0

                    val itemsList = mutableListOf<SoldOrderItem>()
                    val itemsSnapshot = orderSnap.child("items")
                    for (itemSnap in itemsSnapshot.children) {
                        val item = SoldOrderItem(
                            productId = itemSnap.child("productId").getValue(String::class.java)
                                ?: "",
                            productName = itemSnap.child("productName").getValue(String::class.java)
                                ?: "",
                            productPhoto = itemSnap.child("productPhoto")
                                .getValue(String::class.java) ?: "",
                            quantity = itemSnap.child("quantity").getValue(Int::class.java) ?: 0,
                            price = itemSnap.child("price").getValue(Double::class.java) ?: 0.0
                        )
                        itemsList.add(item)
                    }


                    // 🔍 Fetch buyer's name from users/{userId}
                    val buyerSnapshot = db.getReference("users").child(userIdFromOrder).get().await()
                    val buyerName = buyerSnapshot.child("name").getValue(String::class.java) ?: "Unknown"

                    orderList.add(
                        SoldOrder(
                            orderId = orderId,
                            userId = userIdFromOrder,
                            buyerName = buyerName,
                            deliveryMethod = deliveryMethod,
                            paymentMethod = paymentMethod,
                            orderStatus = status,
                            timestamp = timestamp,
                            totalPrice = totalPrice,
                            items = itemsList
                        )
                    )
                }

                _soldOrders.value = orderList
            } catch (e: Exception) {
                Log.e("SoldProductsVM", "Failed to load sold orders: ${e.message}")
            }
        }
    }
}