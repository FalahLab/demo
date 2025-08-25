package com.falahlab.fencedroute.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.falahlab.fencedroute.viewmodel.SoldProductsViewModel
import com.falahlab.fencedroute.model.SoldOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoldProductsScreen(
    viewModel: SoldProductsViewModel = viewModel(),
    onBack: () -> Unit
) {
    val orders = viewModel.soldOrders.collectAsState().value

    LaunchedEffect(Unit) {
        viewModel.fetchSoldOrders()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sold Products") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                Text("No sold products found.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(orders) { order ->
                    SoldOrderCard(order)
                }
            }
        }
    }
}


@Composable
fun SoldOrderCard(order: SoldOrder) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Order ID: ${order.orderId}", style = MaterialTheme.typography.titleSmall)
            Text("Buyer: ${order.buyerName}", style = MaterialTheme.typography.bodySmall)
            Text("Total: $${"%.2f".format(order.totalPrice)}", fontWeight = FontWeight.Bold)
            Text("Status: ${order.orderStatus}", color = Color.Blue)
            Spacer(Modifier.height(8.dp))

            order.items.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = item.productPhoto,
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(item.productName, fontWeight = FontWeight.SemiBold)
                        Text("Qty: ${item.quantity}  Price: $${item.price}")
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}
