package com.example.sikobar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.Product
import com.example.sikobar.data.SampleData
import com.example.sikobar.data.StockType
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.theme.*
import com.example.sikobar.util.formatDate
import com.example.sikobar.util.formatPickerDate
import com.example.sikobar.util.toApiDate
import com.example.sikobar.util.todayApiDate
import com.example.sikobar.util.todayPickerMillis
import com.example.sikobar.util.rupiah

// ===========================================================================
// 07 · Catat Stok Masuk/Keluar
// ===========================================================================

/**
 * @param onBack null jika layar ditampilkan sebagai tab (tanpa tombol kembali).
 * @param onHistory null jika tombol riwayat tidak ditampilkan.
 * @param onSave memanggil fungsi terakhir untuk mengosongkan formulir setelah berhasil disimpan.
 *   Tanggal berformat yyyy-MM-dd, atau null untuk hari ini.
 * @param allowStockIn false untuk Kasir (hanya boleh mencatat barang keluar).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockRecordScreen(
    products: List<Product>,
    initialProductId: Int?,
    initialType: StockType,
    onBack: (() -> Unit)?,
    onSave: (productId: Int, type: StockType, quantity: Int, note: String, date: String?, clear: () -> Unit) -> Unit,
    allowStockIn: Boolean = true,
    saving: Boolean = false,
    onHistory: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(darkIcons = true)
    var type by rememberSaveable { mutableStateOf(if (allowStockIn) initialType else StockType.OUT) }
    var productId by rememberSaveable { mutableStateOf(initialProductId ?: products.firstOrNull()?.id) }
    var quantityText by rememberSaveable { mutableStateOf("1") }
    var note by rememberSaveable { mutableStateOf("") }
    // Tanggal dari DatePicker (milidetik UTC). null berarti hari ini.
    var dateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var datePickerOpen by remember { mutableStateOf(false) }
    var pickerOpen by remember { mutableStateOf(false) }

    val product = products.firstOrNull { it.id == productId }
    val quantity = quantityText.toIntOrNull() ?: 0
    val after = product?.let { if (type == StockType.IN) it.stock + quantity else it.stock - quantity }
    val notEnough = after != null && after < 0
    val canSave = product != null && quantity > 0 && !notEnough

    Column(modifier.fillMaxSize().background(AppBackground).imePadding()) {
        AppTopBar(title = "Catat Stok", onBack = onBack) {
            if (onHistory != null) {
                IconButton(onClick = onHistory) {
                    Icon(Icons.Outlined.History, contentDescription = "Riwayat stok", tint = TextPrimary)
                }
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Segmented: Stok Masuk / Stok Keluar
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEDEFEE), RoundedCornerShape(10.dp))
                    .padding(4.dp)
            ) {
                if (allowStockIn) {
                    SegmentButton("Stok Masuk", Icons.Outlined.ArrowDownward, type == StockType.IN, Modifier.weight(1f)) {
                        type = StockType.IN
                    }
                }
                SegmentButton("Stok Keluar", Icons.Outlined.ArrowUpward, type == StockType.OUT, Modifier.weight(1f)) {
                    type = StockType.OUT
                }
            }

            Spacer(Modifier.height(16.dp))
            FieldLabel("Produk")
            if (product != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(Color.White)
                        .clickable { pickerOpen = true }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductThumb(product.photoUrl, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(product.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(product.caption, fontSize = 11.sp, color = TextSecondary)
                        Text(rupiah(product.sellPrice), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Stok", fontSize = 11.sp, color = TextHint)
                        Spacer(Modifier.height(4.dp))
                        StockBadge(product)
                    }
                }
            } else {
                OutlineButton("Pilih produk", onClick = { pickerOpen = true }, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(16.dp))
            FieldLabel("Jumlah")
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .border(1.dp, if (notEnough) DangerRed else BorderGray, RoundedCornerShape(10.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepperButton(Icons.Outlined.Remove, filled = false) {
                    quantityText = (quantity - 1).coerceAtLeast(1).toString()
                }
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                    BasicTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it.filter(Char::isDigit).take(5) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.End),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        cursorBrush = SolidColor(BrandGreen),
                        modifier = Modifier.width(72.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(product?.unitShort ?: "pcs", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 3.dp))
                }
                StepperButton(Icons.Outlined.Add, filled = true) {
                    quantityText = (quantity + 1).toString()
                }
            }
            if (notEnough) {
                Text("Jumlah melebihi stok tersedia", fontSize = 12.sp, color = DangerRed, modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(Modifier.height(16.dp))
            AppTextField(
                value = dateMillis?.let(::formatPickerDate) ?: "Hari ini, ${formatDate(System.currentTimeMillis())}",
                onValueChange = {},
                label = "Tanggal",
                onClick = { datePickerOpen = true }
            )

            Spacer(Modifier.height(14.dp))
            AppTextField(
                value = note,
                onValueChange = { note = it },
                label = "Keterangan (opsional)",
                placeholder = if (type == StockType.IN) "Contoh: kiriman dari agen" else "Contoh: penjualan eceran"
            )

            if (product != null) {
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (notEnough) DangerSoft else MintSoft, RoundedCornerShape(10.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Stok sekarang", fontSize = 11.sp, color = BrandGreenDark)
                        Text("${product.stock} ${product.unitShort}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BrandGreenDark)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = BrandGreenDark, modifier = Modifier.size(18.dp))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("Setelah disimpan", fontSize = 11.sp, color = BrandGreenDark)
                        Text(
                            "${after ?: 0} ${product.unitShort}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (notEnough) DangerRed else BrandGreenDark
                        )
                    }
                }
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .then(if (onBack != null) Modifier.navigationBarsPadding() else Modifier)
                .padding(16.dp)
        ) {
            PrimaryButton(
                text = if (saving) "Menyimpan..." else "Simpan Transaksi",
                enabled = canSave && !saving,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (product != null && canSave) {
                        onSave(product.id, type, quantity, note, dateMillis?.let(::toApiDate)) {
                            quantityText = "1"
                            note = ""
                            dateMillis = null
                        }
                    }
                }
            )
        }
    }

    if (datePickerOpen) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateMillis ?: todayPickerMillis(),
            // Transaksi tidak boleh dicatat untuk tanggal yang belum terjadi.
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = toApiDate(utcTimeMillis) <= todayApiDate()
                override fun isSelectableYear(year: Int) = year <= todayApiDate().take(4).toInt()
            }
        )
        DatePickerDialog(
            onDismissRequest = { datePickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    val picked = pickerState.selectedDateMillis
                    // Memilih hari ini sama dengan tanggal bawaan.
                    dateMillis = picked?.takeIf { toApiDate(it) != todayApiDate() }
                    datePickerOpen = false
                }) { Text("Pilih", color = BrandGreen, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { datePickerOpen = false }) { Text("Batal", color = TextSecondary) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (pickerOpen) {
        var query by remember { mutableStateOf("") }
        val matches = products.filter { it.name.contains(query, ignoreCase = true) || it.sku.contains(query, ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { pickerOpen = false },
            title = { Text("Pilih Produk") },
            text = {
                Column {
                    SearchField(query, { query = it }, placeholder = "Cari nama atau SKU...")
                    Spacer(Modifier.height(8.dp))
                    if (matches.isEmpty()) Text("Produk tidak ditemukan.", color = TextSecondary)
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(matches, key = { it.id }) { item ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { productId = item.id; pickerOpen = false }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.name, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                StockBadge(item)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerOpen = false }) { Text("Tutup", color = BrandGreen) }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun SegmentButton(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val color = if (selected) BrandGreen else TextSecondary
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = color)
    }
}

@Composable
private fun StepperButton(icon: ImageVector, filled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier
            .size(40.dp)
            .clip(shape)
            .background(if (filled) BrandGreen else Color(0xFFF3F4F6))
            .then(if (filled) Modifier else Modifier.border(BorderStroke(1.dp, BorderGray), shape))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (filled) Color.White else TextPrimary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun StockRecordPreview() {
    SIKOBARTheme {
        StockRecordScreen(SampleData.products, 3, StockType.IN, onBack = {}, onSave = { _, _, _, _, _, _ -> })
    }
}
