package com.example.sikobar.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Mengecilkan foto menjadi JPEG maksimal 1280 px. Foto kamera biasanya lebih dari 2 MB,
 * sedangkan server menolak berkas di atas 2 MB.
 */
class PhotoEncoder(private val context: Context) {

    suspend fun toJpeg(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        val request = ImageRequest.Builder(context).data(uri).size(MAX_SIZE).allowHardware(false).build()
        val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult ?: return@withContext null
        val source = result.image.toBitmap()
        // JPEG tidak punya transparansi, jadi bagian transparan PNG diberi latar putih.
        val opaque = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        Canvas(opaque).apply {
            drawColor(Color.WHITE)
            drawBitmap(source, 0f, 0f, null)
        }
        ByteArrayOutputStream().also { opaque.compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray()
    }

    private companion object {
        const val MAX_SIZE = 1280
    }
}
