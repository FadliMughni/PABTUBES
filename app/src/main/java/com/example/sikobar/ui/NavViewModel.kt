package com.example.sikobar.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.sikobar.data.StockType

/** Daftar halaman setelah login. */
sealed interface Route {
    data object Main : Route
    data class ProductDetail(val productId: Int) : Route
    data class ProductForm(val productId: Int?) : Route
    data class StockRecord(val productId: Int?, val type: StockType) : Route
    data object Categories : Route
    data object History : Route
    data object Cashiers : Route
    data object EditProfile : Route
    data object ChangePassword : Route
}

/** Menyimpan halaman yang sedang dibuka. Dibuat baru setiap kali login. */
class NavViewModel : ViewModel() {
    val backStack = mutableStateListOf<Route>(Route.Main)
    var mainTab by mutableIntStateOf(0)

    /** Filter "Perlu Restok" di Daftar Produk, dinyalakan juga dari dashboard. */
    var restockOnly by mutableStateOf(false)

    fun navigate(route: Route) {
        if (backStack.last() != route) backStack.add(route)
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun openRestock() {
        restockOnly = true
        mainTab = 1
    }
}
