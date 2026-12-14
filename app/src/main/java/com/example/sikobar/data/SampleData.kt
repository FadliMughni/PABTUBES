package com.example.sikobar.data

/** Data contoh untuk @Preview di Android Studio. Aplikasi yang berjalan memakai data dari API. */
object SampleData {

    val owner = User(1, "Sari Wulandari", "sari@tokobusari.id", UserRole.OWNER)
    val cashier = User(2, "Rina Anggraini", "rina.kasir@tokobusari.id", UserRole.CASHIER)

    val store = StoreInfo("Toko Kelontong Bu Sari", "Jl. Melati No. 12, Bandung", "081234567890")

    val categories = listOf(
        Category(1, "Sembako", 3),
        Category(2, "Minuman", 1),
        Category(3, "Makanan Instan", 1),
    )

    val products = listOf(
        Product(1, "Beras Ramos Setra 5 kg", 1, "Sembako", "BR-001", 63000, 68000, 24, 5, "sak", "UD Padi Makmur"),
        Product(2, "Minyak Goreng Bimoli 2 L", 1, "Sembako", "MG-002", 34000, 38500, 4, 10, "botol", "CV Sumber Rejeki"),
        Product(3, "Indomie Goreng 85 g", 3, "Makanan Instan", "IM-010", 2800, 3500, 120, 40, "pcs", "PT Indomarco"),
        Product(4, "Gula Pasir Gulaku 1 kg", 1, "Sembako", "GL-004", 15000, 17000, 0, 10, "pcs", "CV Sumber Rejeki"),
        Product(5, "Aqua Botol 600 ml", 2, "Minuman", "AQ-021", 3000, 4000, 48, 24, "botol", "PT Tirta Investama"),
    )

    fun activities(now: Long = System.currentTimeMillis()): List<StockActivity> {
        val minute = 60_000L
        return listOf(
            StockActivity(3, 3, "Indomie Goreng 85 g", StockType.OUT, 5, now - 20 * minute, "Rina Anggraini"),
            StockActivity(2, 5, "Aqua Botol 600 ml", StockType.OUT, 12, now - 42 * minute, "Rina Anggraini"),
            StockActivity(1, 2, "Minyak Goreng Bimoli 2 L", StockType.IN, 24, now - 9 * 24 * 60 * minute, "Sari Wulandari", "Kiriman dari agen"),
        )
    }

    val dashboard = Dashboard(
        totalProducts = 5, lowStock = 1, outOfStock = 1, stockValue = 2_128_000,
        restock = products.filter { it.status != StockStatus.AVAILABLE },
        todayTransactions = 2, todayQuantity = 17, recent = activities()
    )
}
