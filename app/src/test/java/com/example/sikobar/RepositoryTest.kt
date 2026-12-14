package com.example.sikobar

import com.example.sikobar.data.Product
import com.example.sikobar.data.StockType
import com.example.sikobar.data.TokenProvider
import com.example.sikobar.data.remote.createApiService
import com.example.sikobar.data.repository.ApiResult
import com.example.sikobar.data.repository.CategoryRepository
import com.example.sikobar.data.repository.StockRepository
import com.example.sikobar.data.repository.productFields
import com.example.sikobar.util.parseServerTime
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Menguji sambungan ke API dengan server tiruan. */
class RepositoryTest {
    private class FakeTokens : TokenProvider {
        override val token = "abc"
        var expired: String? = null
        override fun expire(rejectedToken: String) { expired = rejectedToken }
    }

    private val server = MockWebServer()
    private val tokens = FakeTokens()
    private val api by lazy { createApiService(server.url("/api/").toString(), tokens) }

    @Before fun start() = server.start()
    @After fun stop() = server.shutdown()

    private fun reply(code: Int, body: String) = server.enqueue(MockResponse().setResponseCode(code).setBody(body))

    @Test
    fun permintaan_membawaTokenDanHasilnyaDiubahKeModel() = runBlocking {
        reply(200, """{"success":true,"message":"ok","data":[{"id":4,"nama":"Sembako","jumlah_produk":3}]}""")

        val result = CategoryRepository(api).all() as ApiResult.Success

        assertEquals("Sembako", result.data.single().name)
        assertEquals(3, result.data.single().productCount)
        assertEquals("Bearer abc", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun errorValidasi_menghasilkanPesanPerKolom() = runBlocking {
        reply(422, """{"success":false,"message":"Data tidak valid","errors":{"jumlah":["Stok tidak cukup."]}}""")

        val result = StockRepository(api).record(1, StockType.OUT, 99, "") as ApiResult.Failure

        assertEquals("Stok tidak cukup.", result.message)
        assertEquals("Stok tidak cukup.", result.fieldErrors["jumlah"])
    }

    @Test
    fun hapusYangDitolak_menampilkanPesanServer() = runBlocking {
        reply(409, """{"success":false,"message":"Kategori masih berisi 3 produk."}""")
        assertEquals("Kategori masih berisi 3 produk.", (CategoryRepository(api).delete(4) as ApiResult.Failure).message)
    }

    @Test
    fun tokenDitolak_mengakhiriSesi() = runBlocking {
        reply(401, """{"success":false,"message":"Sesi berakhir, silakan login ulang"}""")
        assertTrue(CategoryRepository(api).all() is ApiResult.Failure)
        assertEquals("abc", tokens.expired)
    }

    @Test
    fun serverMatiAtauBukanJson_tidakMembuatAplikasiBerhenti() = runBlocking {
        reply(200, "<html>bukan json</html>")
        assertEquals("Respons server tidak dikenali", (CategoryRepository(api).all() as ApiResult.Failure).message)
        reply(500, "<html>error</html>")
        assertEquals("Terjadi kesalahan di server (500)", (CategoryRepository(api).all() as ApiResult.Failure).message)
        server.shutdown()
        assertTrue((CategoryRepository(api).all() as ApiResult.Failure).message.startsWith("Tidak dapat terhubung"))
    }

    @Test
    fun produkLama_dikirimSebagaiPutTanpaStok() {
        val product = Product(7, "Teh", 1, "Minuman", "", 1000, 1500, 9, 2, "pcs")
        assertTrue("_method" in productFields(product))
        assertFalse("stok_awal" in productFields(product))
        assertTrue("stok_awal" in productFields(product.copy(id = 0)))
        assertFalse("_method" in productFields(product.copy(id = 0)))
    }

    @Test
    fun waktuTransaksi_memakaiJamHanyaJikaTanggalnyaSama() {
        val created = "2026-12-14T10:30:00+07:00"
        assertEquals(1_797_219_000_000, parseServerTime("2026-12-14", created))
        assertTrue(parseServerTime("2026-12-01", created) < 1_797_219_000_000)
    }
}
