package com.example.sikobar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.LoadState
import com.example.sikobar.data.Product
import com.example.sikobar.data.SampleData
import com.example.sikobar.data.StockStatus
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.components.SearchField
import com.example.sikobar.ui.theme.*

private enum class ProductSort(val label: String) {
    CATALOG("Urutan katalog"),
    LOWEST_STOCK("Stok terendah"),
    NAME("Nama A–Z"),
    HIGHEST_PRICE("Harga tertinggi")
}

// ===========================================================================
// 04 · Daftar Produk  (+ 11 · State Loading, 12 · State Error)
// ===========================================================================

@Composable
fun ProductListScreen(
    products: List<Product>,
    categories: List<String>,
    loadState: LoadState,
    canEdit: Boolean,
    onProductClick: (Int) -> Unit,
    onAddProduct: () -> Unit,
    onRetry: () -> Unit,
    restockOnly: Boolean = false,
    onRestockOnlyChange: (Boolean) -> Unit = {},
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(darkIcons = true)
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var sort by rememberSaveable { mutableStateOf(ProductSort.CATALOG) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    // Daftar menahan posisi gulirnya, jadi produk baru (paling atas) perlu digulirkan ke layar.
    val listState = rememberLazyListState()
    var newestId by rememberSaveable { mutableStateOf(products.firstOrNull()?.id) }
    LaunchedEffect(products) {
        val id = products.firstOrNull()?.id
        if (id != newestId) {
            newestId = id
            listState.scrollToItem(0)
        }
    }

    val filtered = products
        .filter { !restockOnly || it.status != StockStatus.AVAILABLE }
        .filter { selectedCategory == null || it.category == selectedCategory }
        .filter {
            query.isBlank() ||
                it.name.contains(query, ignoreCase = true) ||
                it.sku.contains(query, ignoreCase = true)
        }
        .let { list ->
            when (sort) {
                ProductSort.CATALOG -> list
                ProductSort.LOWEST_STOCK -> list.sortedBy { it.stock }
                ProductSort.NAME -> list.sortedBy { it.name.lowercase() }
                ProductSort.HIGHEST_PRICE -> list.sortedByDescending { it.sellPrice }
            }
        }

    Box(modifier.fillMaxSize().background(AppBackground)) {
        Column(Modifier.fillMaxSize()) {
            AppTopBar(title = "Produk") {
                Box {
                    IconButton(onClick = { sortMenuOpen = true }) {
                        Icon(Icons.Outlined.Tune, contentDescription = "Urutkan", tint = TextPrimary)
                    }
                    DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                        ProductSort.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label, color = if (option == sort) BrandGreen else TextPrimary) },
                                onClick = { sort = option; sortMenuOpen = false }
                            )
                        }
                    }
                }
            }

            when (loadState) {
                LoadState.LOADING -> ProductListSkeleton()
                LoadState.ERROR -> ErrorState(onRetry = onRetry, message = errorMessage)
                LoadState.CONTENT -> {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Spacer(Modifier.height(12.dp))
                        SearchField(query, { query = it }, placeholder = "Cari nama produk atau SKU...")
                        Spacer(Modifier.height(12.dp))
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            CategoryChip("Semua", selectedCategory == null && !restockOnly) {
                                selectedCategory = null
                                onRestockOnlyChange(false)
                            }
                        }
                        item { CategoryChip("Perlu Restok", restockOnly) { onRestockOnlyChange(!restockOnly) } }
                        items(categories) { name ->
                            CategoryChip(name, selectedCategory == name) { selectedCategory = name }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${filtered.size} produk", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.weight(1f))
                        // Pintasan urut "Stok terendah" (ketuk lagi untuk kembali ke urutan katalog).
                        val lowestActive = sort == ProductSort.LOWEST_STOCK
                        Text(
                            if (lowestActive) "Stok terendah ✓" else "Stok terendah",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandGreen,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (lowestActive) MintContainer else Color.Transparent)
                                .clickable {
                                    sort = if (lowestActive) ProductSort.CATALOG else ProductSort.LOWEST_STOCK
                                }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (filtered.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Produk tidak ditemukan.", color = TextSecondary)
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { product ->
                                ProductRow(product, onClick = { onProductClick(product.id) })
                            }
                        }
                    }
                }
            }
        }

        if (canEdit && loadState == LoadState.CONTENT) {
            FloatingActionButton(
                onClick = onAddProduct,
                containerColor = BrandGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Tambah produk")
            }
        }

        if (loadState == LoadState.LOADING) {
            LoadingPill("Memuat data produk...", Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp))
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        label,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = if (selected) Color.White else TextPrimary,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) BrandGreen else Color.White)
            .border(BorderStroke(1.dp, if (selected) BrandGreen else BorderGray), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

// ---------------------------------------------------------------------------
// 11 · State Loading
// ---------------------------------------------------------------------------

@Composable
fun ProductListSkeleton() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SkeletonBox(Modifier.fillMaxWidth().height(44.dp), radius = 10.dp)
        Spacer(Modifier.height(4.dp))
        repeat(6) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White, CardShape)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonBox(Modifier.size(44.dp), radius = 10.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SkeletonBox(Modifier.fillMaxWidth(0.85f).height(10.dp))
                    SkeletonBox(Modifier.fillMaxWidth(0.55f).height(8.dp))
                    SkeletonBox(Modifier.fillMaxWidth(0.35f).height(8.dp))
                }
                Spacer(Modifier.width(12.dp))
                SkeletonBox(Modifier.size(width = 36.dp, height = 18.dp), radius = 9.dp)
            }
        }
    }
}

@Composable
fun LoadingPill(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .background(DarkSurface, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
        Spacer(Modifier.width(10.dp))
        Text(text, color = Color.White, fontSize = 12.sp)
    }
}

// ---------------------------------------------------------------------------
// 12 · State Error
// ---------------------------------------------------------------------------

@Composable
fun ErrorState(onRetry: () -> Unit, message: String?, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(72.dp).background(DangerSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.WifiOff, contentDescription = null, tint = DangerRed, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Gagal memuat data", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
            message ?: "Terjadi kesalahan. Silakan coba lagi.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        OutlineButton("Coba Lagi", onClick = onRetry, modifier = Modifier.width(140.dp))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ProductListPreview() {
    SIKOBARTheme {
        ProductListScreen(SampleData.products, SampleData.categories.map { it.name }, LoadState.CONTENT, true, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "11 · State Loading")
@Composable
private fun ProductListLoadingPreview() {
    SIKOBARTheme {
        ProductListScreen(emptyList(), emptyList(), LoadState.LOADING, true, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "12 · State Error")
@Composable
private fun ProductListErrorPreview() {
    SIKOBARTheme {
        ProductListScreen(
            emptyList(), emptyList(), LoadState.ERROR, true, {}, {}, {},
            errorMessage = "Tidak dapat terhubung ke server. Periksa koneksi Anda lalu coba lagi."
        )
    }
}
