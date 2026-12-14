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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.Dashboard
import com.example.sikobar.data.SampleData
import com.example.sikobar.data.StockActivity
import com.example.sikobar.data.User
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.theme.*
import com.example.sikobar.util.compactRupiah
import com.example.sikobar.util.formatDayTime
import com.example.sikobar.util.greeting

// ===========================================================================
// 03 · Dashboard Pemilik
// ===========================================================================

@Composable
fun OwnerDashboardScreen(
    storeName: String,
    summary: Dashboard,
    onAddProduct: () -> Unit,
    onStockIn: () -> Unit,
    onStockOut: () -> Unit,
    onCategories: () -> Unit,
    onSeeAllRestock: () -> Unit,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(darkIcons = false)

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
            onNotification = onSeeAllRestock
        )
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(AppIcons.Box, InfoSoft, InfoBlue, summary.totalProducts.toString(), "Total Produk", Modifier.weight(1f))
                StatCard(Icons.Outlined.WarningAmber, WarnSoft, WarnAmber, summary.lowStock.toString(), "Stok Menipis", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Outlined.Close, DangerSoft, DangerRed, summary.outOfStock.toString(), "Stok Habis", Modifier.weight(1f))
                StatCard(Icons.Outlined.PointOfSale, MintContainer, BrandGreen, compactRupiah(summary.stockValue), "Nilai Stok", Modifier.weight(1f))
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
            if (summary.restock.isEmpty()) {
                Text("Semua stok masih aman.", fontSize = 13.sp, color = TextSecondary)
            } else {
                summary.restock.forEach { product ->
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
    summary: Dashboard,
    onRecordOut: () -> Unit,
    onSeeRestock: () -> Unit,
    onSeeHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(darkIcons = false)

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
            onNotification = onSeeRestock
        )
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    Icons.AutoMirrored.Outlined.ReceiptLong, InfoSoft, InfoBlue,
                    summary.todayTransactions.toString(), "Transaksi hari ini", Modifier.weight(1f)
                )
                StatCard(
                    Icons.Outlined.ArrowUpward, DangerSoft, DangerRed,
                    summary.todayQuantity.toString(), "Barang keluar", Modifier.weight(1f)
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
                if (summary.recent.isEmpty()) {
                    Text("Belum ada aktivitas.", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(vertical = 12.dp))
                }
                summary.recent.forEach { activity ->
                    ActivityRow(activity, title = activity.productName, subtitle = formatDayTime(activity.timestamp))
                }
            }
        }
    }
}

// ===========================================================================
// Riwayat Stok (tab "Riwayat" pada Kasir, tombol riwayat di Catat Stok pada Pemilik)
// ===========================================================================

@Composable
fun HistoryList(activities: List<StockActivity>) {
    StatusBarIcons(darkIcons = true)
    if (activities.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Belum ada riwayat.", color = TextSecondary)
        }
        return
    }
    LazyColumn(
        Modifier.navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun OwnerDashboardPreview() {
    SIKOBARTheme {
        OwnerDashboardScreen(SampleData.store.name, SampleData.dashboard, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CashierDashboardPreview() {
    SIKOBARTheme {
        CashierDashboardScreen(SampleData.cashier, SampleData.dashboard, {}, {}, {})
    }
}
