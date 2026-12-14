package com.example.sikobar.data.repository

import com.example.sikobar.data.remote.ApiResponse
import com.example.sikobar.data.remote.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : ApiResult<T>

    /** [fieldErrors] berisi pesan validasi server per kolom, mis. "sku" -> "SKU sudah dipakai produk lain". */
    data class Failure(val message: String, val fieldErrors: Map<String, String> = emptyMap()) : ApiResult<Nothing>
}

/** Memanggil API dan mengubah semua jenis kegagalan menjadi pesan yang bisa dibaca pengguna. */
suspend fun <D, T> apiCall(call: suspend () -> ApiResponse<D>, map: (D) -> T): ApiResult<T> = try {
    val response = call()
    val data = response.data
    if (data == null) ApiResult.Failure("Respons server tidak lengkap") else ApiResult.Success(map(data), response.message)
} catch (e: HttpException) {
    e.toFailure()
} catch (e: MalformedJsonException) { // turunan IOException, jadi harus diperiksa lebih dulu
    ApiResult.Failure("Respons server tidak dikenali")
} catch (e: IOException) {
    ApiResult.Failure("Tidak dapat terhubung ke server. Periksa koneksi Anda lalu coba lagi.")
} catch (e: JsonParseException) {
    ApiResult.Failure("Respons server tidak dikenali")
}

/** Untuk endpoint yang tidak mengembalikan data, mis. logout dan hapus. */
suspend fun apiAction(call: suspend () -> ApiResponse<*>): ApiResult<Unit> =
    apiCall({ val response = call(); ApiResponse(response.success, response.message, Unit) }) { }

private fun HttpException.toFailure(): ApiResult.Failure {
    val body = runCatching {
        Gson().fromJson(response()?.errorBody()?.string(), ErrorResponse::class.java)
    }.getOrNull()
    val fields = body?.errors.orEmpty().mapValues { it.value.firstOrNull().orEmpty() }
    return ApiResult.Failure(
        message = fields.values.firstOrNull() ?: body?.message ?: "Terjadi kesalahan di server (${code()})",
        fieldErrors = fields
    )
}
