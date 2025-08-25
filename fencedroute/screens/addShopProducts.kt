package com.falahlab.fencedroute.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.falahlab.fencedroute.viewmodel.MarketViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import coil3.compose.rememberAsyncImagePainter
import kotlin.math.min


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun addShopProducts(
    viewModel: MarketViewModel = viewModel(),
    onShopCreated: () -> Unit,
    onProductAdded: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val isLoading by viewModel.isLoading.observeAsState(false)
    val error by viewModel.error.observeAsState()
    val shopCreated by viewModel.shopCreated.observeAsState(false)
    val productAdded by viewModel.productAdded.observeAsState(false)
    val lastCreatedShopId by viewModel.lastCreatedShopId.collectAsState()

    // Shop form state
    val shopName by viewModel.shopName.observeAsState("")
    val shopDescription by viewModel.shopDescription.observeAsState("")
    val shopAddress by viewModel.shopAddress.observeAsState("")
    val shopPhotoUri by viewModel.shopPhotoUri.observeAsState(null)
    val deliveryFee by viewModel.deliveryFee.observeAsState("")

    // Product form state
    val productCategory by viewModel.productCategory.observeAsState("")
    val productSubCategory by viewModel.productSubCategory.observeAsState("")
    val productName by viewModel.productName.observeAsState("")
    val productDescription by viewModel.productDescription.observeAsState("")
    val productPrice by viewModel.productPrice.observeAsState("")
    val productQuantity by viewModel.productQuantity.observeAsState("")
    val productStock by viewModel.productStock.observeAsState("")
    val productPhotoUri by viewModel.productPhotoUri.observeAsState(null)
    val productDiscount by viewModel.productDiscount.observeAsState("")

    val shopImagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            viewModel.shopPhotoUri.value = uri
        }

    val productImagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            viewModel.productPhotoUri.value = uri
        }




    LaunchedEffect(shopCreated) {
        if (shopCreated) {
            onShopCreated()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.checkIfShopExists()
    }


    LaunchedEffect(productAdded) {
        if (productAdded) {
            onProductAdded()
        }
    }
    LaunchedEffect(productAdded) {
        if (productAdded) {
            // Show toast
            Toast.makeText(context, "Product added successfully", Toast.LENGTH_SHORT).show()

            // Clear all product fields
            viewModel.productCategory.value = ""
            viewModel.productSubCategory.value = ""
            viewModel.productName.value = ""
            viewModel.productDescription.value = ""
            viewModel.productPrice.value = ""
            viewModel.productQuantity.value = ""
            viewModel.productStock.value = ""
            viewModel.productPhotoUri.value = null
            viewModel.productDiscount.value = ""

            // Call the original callback
            onProductAdded()
        }
    }

    error?.let { err ->
        LaunchedEffect(err) {
            scope.launch {
                snackbarHostState.showSnackbar(err)
                viewModel.clearErrors()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Shop Creation Section
            val hasShop by viewModel.hasExistingShop.observeAsState(false)
            if (!hasShop) {
                Text("Create Shop", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = shopName,
                    onValueChange = { viewModel.shopName.value = it },
                    label = { Text("Shop Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = shopDescription,
                    onValueChange = { viewModel.shopDescription.value = it },
                    label = { Text("Shop Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = shopAddress,
                    onValueChange = { viewModel.shopAddress.value = it },
                    label = { Text("Shop Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = deliveryFee,
                    onValueChange = { viewModel.deliveryFee.value = it },
                    label = { Text("Delivery Fee") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Shop photo picker
                Button(onClick = {
                    shopImagePickerLauncher.launch("image/*")
                }) {
                    Text(if (shopPhotoUri == null) "Select Shop Photo" else "Change Shop Photo")
                }

                shopPhotoUri?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = "Selected Shop Photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.createShop(context) },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    else Text("Create Shop")
                }

                Divider(modifier = Modifier.padding(vertical = 24.dp))

            } else {
                // Product Addition Section
                Text(
                    text = "Add Products to Your Shop",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = productCategory,
                    onValueChange = { viewModel.productCategory.value = it },
                    label = { Text("Product Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = productSubCategory,
                    onValueChange = { viewModel.productSubCategory.value = it },
                    label = { Text("Product Subcategory") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = productName,
                    onValueChange = { viewModel.productName.value = it },
                    label = { Text("Product Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = productDescription,
                    onValueChange = { viewModel.productDescription.value = it },
                    label = { Text("Product Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = productPrice,
                    onValueChange = { viewModel.productPrice.value = it },
                    label = { Text("Product Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = productQuantity,
                    onValueChange = { viewModel.productQuantity.value = it },
                    label = { Text("Product Quantity (e.g. 1 pair)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = productStock,
                    onValueChange = { viewModel.productStock.value = it },
                    label = { Text("Stock Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = productDiscount,
                    onValueChange = { newValue ->
                        val clean = newValue.filter { it.isDigit() }.take(3)
                        viewModel.productDiscount.value = clean
                    },
                    visualTransformation = PercentageTransformation(),
                    label = { Text("Discount (e.g. 10%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Product photo picker
                Button(onClick = {
                    productImagePickerLauncher.launch("image/*")
                }) {
                    Text(if (productPhotoUri == null) "Select Product Photo" else "Change Product Photo")
                }

                productPhotoUri?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = "Selected Product Photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }


                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        lastCreatedShopId?.let { shopId ->
                            viewModel.addProduct(context, shopId)
                        } ?: run {
                            scope.launch {
                                snackbarHostState.showSnackbar("Please create a shop first")
                            }
                        }
                    },
                    enabled = !isLoading && lastCreatedShopId != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    else Text("Add Product")
                }
            }
        }
    }
}



class PercentageTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = AnnotatedString(if (text.text.isEmpty()) "" else "${text.text}%"),
            offsetMapping = PercentageOffsetMapping
        )
    }
}

object PercentageOffsetMapping : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int = offset
    override fun transformedToOriginal(offset: Int): Int =
        if (offset == 0) 0 else min(offset, offset - 1)
}