package com.example.sikobar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.Product
import com.example.sikobar.data.SampleData
import com.example.sikobar.data.StockActivity
import com.example.sikobar.data.StockStatus
import com.example.sikobar.data.StockType
import com.example.sikobar.data.User
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.theme.*
import com.example.sikobar.util.compactRupiah
import com.example.sikobar.util.formatDayTime
import com.example.sikobar.util.greeting
import com.example.sikobar.util.isSameDay

// ===========================================================================
// 03 · Dashboard Pemilik
// ===========================================================================

@Composable
fun OwnerDashboardScreen(
    storeName: String,
    products: List<Product>,
    onAddProduct: () -> Unit,
    onStockIn: () -> Unit,
    onStockOut: () -> Unit,
    onCategories: () -> Unit,
    onSeeAllRestock: () -> Unit,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(darkIcons = false)
    val context = LocalContext.current
    val lowCount = products.count { it.status == StockStatus.LOW }
    val outCount = products.count { it.status == StockStatus.OUT }
    val stockValue = products.sumOf { it.buyPrice * it.stock }
    val restock = products.filter { it.status != StockStatus.AVAILABLE }.take(5)

    Column(
        modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
    ) {
        DashboardHeader(
            greeting = greeting(),
            title = storeName,
            roleLabel = "PEMILIK",
            onNotification = { showComingSoon(context) }
        )
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(AppIcons.Box, InfoSoft, InfoBlue, products.size.toString(), "Total Produk", Modifier.weight(1f))
                StatCard(Icons.Outlined.WarningAmber, WarnSoft, WarnAmber, lowCount.toString(), "Stok Menipis", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Outlined.Close, DangerSoft, DangerRed, outCount.toString(), "Stok Habis", Modifier.weight(1f))
                StatCard(Icons.Outlined.PointOfSale, MintContainer, BrandGreen, compactRupiah(stockValue), "Nilai Stok", Modifier.weight(1f))
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Aksi Cepat")
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                QuickAction(Icons.Outlined.Add, "Tambah\nProduk", onAddProduct)
                QuickAction(Icons.Outlined.ArrowDownward, "Stok\nMasuk", onStockIn)
                QuickAction(Icons.Outlined.ArrowUpward, "Stok\nKeluar", onStockOut)
                QuickAction(Icons.Outlined.LocalOffer, "Kategori", onCategories)
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Perlu Restok", "Lihat semua", onSeeAllRestock)
            Spacer(Modifier.height(8.dp))
            if (restock.isEmpty()) {
                Text("Semua stok masih aman.", fontSize = 13.sp, color = TextSecondary)
            } else {
                restock.forEach { product ->
                    ProductRow(product, onClick = { onProductClick(product.id) })
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

// ===========================================================================
// 09 · Dashboard Kasir
// ===========================================================================

@Composable
fun CashierDashboardScreen(
    user: User,
    activities: List<StockActivity>,
    onRecordOut: () -> Unit,
    onSeeHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(darkIcons = false)
    val context = LocalContext.current
    val now = System.currentTimeMillis()
    val todayOut = activities.filter { it.type == StockType.OUT && isSameDay(it.timestamp, now) }

    Column(
        modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
    ) {
        DashboardHeader(
            greeting = "Halo, selamat bertugas",
            title = user.name,
            roleLabel = "KASIR",
            onNotification = { showComingSoon(context) }
        )
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    Icons.AutoMirrored.Outlined.ReceiptLong, InfoSoft, InfoBlue,
                    todayOut.size.toString(), "Transaksi hari ini", Modifier.weight(1f)
                )
                StatCard(
                    Icons.Outlined.ArrowUpward, DangerSoft, DangerRed,
                    "${todayOut.sumOf { it.quantity }} pcs", "Barang keluar", Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))

            // Kartu aksi utama kasir
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandGreenDark, RoundedCornerShape(12.dp))
                    .clickable(onClick = onRecordOut)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(Icons.Outlined.ArrowUpward, Color.White.copy(alpha = 0.18f), Color.White, size = 36.dp, iconSize = 20.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Catat Barang Keluar", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Kurangi stok saat ada penjualan", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            InfoBanner("Anda masuk sebagai Kasir. Tambah, ubah, dan hapus produk hanya bisa dilakukan Pemilik.")

            Spacer(Modifier.height(20.dp))
            SectionHeader("Aktivitas Terakhir", "Riwayat", onSeeHistory)
            Spacer(Modifier.height(8.dp))
            WhiteCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.fillMaxWidth()) {
                val recent = activities.take(3)
                if (recent.isEmpty()) {
                    Text("Belum ada aktivitas.", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(vertical = 12.dp))
                }
                recent.forEach { activity ->
                    ActivityRow(activity, title = activity.productName, subtitle = formatDayTime(activity.timestamp))
                }
            }
        }
    }
}

// ===========================================================================
// Riwayat (tab "Riwayat" pada Kasir)
// ===========================================================================

@Composable
fun HistoryScreen(activities: List<StockActivity>, modifier: Modifier = Modifier) {
    StatusBarIcons(darkIcons = true)
    Column(modifier.fillMaxSize().background(AppBackground)) {
        AppTopBar(title = "Riwayat Stok")
        if (activities.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada riwayat.", color = TextSecondary)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activities, key = { it.id }) { activity ->
                    WhiteCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp), modifier = Modifier.fillMaxWidth()) {
                        ActivityRow(
                            activity,
                            title = activity.productName,
                            subtitle = formatDayTime(activity.timestamp) + " · oleh " + activity.byUser
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun OwnerDashboardPreview() {
    SIKOBARTheme {
        OwnerDashboardScreen(SampleData.store.name, SampleData.products, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CashierDashboardPreview() {
    SIKOBARTheme {
        CashierDashboardScreen(SampleData.cashier, SampleData.activities(), {}, {})
    }
}
