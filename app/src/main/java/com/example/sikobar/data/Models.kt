package com.example.sikobar.data

enum class UserRole(val label: String) {
    OWNER("PEMILIK"),
    CASHIER("KASIR")
}

data class User(
    val name: String,
    val email: String,
    val role: UserRole
) {
    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}

data class StoreInfo(
    val name: String,
    val address: String
)

data class Category(
    val id: Int,
    val name: String
)

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val sku: String,
    val buyPrice: Long,
    val sellPrice: Long,
    val stock: Int,
    val minStock: Int,
    val unit: String,
    val supplier: String = "-"
) {
    val status: StockStatus
        get() = when {
            stock <= 0 -> StockStatus.OUT
            stock <= minStock -> StockStatus.LOW
            else -> StockStatus.AVAILABLE
        }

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

enum class LoadState { LOADING, CONTENT, ERROR }
