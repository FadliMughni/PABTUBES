package com.example.sikobar.data.remote

import com.example.sikobar.data.Category
import com.example.sikobar.data.Dashboard
import com.example.sikobar.data.Product
import com.example.sikobar.data.StockActivity
import com.example.sikobar.data.StockType
import com.example.sikobar.data.StoreInfo
import com.example.sikobar.data.User
import com.example.sikobar.data.UserRole
import com.example.sikobar.util.parseServerTime
import com.google.gson.annotations.SerializedName

// Bentuk JSON dari API, beserta fungsi untuk mengubahnya menjadi model aplikasi.

data class ApiResponse<T>(val success: Boolean, val message: String, val data: T?)

data class ErrorResponse(val message: String?, val errors: Map<String, List<String>>?)

// ---------- Permintaan ----------

data class LoginBody(val email: String, val password: String)

data class RegisterBody(
    val nama: String,
    @SerializedName("nama_toko") val namaToko: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val konfirmasi: String
)

/** Data toko diisi null untuk kasir, dan Gson tidak mengirim nilai null. */
data class ProfileBody(
    val nama: String,
    val email: String,
    @SerializedName("nama_toko") val namaToko: String?,
    val alamat: String?,
    val telepon: String?
)

data class PasswordBody(
    @SerializedName("password_lama") val passwordLama: String,
    val password: String,
    @SerializedName("password_confirmation") val konfirmasi: String
)

data class CategoryBody(val nama: String)

data class StockBody(
    @SerializedName("produk_id") val produkId: Int,
    val jenis: String,
    val jumlah: Int,
    val keterangan: String,
    /** yyyy-MM-dd. null tidak ikut dikirim, jadi server memakai tanggal hari ini. */
    val tanggal: String? = null
)

data class CashierBody(val nama: String, val email: String, val password: String)

// ---------- Respons ----------

data class SessionDto(val token: String, val user: UserDto)

data class StoreDto(val nama: String, val alamat: String?, val telepon: String?) {
    fun toModel() = StoreInfo(nama, alamat.orEmpty(), telepon.orEmpty())
}

data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val aktif: Boolean,
    val toko: StoreDto?
) {
    fun toModel() = User(id, nama, email, if (role == "pemilik") UserRole.OWNER else UserRole.CASHIER, aktif)
}

data class CategoryDto(val id: Int, val nama: String, @SerializedName("jumlah_produk") val jumlahProduk: Int) {
    fun toModel() = Category(id, nama, jumlahProduk)
}

data class ProductDto(
    val id: Int,
    @SerializedName("kategori_id") val kategoriId: Int?,
    val kategori: String?,
    val nama: String,
    val sku: String?,
    val satuan: String,
    @SerializedName("harga_beli") val hargaBeli: Long,
    @SerializedName("harga_jual") val hargaJual: Long,
    val stok: Int,
    @SerializedName("stok_minimum") val stokMinimum: Int,
    val supplier: String?,
    @SerializedName("foto_url") val fotoUrl: String?
) {
    fun toModel() = Product(
        id = id,
        name = nama,
        categoryId = kategoriId,
        category = kategori ?: "-",
        sku = sku.orEmpty(),
        buyPrice = hargaBeli,
        sellPrice = hargaJual,
        stock = stok,
        minStock = stokMinimum,
        unit = satuan,
        supplier = supplier.orEmpty(),
        photoUrl = fotoUrl
    )
}

data class StockDto(
    val id: Int,
    @SerializedName("produk_id") val produkId: Int,
    val produk: String,
    val jenis: String,
    val jumlah: Int,
    val tanggal: String,
    val keterangan: String?,
    @SerializedName("dicatat_oleh") val dicatatOleh: String,
    @SerializedName("dibuat_pada") val dibuatPada: String
) {
    fun toModel() = StockActivity(
        id = id,
        productId = produkId,
        productName = produk,
        type = if (jenis == "masuk") StockType.IN else StockType.OUT,
        quantity = jumlah,
        timestamp = parseServerTime(tanggal, dibuatPada),
        byUser = dicatatOleh,
        note = keterangan.orEmpty()
    )
}

data class DashboardDto(
    @SerializedName("total_produk") val totalProduk: Int?,
    @SerializedName("stok_menipis") val stokMenipis: Int?,
    @SerializedName("stok_habis") val stokHabis: Int?,
    @SerializedName("nilai_stok") val nilaiStok: Long?,
    @SerializedName("perlu_restok") val perluRestok: List<ProductDto>?,
    @SerializedName("transaksi_hari_ini") val transaksiHariIni: Int?,
    @SerializedName("barang_keluar_hari_ini") val barangKeluarHariIni: Int?,
    @SerializedName("aktivitas_terakhir") val aktivitasTerakhir: List<StockDto>?
) {
    fun toModel() = Dashboard(
        totalProducts = totalProduk ?: 0,
        lowStock = stokMenipis ?: 0,
        outOfStock = stokHabis ?: 0,
        stockValue = nilaiStok ?: 0,
        restock = perluRestok.orEmpty().map { it.toModel() },
        todayTransactions = transaksiHariIni ?: 0,
        todayQuantity = barangKeluarHariIni ?: 0,
        recent = aktivitasTerakhir.orEmpty().map { it.toModel() }
    )
}
