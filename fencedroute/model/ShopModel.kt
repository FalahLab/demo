package com.falahlab.fencedroute.model

data class Shop(
    var shopId: String = "",
    var shopName: String = "",
    var shopDescription: String = "",
    var shopPhoto: String = "",
    var shopAddress: String = "",
    var userId: String = "",
    var timestamp: Long = 0L,
    var deliveryFee: Double = 0.0,
    var rating: Double = 0.0,
    var categories: Map<String, Map<String, Map<String, Product>>> = emptyMap()
)

data class Product(
    var productId: String = "",
    var productName: String = "",
    var productDescription: String = "",
    var productPhoto: String = "",
    var productQuantity: String = "",
    var productPrice: Double = 0.0,
    var stock: Int = 0,
    var discount: String = "",
    var timestamp: Long = 0L,
    var rating: Double = 0.0,
    var reviews: Map<String, Review> = emptyMap(),
    val shopId: String = "",
    val sellerId: String = ""
)

data class Review(
    var userId: String = "",
    var reviewText: String = "",
    var rating: Int = 0,
    var timestamp: Long = 0L
)


data class CartItem(
    val product: Product,
    var quantity: Int = 1
)

data class Order(
    val orderId: String = "",
    val userId: String = "",
    val totalPrice: Double = 0.0,
    val deliveryMethod: String = "",
    val paymentMethod: String = "",
    val orderStatus: String = "Pending",
    val timestamp: Long = 0L,
    val items: List<OrderItem> = emptyList()
)

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val productPhoto: String = "",
    val quantity: Int = 0,
    val price: Double = 0.0,
    val shopId: String = "" // included only for buyer's copy
)

data class SoldOrder(
    val orderId: String = "",
    val userId: String = "",
    val buyerName: String = "",
    val totalPrice: Double = 0.0,
    val deliveryMethod: String = "",
    val paymentMethod: String = "",
    val orderStatus: String = "Pending",
    val timestamp: Long = 0L,
    val items: List<SoldOrderItem> = emptyList()
)

data class SoldOrderItem(
    val productId: String = "",
    val productName: String = "",
    val productPhoto: String = "",
    val quantity: Int = 0,
    val price: Double = 0.0
)
