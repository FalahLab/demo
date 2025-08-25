package com.falahlab.fencedroute.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.falahlab.fencedroute.R
import com.falahlab.fencedroute.model.Product
import com.falahlab.fencedroute.model.Shop
import com.falahlab.fencedroute.navigation.Routes
import com.falahlab.fencedroute.viewmodel.CartViewModel
import com.falahlab.fencedroute.viewmodel.MarketViewModel
import kotlin.math.min


@Composable
fun Market(
    viewModel: MarketViewModel = viewModel(),
    navController: NavHostController,
    cartViewModel: CartViewModel
) {
    val shopData by viewModel.shopData.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()


    var expandedCategory by remember { mutableStateOf<String?>(null) }
    val toggleOptions = listOf("Category", "Product", "SHOP")
    var selectedToggle by remember { mutableStateOf("Category") }
    var marketSearch by remember { mutableStateOf("") }


    LaunchedEffect(Unit) {
        viewModel.fetchShops()
    }
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(Routes.Cart.routes)
            }) {
                BadgedBox(badge = {
                    if (cartItems.isNotEmpty()) {
                        Badge { Text("${cartItems.sumOf { it.quantity }}") }
                    }
                }) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                }
            }
        }
    ) { padding ->
        Column {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = marketSearch,
                            onValueChange = { marketSearch = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            textStyle = LocalTextStyle.current.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp
                            ),
                            decorationBox = { innerTextField ->
                                if (marketSearch.isEmpty()) {
                                    Text(
                                        "Search Using Filter",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 16.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                innerTextField()
                            },
                            maxLines = 7,
                            singleLine = false
                        )

                        if (marketSearch.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    val trimmed = marketSearch.trim()
                                    if (trimmed.isNotEmpty()) {
                                        // Send action here
                                        marketSearch = ""
                                    }
                                },
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Market",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(1.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                Text(
                    text = "Sort by",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1085C4),
                    modifier = Modifier.padding(horizontal = 10.dp)
                )


                toggleOptions.forEach { option ->
                    ToggleButton(
                        text = option,
                        selected = selectedToggle == option,
                        onClick = { selectedToggle = option }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip("Discount")
                FilterChip("Price")
                FilterChip("Free Delivery")
                FilterChip("Nearest")
                FilterChip("Items")
                FilterChip("New")
            }

            Spacer(modifier = Modifier.height(1.dp))



            when (selectedToggle) {
                "Category" -> {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        shopData.forEach { (_, shopMap) ->
                            shopMap.forEach { (_, shop) ->
                                shop.categories.forEach { (categoryName, _) ->
                                    CategorySection(
                                        title = categoryName,
                                        isExpanded = expandedCategory == categoryName,
                                        onExpandToggle = { category ->
                                            expandedCategory =
                                                if (expandedCategory == category) null else category
                                        },
                                        shopData = shopData,
                                        navController = navController,
                                        cartViewModel = cartViewModel
                                    )
                                }
                            }
                        }
                    }
                }

                "Product" -> {
                    ProductList(shopData = shopData, navController = navController,
                        cartViewModel = cartViewModel)
                }

                "SHOP" -> {
                    ShopList(shopData = shopData, navController = navController, cartViewModel = cartViewModel)
                }
            }
        }
    }
}
@Composable
fun ToggleButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFF2196F3) else Color.LightGray
        ),
        modifier = Modifier.height(32.dp),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 13.sp)
    }
}


