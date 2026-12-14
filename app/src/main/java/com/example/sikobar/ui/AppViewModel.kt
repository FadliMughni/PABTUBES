package com.example.sikobar.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sikobar.data.Category
import com.example.sikobar.data.LoadState
import com.example.sikobar.data.Product
import com.example.sikobar.data.SampleData
import com.example.sikobar.data.StockActivity
import com.example.sikobar.data.StockType
import com.example.sikobar.data.StoreInfo
import com.example.sikobar.data.User
import com.example.sikobar.data.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Daftar halaman aplikasi. */
sealed interface Route {
    data object Login : Route
    data object Register : Route
    data object Main : Route
    data class ProductDetail(val productId: Int) : Route
    data class ProductForm(val productId: Int?) : Route
    data class StockRecord(val productId: Int?, val type: StockType) : Route
    data object Categories : Route
}

/**
 * State aplikasi yang disimpan di memori (belum ada database/API).
 * Ganti isi fungsi-fungsi di sini dengan repository sungguhan saat backend siap.
 */
class AppViewModel : ViewModel() {

    val backStack = mutableStateListOf<Route>(Route.Login)

    var currentUser by mutableStateOf<User?>(null)
        private set
    var store by mutableStateOf(SampleData.store)
        private set
    var mainTab by mutableIntStateOf(0)
    var productLoadState by mutableStateOf(LoadState.LOADING)
        private set

    val products = mutableStateListOf<Product>().apply { addAll(SampleData.products) }
    val categories = mutableStateListOf<Category>().apply { addAll(SampleData.categories) }
    val activities = mutableStateListOf<StockActivity>().apply { addAll(SampleData.activities()) }

    // ---------- Navigasi ----------
    fun navigate(route: Route) {
        backStack.add(route)
    }

    fun back(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    private fun resetTo(route: Route) {
        backStack.clear()
        backStack.add(route)
    }

    // ---------- Autentikasi ----------
    /** Email yang mengandung "kasir" masuk sebagai Kasir, selain itu sebagai Pemilik. */
    fun login(email: String) {
        currentUser = if (email.contains("kasir", ignoreCase = true)) {
            SampleData.cashier.copy(email = email.trim())
        } else {
            SampleData.owner.copy(email = email.trim())
        }
        enterApp()
    }

    fun register(name: String, storeName: String, email: String) {
        currentUser = User(name.trim(), email.trim(), UserRole.OWNER)
        store = store.copy(name = storeName.trim())
        enterApp()
    }

    fun logout() {
        currentUser = null
        resetTo(Route.Login)
    }

    private fun enterApp() {
        mainTab = 0
        resetTo(Route.Main)
        loadProducts()
    }

    /** Simulasi memuat data dari server (menampilkan state loading). */
    fun loadProducts() {
        productLoadState = LoadState.LOADING
        viewModelScope.launch {
            delay(900)
            productLoadState = LoadState.CONTENT
        }
    }

    // ---------- Produk ----------
    fun product(id: Int): Product? = products.firstOrNull { it.id == id }

    fun saveProduct(product: Product) {
        val index = products.indexOfFirst { it.id == product.id }
        if (index >= 0) {
            products[index] = product
        } else {
            val newId = (products.maxOfOrNull { it.id } ?: 0) + 1
            products.add(0, product.copy(id = newId))
        }
    }

    fun deleteProduct(id: Int) {
        val product = product(id) ?: return
        products.remove(product)
    }

    /** Mengembalikan false jika stok tidak mencukupi untuk stok keluar. */
    fun recordStock(productId: Int, type: StockType, quantity: Int, note: String): Boolean {
        val index = products.indexOfFirst { it.id == productId }
        if (index < 0 || quantity <= 0) return false
        val product = products[index]
        val newStock = if (type == StockType.IN) product.stock + quantity else product.stock - quantity
        if (newStock < 0) return false
        products[index] = product.copy(stock = newStock)
        activities.add(
            0,
            StockActivity(
                id = (activities.maxOfOrNull { it.id } ?: 0) + 1,
                productId = product.id,
                productName = product.name,
                type = type,
                quantity = quantity,
                timestamp = System.currentTimeMillis(),
                byUser = currentUser?.name?.substringBefore(" ") ?: "-",
                note = note
            )
        )
        return true
    }

    // ---------- Kategori ----------
    fun saveCategory(id: Int?, name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        if (id == null) {
            val newId = (categories.maxOfOrNull { it.id } ?: 0) + 1
            categories.add(Category(newId, clean))
        } else {
            val index = categories.indexOfFirst { it.id == id }
            if (index >= 0) {
                val oldName = categories[index].name
                categories[index] = categories[index].copy(name = clean)
                for (i in products.indices) {
                    if (products[i].category == oldName) products[i] = products[i].copy(category = clean)
                }
            }
        }
    }

    fun deleteCategory(id: Int) {
        categories.removeAll { it.id == id }
    }

    /** Jumlah produk per kategori, dihitung langsung dari daftar produk. */
    fun productCountByCategory(): Map<String, Int> = products.groupingBy { it.category }.eachCount()
}
