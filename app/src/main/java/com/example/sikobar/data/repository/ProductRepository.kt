package com.example.sikobar.data.repository

import android.net.Uri
import com.example.sikobar.data.Product
import com.example.sikobar.data.ProductDetail
import com.example.sikobar.data.remote.ApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProductRepository(private val api: ApiService, private val photoEncoder: PhotoEncoder) {

    suspend fun all(): ApiResult<List<Product>> =
        apiCall({ api.products() }) { list -> list.map { it.toModel() } }

    /** Detail produk beserta riwayat stoknya. */
    suspend fun detail(id: Int): ApiResult<ProductDetail> {
        val product = apiCall({ api.product(id) }) { it.toModel() }
        if (product !is ApiResult.Success) return product as ApiResult.Failure
        return apiCall({ api.stockHistory(id) }) { list -> ProductDetail(product.data, list.map { it.toModel() }) }
    }

    /** Produk dengan id 0 ditambahkan, selain itu diubah. [photo] null berarti foto tidak diganti. */
    suspend fun save(product: Product, photo: Uri?): ApiResult<Product> {
        val photoPart = photo?.let {
            val bytes = photoEncoder.toJpeg(it) ?: return ApiResult.Failure("Foto tidak bisa dibaca. Pilih foto lain.")
            MultipartBody.Part.createFormData("foto", "foto.jpg", bytes.toRequestBody("image/jpeg".toMediaType()))
        }
        val fields = productFields(product)
        return apiCall({
            if (product.id == 0) api.createProduct(fields, photoPart) else api.updateProduct(product.id, fields, photoPart)
        }) { it.toModel() }
    }

    suspend fun delete(id: Int): ApiResult<Unit> = apiAction { api.deleteProduct(id) }
}

internal fun productFields(product: Product): Map<String, RequestBody> = buildMap {
    put("nama", product.name)
    put("kategori_id", product.categoryId?.toString().orEmpty())
    put("sku", product.sku)
    put("satuan", product.unit)
    put("harga_beli", product.buyPrice.toString())
    put("harga_jual", product.sellPrice.toString())
    put("stok_minimum", product.minStock.toString())
    put("supplier", product.supplier)
    // Stok produk lama hanya berubah lewat Catat Stok.
    if (product.id == 0) put("stok_awal", product.stock.toString()) else put("_method", "PUT")
}.mapValues { it.value.toRequestBody("text/plain".toMediaType()) }
