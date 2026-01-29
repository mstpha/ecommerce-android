package com.example.ecommerce.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ecommerce.api.model.Product
import com.example.ecommerce.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    modifier: Modifier = Modifier,
    onProductClick: (Product) -> Unit = {},
    viewModel: ProductViewModel = viewModel()
) {
    val products by viewModel.products.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedGender by remember { mutableStateOf("All") }

    val categories = listOf("All", "bracelet", "necklace", "ring", "earring")
    val genders = listOf("All", "men", "women")

    val filteredProducts = products.filter { product ->
        (searchQuery.isEmpty() || product.name.contains(searchQuery, ignoreCase = true) ||
                product.description.contains(searchQuery, ignoreCase = true)) &&
                (selectedCategory == "All" || product.category.equals(selectedCategory, ignoreCase = true)) &&
                (selectedGender == "All" || product.gender.equals(selectedGender, ignoreCase = true))
    }

    val paginatedProducts = viewModel.getPaginatedProducts(filteredProducts, currentPage, 8)
    val totalPages = viewModel.getTotalPages(filteredProducts, 8)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(4.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it; viewModel.setPage(0) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search products...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = Color.Gray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = ""; viewModel.setPage(0) }) {
                        Icon(Icons.Default.Close, "Clear search", tint = Color.Gray)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.LightGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            var categoryExpanded by remember { mutableStateOf(false) }
            var genderExpanded by remember { mutableStateOf(false) }

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category", fontSize = 12.sp, color = Color.Black) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Black,
                        unfocusedBorderColor = Color.LightGray
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = Color.Black),
                    shape = RoundedCornerShape(8.dp)
                )
                ExposedDropdownMenu(categoryExpanded, { categoryExpanded = false }) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.replaceFirstChar { it.uppercase() }, fontSize = 14.sp) },
                            onClick = {
                                selectedCategory = category
                                categoryExpanded = false
                                viewModel.setPage(0)
                            }
                        )
                    }
                }
            }

            // Gender Dropdown
            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = { genderExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedGender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gender", fontSize = 12.sp, color = Color.Black) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(genderExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Black,
                        unfocusedBorderColor = Color.LightGray
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                    shape = RoundedCornerShape(8.dp)
                )
                ExposedDropdownMenu(genderExpanded, { genderExpanded = false }) {
                    genders.forEach { gender ->
                        DropdownMenuItem(
                            text = { Text(gender.replaceFirstChar { it.uppercase() }, fontSize = 14.sp) },
                            onClick = {
                                selectedGender = gender
                                genderExpanded = false
                                viewModel.setPage(0)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Error message
        errorMessage?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Text(error, color = Color(0xFFD32F2F), modifier = Modifier.padding(12.dp), fontSize = 14.sp)
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.Black)
            }
        } else {
            if (filteredProducts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when {
                                searchQuery.isNotEmpty() -> "No products match your search."
                                selectedCategory != "All" || selectedGender != "All" -> "No products found with selected filters."
                                else -> "No products available"
                            },
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.fetchProducts() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                        ) {
                            Text("Retry", color = Color.White)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(2f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(paginatedProducts) { product ->
                        ProductCard(product) { onProductClick(product) }
                    }
                }

                if (totalPages > 1) {
                    PaginationControls(currentPage, totalPages) { viewModel.setPage(it) }
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (product.imageCount > 0) {
                AsyncImage(
                    model = "https://ecommerce-bracelet-tunisie-backend.onrender.com/api/images/${product.folder}/1.webp",
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, "Rating", tint = Color(0xFFFFB800), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(product.rating, fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                    Text("${product.price} TND", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        product.category.replaceFirstChar { it.uppercase() } to Color.Black,
                        product.gender.replaceFirstChar { it.uppercase() } to Color(0xFF757575),
                        (if (product.availability == "in_stock") "In Stock" else "Out of Stock") to
                                (if (product.availability == "in_stock") Color(0xFF4CAF50) else Color(0xFFE57373))
                    ).forEach { (text, color) ->
                        Surface(shape = RoundedCornerShape(8.dp), color = color) {
                            Text(text, fontSize = 12.sp, color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Details", color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun PaginationControls(currentPage: Int, totalPages: Int, onPageChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = { onPageChange(currentPage - 1) },
            enabled = currentPage > 0,
            modifier = Modifier.heightIn(min = 32.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                disabledContainerColor = Color.LightGray
            )
        ) {
            Text("Previous", fontSize = 12.sp, color = Color.White)
        }

        Text("Page ${currentPage + 1} of $totalPages", fontSize = 12.sp, color = Color.Black)

        Button(
            onClick = { onPageChange(currentPage + 1) },
            enabled = currentPage < totalPages - 1,
            modifier = Modifier.heightIn(min = 32.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                disabledContainerColor = Color.LightGray
            )
        ) {
            Text("Next", fontSize = 12.sp, color = Color.White)
        }
    }
}