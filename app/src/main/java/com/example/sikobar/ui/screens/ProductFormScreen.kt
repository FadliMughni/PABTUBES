package com.example.sikobar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.Product
import com.example.sikobar.data.SampleData
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.theme.*

private val Units = listOf("pcs", "botol", "sak", "bungkus", "karton", "kg", "liter")

// ===========================================================================
// 06 · Tambah Produk (juga dipakai untuk Edit Produk)
// ===========================================================================

@Composable
fun ProductFormScreen(
    initial: Product?,
    categories: List<String>,
    onBack: () -> Unit,
    onSave: (Product) -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    val context = LocalContext.current
    val isEdit = initial != null

    var name by rememberSaveable { mutableStateOf(initial?.name ?: "") }
    var category by rememberSaveable { mutableStateOf(initial?.category ?: "") }
    var sku by rememberSaveable { mutableStateOf(initial?.sku ?: "") }
    var buyPrice by rememberSaveable { mutableStateOf(initial?.buyPrice?.toString() ?: "") }
    var sellPrice by rememberSaveable { mutableStateOf(initial?.sellPrice?.toString() ?: "") }
    var stock by rememberSaveable { mutableStateOf(initial?.stock?.toString() ?: "") }
    var unit by rememberSaveable { mutableStateOf(initial?.unit ?: "pcs") }
    var minStock by rememberSaveable { mutableStateOf(initial?.minStock?.toString() ?: "") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var categoryMenu by remember { mutableStateOf(false) }
    var unitMenu by remember { mutableStateOf(false) }

    val buy = buyPrice.toLongOrNull()
    val sell = sellPrice.toLongOrNull()

    val nameError = if (submitted && name.isBlank()) "Wajib diisi" else null
    val categoryError = if (submitted && category.isBlank()) "Pilih kategori" else null
    val buyError = if (submitted && buy == null) "Wajib diisi" else null
    // Validasi harga jual langsung muncul seperti di desain.
    val sellError = when {
        sell != null && buy != null && sell < buy -> "Harus ≥ harga beli"
        submitted && sell == null -> "Wajib diisi"
        else -> null
    }
    val stockError = if (submitted && !isEdit && stock.toIntOrNull() == null) "Wajib diisi" else null
    val minError = if (submitted && minStock.toIntOrNull() == null) "Wajib diisi" else null

    val digitsOnly: (String) -> String = { input -> input.filter(Char::isDigit).take(12) }

    Column(Modifier.fillMaxSize().background(AppBackground).imePadding()) {
        AppTopBar(title = if (isEdit) "Edit Produk" else "Tambah Produk", onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Area unggah foto (garis putus-putus)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MintSoft)
                    .dashedBorder(BrandGreen, 12.dp)
                    .clickable { showComingSoon(context) }
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(40.dp).background(MintContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text("Unggah Foto Produk", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = BrandGreen)
                Text("Kamera atau galeri · JPG/PNG maks. 2 MB", fontSize = 11.sp, color = TextSecondary)
            }

            Spacer(Modifier.height(16.dp))
            AppTextField(name, { name = it }, label = "Nama Produk", placeholder = "Mis. Kecap Bango Manis 520 ml", error = nameError)

            Spacer(Modifier.height(14.dp))
            Box {
                AppTextField(
                    value = category,
                    onValueChange = {},
                    label = "Kategori",
                    placeholder = "Pilih kategori",
                    error = categoryError,
                    onClick = { categoryMenu = true }
                )
                DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                    categories.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = { category = option; categoryMenu = false })
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            AppTextField(sku, { sku = it.uppercase() }, label = "SKU / Barcode", placeholder = "Scan atau ketik kode")

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    buyPrice, { buyPrice = digitsOnly(it) },
                    label = "Harga Beli",
                    placeholder = "0",
                    prefix = "Rp",
                    keyboardType = KeyboardType.Number,
                    visualTransformation = ThousandsVisualTransformation(),
                    error = buyError,
                    modifier = Modifier.weight(1f)
                )
                AppTextField(
                    sellPrice, { sellPrice = digitsOnly(it) },
                    label = "Harga Jual",
                    placeholder = "0",
                    prefix = "Rp",
                    keyboardType = KeyboardType.Number,
                    visualTransformation = ThousandsVisualTransformation(),
                    error = sellError,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    stock, { stock = digitsOnly(it) },
                    label = if (isEdit) "Stok Saat Ini" else "Stok Awal",
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    enabled = !isEdit,
                    error = stockError,
                    modifier = Modifier.weight(1f)
                )
                Box(Modifier.weight(1f)) {
                    AppTextField(
                        value = unit,
                        onValueChange = {},
                        label = "Satuan",
                        onClick = { unitMenu = true }
                    )
                    DropdownMenu(expanded = unitMenu, onDismissRequest = { unitMenu = false }) {
                        Units.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { unit = option; unitMenu = false })
                        }
                    }
                }
            }
            if (isEdit) {
                Text(
                    "Ubah stok lewat menu Stok Masuk / Stok Keluar.",
                    fontSize = 11.sp,
                    color = TextHint,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(14.dp))
            AppTextField(
                minStock, { minStock = digitsOnly(it) },
                label = "Stok Minimum",
                placeholder = "Batas peringatan stok menipis",
                keyboardType = KeyboardType.Number,
                error = minError
            )
            Spacer(Modifier.height(16.dp))
        }

        Box(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            PrimaryButton(
                text = "Simpan Produk",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    submitted = true
                    val stockValue = stock.toIntOrNull()
                    val minValue = minStock.toIntOrNull()
                    if (name.isNotBlank() && category.isNotBlank() && buy != null && sell != null &&
                        sell >= buy && stockValue != null && minValue != null
                    ) {
                        onSave(
                            Product(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                category = category,
                                sku = sku.ifBlank { "-" },
                                buyPrice = buy,
                                sellPrice = sell,
                                stock = stockValue,
                                minStock = minValue,
                                unit = unit,
                                supplier = initial?.supplier ?: "-"
                            )
                        )
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ProductFormPreview() {
    SIKOBARTheme {
        ProductFormScreen(null, SampleData.categories.map { it.name }, onBack = {}, onSave = {})
    }
}
