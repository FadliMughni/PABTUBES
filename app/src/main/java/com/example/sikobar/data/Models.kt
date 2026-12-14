package com.example.sikobar.data

enum class UserRole(val label: String) {
    OWNER("PEMILIK"),
    CASHIER("KASIR")
}

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: UserRole,
    val active: Boolean = true
) {
    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}

data class StoreInfo(
    val name: String,
    val address: String = "",
    val phone: String = ""
)

data class Category(
    val id: Int,
    val name: String,
    val productCount: Int = 0
)

data class Product(
    val id: Int,
    val name: String,
    val categoryId: Int?,
    val category: String,
    val sku: String,
    val buyPrice: Long,
    val sellPrice: Long,
    val stock: Int,
    val minStock: Int,
    val unit: String,
    val supplier: String = "",
    val photoUrl: String? = null
) {
    val status: StockStatus
        get() = when {
            stock <= 0 -> StockStatus.OUT
            stock <= minStock -> StockStatus.LOW
            else -> StockStatus.AVAILABLE
        }

    /** "Sembako · BR-001", tanpa titik jika SKU kosong. */
    val caption: String
        get() = if (sku.isBlank()) category else "$category · $sku"

    /** Satuan singkat untuk badge, mis. "botol" -> "btl". */
    val unitShort: String
        get() = when (unit.lowercase()) {
            "botol" -> "btl"
            "bungkus" -> "bks"
            "karton" -> "ktn"
            else -> unit
        }
}

enum class StockStatus { AVAILABLE, LOW, OUT }

enum class StockType { IN, OUT }

data class StockActivity(
    val id: Int,
    val productId: Int,
    val productName: String,
    val type: StockType,
    val quantity: Int,
    val timestamp: Long,
    val byUser: String,
    val note: String = ""
)

data class ProductDetail(val product: Product, val history: List<StockActivity>)

/** Ringkasan dashboard. Bagian kasir kosong untuk Pemilik, dan sebaliknya. */
data class Dashboard(
    val totalProducts: Int = 0,
    val lowStock: Int = 0,
    val outOfStock: Int = 0,
    val stockValue: Long = 0,
    val restock: List<Product> = emptyList(),
    val todayTransactions: Int = 0,
    val todayQuantity: Int = 0,
    val recent: List<StockActivity> = emptyList()
)

enum class LoadState { LOADING, CONTENT, ERROR }
