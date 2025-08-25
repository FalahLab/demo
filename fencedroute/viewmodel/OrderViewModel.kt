package com.falahlab.fencedroute.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falahlab.fencedroute.model.Order
import com.falahlab.fencedroute.model.OrderItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class OrderViewModel : ViewModel() {
    private val db = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders

    fun fetchOrders() {
        val userId = auth.currentUser?.uid ?: return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snapshot = db.getReference("orders").child(userId).get().await()
                val orderList = mutableListOf<Order>()

                for (orderSnap in snapshot.children) {
                    val orderId = orderSnap.child("orderId").getValue(String::class.java) ?: continue
                    val deliveryMethod = orderSnap.child("deliveryMethod").getValue(String::class.java) ?: ""
                    val paymentMethod = orderSnap.child("paymentMethod").getValue(String::class.java) ?: ""
                    val status = orderSnap.child("orderStatus").getValue(String::class.java) ?: "Pending"
                    val timestamp = orderSnap.child("timestamp").getValue(Long::class.java) ?: 0L
                    val totalPrice = orderSnap.child("totalPrice").getValue(Double::class.java) ?: 0.0

                    val itemsList = mutableListOf<OrderItem>()
                    val itemsSnapshot = orderSnap.child("items")
                    for (itemSnap in itemsSnapshot.children) {
                        val item = OrderItem(
                            productId = itemSnap.child("productId").getValue(String::class.java) ?: "",
                            productName = itemSnap.child("productName").getValue(String::class.java) ?: "",
                            productPhoto = itemSnap.child("productPhoto").getValue(String::class.java) ?: "",
                            quantity = itemSnap.child("quantity").getValue(Int::class.java) ?: 0,
                            price = itemSnap.child("price").getValue(Double::class.java) ?: 0.0,
                            shopId = itemSnap.child("shopId").getValue(String::class.java) ?: ""
                        )
                        itemsList.add(item)
                    }

                    orderList.add(
                        Order(
                            orderId = orderId,
                            userId = userId,
                            deliveryMethod = deliveryMethod,
                            paymentMethod = paymentMethod,
                            orderStatus = status,
                            timestamp = timestamp,
                            totalPrice = totalPrice,
                            items = itemsList
                        )
                    )
                }

                _orders.value = orderList
            } catch (e: Exception) {
                Log.e("OrderViewModel", "Error fetching orders: ${e.message}")
            }
        }
    }
}