@Composable
fun FilterChip(label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.LightGray,
        modifier = Modifier
            .height(36.dp)
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun CategorySection(
    title: String,
    isExpanded: Boolean,
    onExpandToggle: (String) -> Unit,
    shopData: Map<String, Map<String, Shop>>,
    navController: NavController,
    cartViewModel: CartViewModel

) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Text(
                text = if (isExpanded) "See Less" else "See More",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .clickable { onExpandToggle(title) },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Show horizontal scroll for top products when not expanded
        if (!isExpanded) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                shopData.forEach { (_, shopMap) ->
                    shopMap.forEach { (_, shop) ->
                        val categoryMap = shop.categories[title]
                        categoryMap?.forEach { (_, productMap) ->
                            productMap.values.take(5).forEach { product -> // Show limited products initially
                                item {
                                    ProductCard(product = product, shop = shop, navController = navController,
                                        cartViewModel = cartViewModel)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Show all products in a grid when expanded
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shopData.forEach { (_, shopMap) ->
                    shopMap.forEach { (_, shop) ->
                        val categoryMap = shop.categories[title]
                        categoryMap?.forEach { (_, productMap) ->
                            productMap.values.forEach { product ->
                                item {
                                    ProductCard(product = product, shop = shop, navController = navController,
                                        cartViewModel = cartViewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun ProductList(shopData: Map<String, Map<String, Shop>>,  navController: NavController,
                cartViewModel: CartViewModel) {
    val allProducts = remember {
        shopData.flatMap { (_, shopMap) ->
            shopMap.values.flatMap { shop ->
                shop.categories.flatMap { (_, subCategories) ->
                    subCategories.flatMap { (_, productMap) ->
                        productMap.values
                    }
                }
            }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(allProducts) { product ->
            ProductCard(product,findShopForProduct(shopData, product.productId)!!, navController,
                cartViewModel = cartViewModel)
        }
    }
}


@Composable
fun ShopItem(shop: Shop,
             navController: NavController,
             cartViewModel: CartViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = shop.shopPhoto,
                contentDescription = "Shop Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = shop.shopName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = shop.shopAddress,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.test),
                        contentDescription = "Rating",
                        tint = Color.Yellow,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${shop.rating}", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Top Products",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shop.categories.forEach { (_, subCategories) ->
                subCategories.forEach { (_, productMap) ->
                    productMap.values.take(3).forEach { product ->
                        item {
                            ProductCard(product, shop, navController,
                                cartViewModel = cartViewModel)
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun ShopList(shopData: Map<String, Map<String, Shop>>, navController: NavController,
             cartViewModel: CartViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        shopData.forEach { (_, shopMap) ->
            shopMap.forEach { (_, shop) ->
                item {
                    ShopItem(shop, navController, cartViewModel)
                }
            }
        }
    }
}


@Composable
fun GetMinimalShapePath(rotation: Float = 0f, size: Float = 130f): Path {
    val shapeA = remember {
        RoundedPolygon(
            12,
            rounding = CornerRounding(0.2f)
        )
    }
    val shapeB = remember {
        RoundedPolygon.star(
            12,
            rounding = CornerRounding(0.2f)
        )
    }
    val morph = remember { Morph(shapeA, shapeB) }

    return remember(rotation, size) {
        val matrix = Matrix().apply {
            scale(size / 2f, size / 2f)
            translate(.85f, .7f)
            rotateZ(rotation)
        }
        val path = morph.toPath(progress = 1f).asComposePath()
        path.transform(matrix)
        path
    }
}

fun findShopForProduct(
    shopData: Map<String, Map<String, Shop>>,
    productId: String
): Shop? {
    for (userShops in shopData.values) {
        for (shop in userShops.values) {
            for (category in shop.categories.values) {
                for (subcategory in category.values) {
                    if (subcategory.containsKey(productId)) {
                        return shop
                    }
                }
            }
        }
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCard(
    product: Product,
    shop: Shop,
    navController: NavController,
    cartViewModel: CartViewModel
) {
    val shapePath = GetMinimalShapePath()
    val context = LocalContext.current
    val bottomSheetState = rememberModalBottomSheetState()
    var showSheet by remember { mutableStateOf(false) }

    if (showSheet) {
        ProductDetailsBottomSheet(
            product = product,
            shop = shop,
            cartViewModel = cartViewModel,
            navController = navController,
            onDismissRequest = { showSheet = false }
        )
    }

    Box(
        modifier = Modifier
            .width(160.dp)
            .height(200.dp)
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxSize()
                .clickable {
                showSheet = true
            }
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier
                    .height(100.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                ) {
                    AsyncImage(
                        model = product.productPhoto,
                        contentDescription = "Product",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    // Overlay the RatingBar on bottom right of the image
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(topStart = 6.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        RatingBar(
                            rating = product.rating,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "(${product.reviews.size})",
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                }


                Spacer(modifier = Modifier.height(1.dp))

                Text(
                    text = product.productName,
                    style = TextStyle(
                        fontWeight = FontWeight.W600,
                    fontSize = 12.sp
                ))

                Spacer(modifier = Modifier.height(0.1.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = product.productQuantity,
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                    Text(
                        text = " : ",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )

                    if (product.discount.isNotBlank() && product.discount != "0%") {
                        Text(
                            text = "৳${product.productPrice}",
                            color = Color.Gray.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            style = LocalTextStyle.current.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            modifier = Modifier.padding(end = 4.dp)
                        )

                        val discountValue = product.discount.replace("%", "").toFloatOrNull() ?: 0f
                        val discountedPrice = product.productPrice * (1 - discountValue / 100)
                        Text(
                            text = "৳${"%.2f".format(discountedPrice)}",
                            color = Color.Red,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "৳${product.productPrice}",
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(1.dp))



                // Buttons Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.LightGray, RoundedCornerShape(6.dp))
                            .clickable {
                                cartViewModel.addToCart(product)
                                Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Add To Cart",
                            fontSize = 10.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.LightGray, RoundedCornerShape(6.dp))
                            .clickable {
                                cartViewModel.addToCart(product)
                                navController.navigate(Routes.Cart.routes)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Buy Now",
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(1.dp))


                // ➕ New Row for location and delivery info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_location_pin_24),
                            contentDescription = "Location",
                            tint = Color.Red,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(shop?.shopAddress.toString(), fontSize = 10.sp, color = Color.Gray)
                    }

                    Text(
                        text = "Delivery ${shop?.deliveryFee}৳",
                        fontSize = 10.sp,
                        color = Color.Blue
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))


                // Stock information
                Text(
                    text = "${product.stock} in stock",
                    fontSize = 10.sp,
                    color = if (product.stock > 0) Color.Green else Color.Red
                )
            }
        }

        // Discount Badge Overlay
        if (product.discount.isNotBlank()) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .size(40.dp)
            ) {
                drawPath(path = shapePath, color = Color.Red.copy(alpha = 0.8f))
                drawContext.canvas.nativeCanvas.apply {
                    drawText(
                        "${product.discount}%",
                        size.width / 2,
                        size.height / 2 + 8,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.WHITE
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = 27f
                            isFakeBoldText = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RatingBar(
    rating: Double,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        repeat(5) { index ->
            Icon(
                painter = painterResource(
                    id = if (index < rating) R.drawable.baseline_star_rate_24
                    else R.drawable.baseline_attachment_24
                ),
                contentDescription = null,
                tint = if (index < rating) Color.Yellow else Color.Gray,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsBottomSheet(
    product: Product,
    shop: Shop,
    cartViewModel: CartViewModel,
    navController: NavController,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.fillMaxHeight(0.9f),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Image with animation
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 }
            ) {
                AsyncImage(
                    model = product.productPhoto,
                    contentDescription = "Product Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Product Info
            Text(
                product.productName,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("৳${product.productPrice}", style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.primary))

            Spacer(modifier = Modifier.height(8.dp))

            Text(product.productDescription, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(12.dp))

            // Quantity, Stock & Rating
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Qty: ${product.productQuantity}", fontSize = 13.sp)
                Text("Stock: ${product.stock}", fontSize = 13.sp, color = if (product.stock > 0) Color.Blue else Color.Red)
                Text("Rating: ${product.rating} (${product.reviews.size} reviews)")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        cartViewModel.addToCart(product)
                        Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add to Cart")
                }

                Button(
                    onClick = {
                        cartViewModel.addToCart(product)
                        navController.navigate(Routes.Cart.routes)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1ABC9C)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buy Now")
                }
            }


            Spacer(modifier = Modifier.height(16.dp))

            // Share Button
            OutlinedButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Check out this product!")
                        putExtra(Intent.EXTRA_TEXT, "Buy ${product.productName} for ৳${product.productPrice} from ${shop.shopName}.\n\n${product.productPhoto}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Product")
            }


            Spacer(modifier = Modifier.height(16.dp))

            // Shop Info
            Divider()
            Spacer(modifier = Modifier.height(12.dp))
            Text("Sold by", style = MaterialTheme.typography.labelMedium, color = Color.Gray)

            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = shop.shopPhoto,
                    contentDescription = "Shop Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(shop.shopName, style = MaterialTheme.typography.titleMedium)
                    Text(shop.shopAddress, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text("Delivery Fee: ${shop.deliveryFee}৳", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }


            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}


