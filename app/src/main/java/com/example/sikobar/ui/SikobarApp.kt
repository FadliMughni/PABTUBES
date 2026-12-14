package com.example.sikobar.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.sikobar.data.StockType
import com.example.sikobar.data.UserRole
import com.example.sikobar.ui.components.AppBottomBar
import com.example.sikobar.ui.components.AppIcons
import com.example.sikobar.ui.components.NavItem
import com.example.sikobar.ui.screens.*

private val OwnerTabs = listOf(
    NavItem("Beranda", Icons.Outlined.Home),
    NavItem("Produk", AppIcons.Box),
    NavItem("Stok", Icons.Outlined.SwapVert),
    NavItem("Profil", Icons.Outlined.Person),
)

private val CashierTabs = listOf(
    NavItem("Beranda", Icons.Outlined.Home),
    NavItem("Produk", AppIcons.Box),
    NavItem("Riwayat", Icons.Outlined.History),
    NavItem("Profil", Icons.Outlined.Person),
)

/** Titik masuk UI: memilih layar berdasarkan rute teratas di back stack. */
@Composable
fun SikobarApp(vm: AppViewModel) {
    val context = LocalContext.current
    val isOwner = vm.currentUser?.role == UserRole.OWNER

    BackHandler(enabled = vm.backStack.size > 1) { vm.back() }

    when (val route = vm.backStack.last()) {
        Route.Login -> LoginScreen(
            onLogin = vm::login,
            onRegister = { vm.navigate(Route.Register) }
        )

        Route.Register -> RegisterScreen(
            onBack = { vm.back() },
            onRegister = vm::register
        )

        Route.Main -> MainShell(vm)

        is Route.ProductDetail -> {
            val product = vm.product(route.productId)
            if (product == null) {
                LaunchedEffect(route) { vm.back() }
            } else {
                ProductDetailScreen(
                    product = product,
                    history = vm.activities.filter { it.productId == product.id },
                    canEdit = isOwner,
                    onBack = { vm.back() },
                    onEdit = { vm.navigate(Route.ProductForm(product.id)) },
                    onDelete = {
                        vm.deleteProduct(product.id)
                        vm.back()
                        showToast(context, "Produk dihapus")
                    },
                    onStockIn = { vm.navigate(Route.StockRecord(product.id, StockType.IN)) },
                    onStockOut = { vm.navigate(Route.StockRecord(product.id, StockType.OUT)) }
                )
            }
        }

        is Route.ProductForm -> ProductFormScreen(
            initial = route.productId?.let(vm::product),
            categories = vm.categories.map { it.name },
            onBack = { vm.back() },
            onSave = { product ->
                vm.saveProduct(product)
                vm.back()
                showToast(context, "Produk disimpan")
            }
        )

        is Route.StockRecord -> StockRecordScreen(
            products = vm.products,
            initialProductId = route.productId,
            initialType = route.type,
            allowStockIn = isOwner,
            onBack = { vm.back() },
            onSave = { id, type, qty, note ->
                if (vm.recordStock(id, type, qty, note)) {
                    vm.back()
                    showToast(context, "Transaksi stok disimpan")
                }
            }
        )

        Route.Categories -> CategoryScreen(
            categories = vm.categories,
            productCounts = vm.productCountByCategory(),
            onBack = { vm.back() },
            onSave = vm::saveCategory,
            onDelete = vm::deleteCategory
        )
    }
}

/** Layar utama dengan navigasi bawah (berbeda untuk Pemilik dan Kasir). */
@Composable
private fun MainShell(vm: AppViewModel) {
    val context = LocalContext.current
    val user = vm.currentUser ?: return
    val isOwner = user.role == UserRole.OWNER
    val tabs = if (isOwner) OwnerTabs else CashierTabs

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            AppBottomBar(items = tabs, selectedIndex = vm.mainTab, onSelect = { vm.mainTab = it })
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (vm.mainTab) {
                0 -> if (isOwner) {
                    OwnerDashboardScreen(
                        storeName = vm.store.name,
                        products = vm.products,
                        onAddProduct = { vm.navigate(Route.ProductForm(null)) },
                        onStockIn = { vm.navigate(Route.StockRecord(null, StockType.IN)) },
                        onStockOut = { vm.navigate(Route.StockRecord(null, StockType.OUT)) },
                        onCategories = { vm.navigate(Route.Categories) },
                        onSeeAllRestock = { vm.mainTab = 1 },
                        onProductClick = { vm.navigate(Route.ProductDetail(it)) }
                    )
                } else {
                    CashierDashboardScreen(
                        user = user,
                        activities = vm.activities,
                        onRecordOut = { vm.navigate(Route.StockRecord(null, StockType.OUT)) },
                        onSeeHistory = { vm.mainTab = 2 }
                    )
                }

                1 -> ProductListScreen(
                    products = vm.products,
                    categories = vm.categories.map { it.name },
                    loadState = vm.productLoadState,
                    canEdit = isOwner,
                    onProductClick = { vm.navigate(Route.ProductDetail(it)) },
                    onAddProduct = { vm.navigate(Route.ProductForm(null)) },
                    onRetry = vm::loadProducts
                )

                2 -> if (isOwner) {
                    StockRecordScreen(
                        products = vm.products,
                        initialProductId = null,
                        initialType = StockType.IN,
                        onBack = null,
                        onSave = { id, type, qty, note ->
                            if (vm.recordStock(id, type, qty, note)) showToast(context, "Transaksi stok disimpan")
                        }
                    )
                } else {
                    HistoryScreen(activities = vm.activities)
                }

                else -> ProfileScreen(
                    user = user,
                    store = vm.store,
                    onEditProfile = { showComingSoon(context) },
                    onManageCashier = { showComingSoon(context) },
                    onCategories = { vm.navigate(Route.Categories) },
                    onChangePassword = { showComingSoon(context) },
                    onLogout = vm::logout
                )
            }
        }
    }
}
