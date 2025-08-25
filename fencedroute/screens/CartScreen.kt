package com.falahlab.fencedroute.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.falahlab.fencedroute.model.CartItem
import com.falahlab.fencedroute.viewmodel.CartViewModel
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults



@Composable
fun CartScreen(
    cartViewModel: CartViewModel,
    onBackClick: () -> Unit,
    navController: NavController
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val totalPrice by cartViewModel.totalPrice.collectAsState()

    Scaffold(
        topBar = { CartTopBar(onBackClick) },
        bottomBar = {
            CartBottomBar(
                totalPrice = totalPrice,
                navController = navController,
                cartViewModel = cartViewModel
            )
        }
    ) { paddingValues ->
        CartContent(
            paddingValues = paddingValues,
            cartItems = cartItems,
            onRemoveItem = { productId -> cartViewModel.removeFromCart(productId) },
            onQuantityChange = { productId, quantity ->
                cartViewModel.updateQuantity(productId, quantity)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = { Text("Your Cart", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
        }
    )
}

@Composable
private fun CartContent(
    paddingValues: PaddingValues,
    cartItems: List<CartItem>,
    onRemoveItem: (String) -> Unit,
    onQuantityChange: (String, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
    ) {
        if (cartItems.isEmpty()) {
            EmptyCartMessage()
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(
                    items = cartItems,
                    key = { it.product.productId }
                ) { item ->
                    CartItemRow(
                        item = item,
                        onRemove = { onRemoveItem(item.product.productId) },
                        onQuantityChange = { quantity ->
                            onQuantityChange(item.product.productId, quantity)
                        }
                    )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun EmptyCartMessage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.ShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your cart is empty",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Browse our products and add some items to your cart",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onRemove: () -> Unit,
    onQuantityChange: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ✅ Product Image
            AsyncImage(
                model = item.product.productPhoto,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // ✅ Product Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.product.productName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "$${"%.2f".format(item.product.productPrice)}",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                // ✅ Quantity Stepper
                QuantitySelector(
                    currentQuantity = item.quantity,
                    onQuantityChange = onQuantityChange,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // ✅ Remove button
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


@Composable
fun QuantitySelector(
    currentQuantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .height(36.dp)
            .padding(horizontal = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            IconButton(
                onClick = { onQuantityChange(currentQuantity - 1) },
                enabled = currentQuantity > 1,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = currentQuantity.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )

            IconButton(
                onClick = { onQuantityChange(currentQuantity + 1) },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


@Composable
private fun CartBottomBar(
    totalPrice: Double,
    navController: NavController,
    cartViewModel: CartViewModel
) {
    var selectedDelivery by remember { mutableStateOf("Pickup from Store") }
    var selectedPayment by remember { mutableStateOf("Cash on Delivery") }

    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Total Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total:", style = MaterialTheme.typography.titleMedium)
                Text(
                    "$${"%.2f".format(totalPrice)}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Delivery Method
            Text("Delivery Method", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            DeliveryOptions(
                selectedOption = selectedDelivery,
                onOptionSelected = { selectedDelivery = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Payment Method
            Text("Payment Method", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            PaymentOptions(
                selectedOption = selectedPayment,
                onOptionSelected = { selectedPayment = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Checkout Button
            Button(
                onClick = {
                    cartViewModel.placeOrder(
                        selectedDelivery,
                        selectedPayment,
                        onSuccess = {
                            Log.d("CartScreen", "Order placed successfully")
                            navController.navigate("orderedProducts")
                        },
                        onError = { error ->
                            Log.e("CartScreen", "Failed to place order: ${error.message}")
                            // You can also show a snackbar/toast here with error.message
                        }
                    )
                },
                enabled = totalPrice > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Proceed to Checkout", style = MaterialTheme.typography.titleMedium)
            }

        }
    }
}

@Composable
fun DeliveryOptions(selectedOption: String, onOptionSelected: (String) -> Unit) {
    val options = listOf("Pickup from Store", "Home Delivery")
    options.forEach { option ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOptionSelected(option) }
                .padding(vertical = 4.dp)
        ) {
            RadioButton(
                selected = selectedOption == option,
                onClick = { onOptionSelected(option) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(option)
        }
    }
}

@Composable
fun PaymentOptions(selectedOption: String, onOptionSelected: (String) -> Unit) {
    val methods = listOf("Cash on Delivery", "bKash", "Nagad", "Bank")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        methods.forEach { method ->
            FilterChip(
                selected = selectedOption == method,
                onClick = { onOptionSelected(method) },
                label = {
                    Text(method)
                },
                colors = FilterChipDefaults.filterChipColors()
            )
        }
    }
}
