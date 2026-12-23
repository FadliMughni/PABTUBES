package com.example.sikobar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.sikobar.data.Product
import com.example.sikobar.data.SampleData
import com.example.sikobar.data.StockActivity
import com.example.sikobar.data.StockStatus
import com.example.sikobar.data.StockType
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.theme.*
import com.example.sikobar.util.formatDate
import com.example.sikobar.util.rupiah

// ===========================================================================
// 05 · Detail Produk
// ===========================================================================

@Composable
fun ProductDetailScreen(
    product: Product,
    history: List<StockActivity>,
    canEdit: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStockIn: () -> Unit,
    onStockOut: () -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    var confirmDelete by remember { mutableStateOf(false) }
    var showAllHistory by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(AppBackground)) {
        AppTopBar(title = "Detail Produk", onBack = onBack) {
            if (canEdit) {
                IconButton(onClick = onEdit) {
                    Icon(AppIcons.Pencil, contentDescription = "Ubah", tint = TextPrimary)
                }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(AppIcons.Trash, contentDescription = "Hapus", tint = DangerRed)
                }
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (product.photoUrl != null) {
                AsyncImage(
                    model = product.photoUrl,
                    contentDescription = "Foto ${product.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MintContainer)
                )
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MintContainer, RoundedCornerShape(12.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(AppIcons.Box, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Belum ada foto", fontSize = 12.sp, color = BrandGreenDark)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(product.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoleChip(product.category, background = InfoSoft, content = InfoBlue)
                Spacer(Modifier.width(8.dp))
                Text("SKU: ${product.sku.ifBlank { "-" }}", fontSize = 12.sp, color = TextSecondary)
            }

            when (product.status) {
                StockStatus.LOW -> {
                    Spacer(Modifier.height(12.dp))
                    InfoBanner(
                        "Stok menipis — sisa ${product.stock} ${product.unit}, batas minimum ${product.minStock}.",
                        background = WarnSoft,
                        content = WarnAmber,
                        icon = Icons.Outlined.WarningAmber
                    )
                }
                StockStatus.OUT -> {
                    Spacer(Modifier.height(12.dp))
                    InfoBanner(
                        "Stok habis — segera lakukan restok.",
                        background = DangerSoft,
                        content = DangerRed,
                        icon = Icons.Outlined.WarningAmber
                    )
                }
                StockStatus.AVAILABLE -> Unit
            }

            Spacer(Modifier.height(16.dp))
            WhiteCard(Modifier.fillMaxWidth()) {
                Text("Informasi Produk", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                InfoRow("Harga beli", rupiah(product.buyPrice))
                InfoRow("Harga jual", rupiah(product.sellPrice), valueColor = BrandGreen)
                InfoRow(
                    "Stok saat ini", "${product.stock} ${product.unit}",
                    valueColor = when (product.status) {
                        StockStatus.AVAILABLE -> TextPrimary
                        StockStatus.LOW -> WarnAmber
                        StockStatus.OUT -> DangerRed
                    }
                )
                InfoRow("Stok minimum", "${product.minStock} ${product.unit}")
                InfoRow("Supplier", product.supplier.ifBlank { "-" })
            }

            Spacer(Modifier.height(12.dp))
            WhiteCard(Modifier.fillMaxWidth()) {
                SectionHeader(
                    "Riwayat Stok",
                    actionText = if (history.size > 3) (if (showAllHistory) "Ringkas" else "Semua") else null,
                    onAction = { showAllHistory = !showAllHistory }
                )
                if (history.isEmpty()) {
                    Text("Belum ada riwayat stok.", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))
                }
                val shown = if (showAllHistory) history else history.take(3)
                shown.forEachIndexed { index, activity ->
                    if (index > 0) HorizontalDivider(color = BorderGray)
                    ActivityRow(
                        activity,
                        title = if (activity.type == StockType.IN) "Stok masuk" else "Stok keluar",
                        subtitle = "${formatDate(activity.timestamp)} · oleh ${activity.byUser}"
                    )
                }
            }
        }

        // Tombol bawah
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlineButton("Stok Keluar", onClick = onStockOut, modifier = Modifier.weight(1f), enabled = product.stock > 0)
            if (canEdit) PrimaryButton("Stok Masuk", onClick = onStockIn, modifier = Modifier.weight(1f))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Hapus produk?") },
            text = { Text("\"${product.name}\" akan dihapus dari daftar produk. Riwayat stoknya tetap tersimpan.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("Hapus", color = DangerRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Batal", color = TextSecondary) }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, fontSize = 13.sp, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ProductDetailPreview() {
    SIKOBARTheme {
        val product = SampleData.products[1]
        ProductDetailScreen(
            product = product,
            history = SampleData.activities().filter { it.productId == product.id },
            canEdit = true,
            onBack = {}, onEdit = {}, onDelete = {}, onStockIn = {}, onStockOut = {}
        )
    }
}
