package com.falahlab.fencedroute.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue // ✅ Needed for 'by'
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.falahlab.fencedroute.model.Order
import com.falahlab.fencedroute.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderedProductsScreen(
    orderViewModel: OrderViewModel = viewModel(),
    onBack: () -> Unit
) {
    val orders by orderViewModel.orders.collectAsState()

    LaunchedEffect(Unit) {
        orderViewModel.fetchOrders()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No orders found.")
            }
        } else {
            LazyColumn(
                contentPadding = padding,
                modifier = Modifier.fillMaxSize()
            ) {
                items(orders) { order ->
                    OrderCard(order)
                }
            }
        }
    }
}


@Composable
fun OrderCard(order: Order) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Order #${order.orderId.takeLast(6)}", style = MaterialTheme.typography.titleMedium)
                OrderStatusChip(order.orderStatus)
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = formatTimestamp(order.timestamp),
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            Spacer(Modifier.height(8.dp))

            order.items.take(1).forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = item.productPhoto,
                        contentDescription = item.productName,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(item.productName, style = MaterialTheme.typography.bodyMedium)
                        Text("Qty: ${item.quantity}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (order.items.size > 1) {
                Text("+ ${order.items.size - 1} more item(s)", fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("৳${"%.2f".format(order.totalPrice)}", style = MaterialTheme.typography.titleSmall)
                Text(order.paymentMethod, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
@Composable
fun OrderStatusChip(status: String) {
    val backgroundColor = when (status.lowercase()) {
        "delivered" -> Color(0xFF4CAF50)
        "shipped" -> Color(0xFF2196F3)
        "cancelled" -> Color(0xFFF44336)
        else -> Color(0xFFFFC107) // Pending or default
    }

    Box(
        modifier = Modifier
            .background(color = backgroundColor.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            color = backgroundColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy - h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
