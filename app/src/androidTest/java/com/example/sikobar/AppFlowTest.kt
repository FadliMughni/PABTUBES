package com.example.sikobar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.sikobar.data.Product
import com.example.sikobar.data.SessionState
import com.example.sikobar.data.repository.ApiResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.net.URL

/**
 * Menguji alur utama terhadap StokWarung API yang sungguhan.
 * Sebelum menjalankan: `php artisan migrate:fresh --seed`, lalu `php artisan serve --host=0.0.0.0`.
 */
class AppFlowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val container get() = (rule.activity.application as StokWarungApplication).container
    private val unique = System.currentTimeMillis().toString().takeLast(8)

    @Before
    fun mulaiDariHalamanLogin() {
        runBlocking {
            container.session.state.first { it != SessionState.Loading }
            container.session.clear()
        }
        waitFor("Masuk untuk mengelola stok barang toko kelontong Anda.")
    }

    /** Menunggu tulisan muncul di layar. Isian formulir tidak dihitung. */
    private fun waitFor(text: String) = rule.waitUntil(15_000) {
        rule.onAllNodes(hasText(text) and !hasAnyAncestor(hasSetTextAction()) and !hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
    }

    private fun scrollTo(text: String) = rule.waitUntil(15_000) {
        runCatching { rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text)) }.isSuccess
    }

    private fun field(index: Int) = rule.onAllNodes(hasSetTextAction())[index]

    private fun login(email: String, password: String = "password123") {
        field(0).performTextInput(email)
        field(1).performTextInput(password)
        rule.onNodeWithText("Masuk").performScrollTo().performClick()
    }

    private fun loginOwner() { login("sari@tokobusari.id"); waitFor("Toko Kelontong Bu Sari") }
    private fun loginCashier() { login("rina.kasir@tokobusari.id"); waitFor("Aktivitas Terakhir") }

    private fun logout() {
        rule.onAllNodesWithText("Profil").onLast().performClick()
        rule.onNodeWithText("Keluar").performScrollTo().performClick()
        rule.onAllNodesWithText("Keluar")[1].performClick()
        waitFor("Daftar sekarang")
    }

    private fun openProducts() {
        rule.onNodeWithText("Produk").performClick()
        rule.waitUntil(15_000) { rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun save(button: String) = rule.onNodeWithText(button).performClick()

    @Test
    fun passwordSalah_ditolak() {
        login("sari@tokobusari.id", "salah123")
        waitFor("Email atau password salah")
    }

    @Test
    fun registrasi_lalu_tambahKasir_yangBisaLogin() {
        rule.onNodeWithText("Daftar sekarang").performScrollTo().performClick()
        listOf("Budi Santoso", "Toko Budi", "budi$unique@toko.id", "rahasia1", "rahasia1").forEachIndexed { i, text ->
            field(i).performScrollTo().performTextInput(text)
        }
        rule.onNodeWithText("Daftar").performScrollTo().performClick()
        waitFor("Toko Budi")

        rule.onNodeWithText("Profil").performClick()
        rule.onNodeWithText("Kelola Akun Kasir").performScrollTo().performClick()
        waitFor("Belum ada akun kasir. Ketuk tombol tambah untuk membuatnya.")
        rule.onNodeWithContentDescription("Tambah kasir").performClick()
        listOf("Kasir Budi", "kasir$unique@toko.id", "rahasia1").forEachIndexed { i, text -> field(i).performTextInput(text) }
        rule.onNodeWithText("Simpan").performScrollTo().performClick()
        waitFor("kasir$unique@toko.id")
        rule.onNodeWithContentDescription("Kembali").performClick()
        logout()

        login("kasir$unique@toko.id", "rahasia1")
        waitFor("Kasir Budi")
        rule.onNodeWithText("Profil").performClick()
        rule.onNodeWithText("KASIR").assertExists()
        rule.onNodeWithText("Kelola Akun Kasir").assertDoesNotExist()
    }

    @Test
    fun produk_tambah_stokMasuk_ubah_hapus() {
        val name = "Teh Uji $unique"
        loginOwner()
        openProducts()
        rule.onNodeWithContentDescription("Tambah produk").performClick()
        waitFor("Unggah Foto Produk")
        field(0).performScrollTo().performTextInput(name)
        rule.onNodeWithText("Pilih kategori", useUnmergedTree = true).performScrollTo().onAncestors()[0].performClick()
        rule.onNode(hasText("Minuman") and hasClickAction()).performClick()
        rule.onNode(hasSetTextAction() and hasText("Opsional, mis. BR-001")).performScrollTo().performTextInput("br-001")
        val numbers = rule.onAllNodes(hasSetTextAction() and hasText("0"))
        numbers[0].performScrollTo().performTextInput("3000")
        rule.onAllNodes(hasSetTextAction() and hasText("0"))[0].performScrollTo().performTextInput("4000")
        rule.onAllNodes(hasSetTextAction() and hasText("0"))[0].performScrollTo().performTextInput("8")
        rule.onNode(hasSetTextAction() and hasText("Batas peringatan stok menipis")).performScrollTo().performTextInput("2")
        save("Simpan Produk")

        // SKU kembar ditolak server dan pesannya muncul di kolomnya.
        waitFor("SKU sudah dipakai produk lain")
        rule.onNode(hasSetTextAction() and hasText("BR-001")).performScrollTo().performTextReplacement("UJI-$unique")
        save("Simpan Produk")

        waitFor(name)
        rule.onNodeWithText(name).performClick()
        waitFor("Stok awal")
        rule.onNodeWithText("Stok Masuk").performClick()
        waitFor("Simpan Transaksi")
        field(0).performTextReplacement("5")
        save("Simpan Transaksi")
        waitFor("Informasi Produk")
        waitFor("13 pcs")

        rule.onNodeWithContentDescription("Ubah").performClick()
        waitFor("Edit Produk")
        field(0).performScrollTo().performTextReplacement("$name B")
        save("Simpan Produk")
        waitFor("$name B")
        rule.onNodeWithText("13 pcs").assertExists()

        rule.onNodeWithContentDescription("Hapus").performClick()
        rule.onNodeWithText("Hapus").performClick()
        waitFor("Perlu Restok")
        rule.waitUntil(15_000) { rule.onAllNodesWithText("$name B").fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun fotoBesar_dikecilkanLaluTampilDiDetail() {
        loginOwner()
        val file = File(rule.activity.cacheDir, "besar.png")
        val bitmap = Bitmap.createBitmap(4000, 3000, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.rgb(200, 90, 40)) }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val product = Product(0, "Foto Uji $unique", 1, "", "FOTO-$unique", 1000, 1500, 1, 0, "pcs")

        val saved = runBlocking { container.products.save(product, Uri.fromFile(file)) } as ApiResult.Success
        val bytes = URL(saved.data.photoUrl).readBytes()
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, size)
        assertEquals("image/jpeg", size.outMimeType)
        assertEquals(1280 to 960, size.outWidth to size.outHeight)

        openProducts()
        waitFor("Foto Uji $unique")
        rule.onNodeWithText("Foto Uji $unique").performClick()
        waitFor("Informasi Produk")
        rule.onNodeWithContentDescription("Foto Foto Uji $unique").assertIsDisplayed()
    }

    @Test
    fun pencarian_tetapAdaSetelahMembukaDetail() {
        loginOwner()
        openProducts()
        field(0).performTextInput("ramos")
        rule.onNodeWithText("Beras Ramos Setra 5 kg").performClick()
        waitFor("Informasi Produk")
        rule.onNodeWithContentDescription("Kembali").performClick()
        field(0).assertTextContains("ramos")
        rule.onNodeWithText("1 produk").assertExists()
    }

    @Test
    fun kasir_hanyaMelihatCatatannyaDanTidakBisaStokMasuk() {
        loginCashier()
        rule.onNodeWithText("Catat Barang Keluar").performClick()
        waitFor("Simpan Transaksi")
        rule.onNodeWithText("Stok Masuk").assertDoesNotExist()
        save("Simpan Transaksi")
        waitFor("Aktivitas Terakhir")

        rule.onAllNodesWithText("Riwayat").onLast().performClick()
        waitFor("Riwayat Stok")
        rule.waitUntil(15_000) {
            rule.onAllNodesWithText("oleh Rina", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithText("oleh Sari", substring = true).assertCountEquals(0)

        openProducts()
        rule.onNodeWithContentDescription("Tambah produk").assertDoesNotExist()
        field(0).performTextInput("ramos")
        rule.onNodeWithText("Beras Ramos Setra 5 kg").performClick()
        waitFor("Stok Keluar")
        rule.onNodeWithText("Stok Masuk").assertDoesNotExist()
    }

    @Test
    fun kategori_tambah_ubah_hapus_danYangBerisiProdukTidakTerhapus() {
        loginOwner()
        rule.onNodeWithText("Kategori").performScrollTo().performClick()
        waitFor("Kategori Produk")
        waitFor("Sembako")
        rule.onAllNodesWithContentDescription("Hapus")[0].performClick()
        rule.onNodeWithText("Kategori masih dipakai").assertExists()
        rule.onNodeWithText("Tutup").performClick()

        rule.onNodeWithContentDescription("Tambah kategori").performClick()
        field(0).performTextInput("sembako")
        rule.onNodeWithText("Kategori ini sudah ada").assertExists()
        field(0).performTextReplacement("Uji $unique")
        rule.onNodeWithText("Simpan").performClick()
        rule.waitUntil(15_000) { rule.onAllNodesWithText("Tambah Kategori").fetchSemanticsNodes().isEmpty() }

        scrollTo("Uji $unique")
        rule.onAllNodesWithContentDescription("Ubah").onLast().performClick()
        field(0).performTextReplacement("Ubah $unique")
        rule.onNodeWithText("Simpan").performClick()
        rule.waitUntil(15_000) { rule.onAllNodesWithText("Edit Kategori").fetchSemanticsNodes().isEmpty() }
        scrollTo("Ubah $unique")
        rule.onAllNodesWithContentDescription("Hapus").onLast().performClick()
        rule.onNodeWithText("Hapus").performClick()
        rule.waitUntil(15_000) { rule.onAllNodesWithText("Ubah $unique").fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun profil_diubah_danPasswordLamaDiperiksa() {
        loginCashier()
        rule.onNodeWithText("Profil").performClick()
        rule.onNodeWithText("Edit Profil").performScrollTo().performClick()
        rule.onNodeWithText("Nama Toko").assertDoesNotExist()
        field(0).performTextReplacement("Rina A $unique")
        save("Simpan")
        waitFor("Rina A $unique")

        rule.onNodeWithText("Ubah Password").performScrollTo().performClick()
        listOf("bukanini", "password123", "password123").forEachIndexed { i, text -> field(i).performTextInput(text) }
        save("Simpan")
        waitFor("Password lama salah")
    }

    @Test
    fun sesiBerakhir_kembaliKeLoginDenganPemberitahuan() {
        loginOwner()
        // Token dirusak, sehingga permintaan berikutnya dibalas 401.
        runBlocking {
            val session = (container.session.state.value as SessionState.LoggedIn).session
            container.session.save(session.copy(token = "999|rusak"))
        }
        waitFor("Sesi berakhir, silakan login ulang.")
    }

    @Test
    fun lihatSemuaRestok_hanyaMenampilkanYangPerluRestok() {
        loginOwner()
        rule.onNodeWithText("Lihat semua").performScrollTo().performClick()
        rule.waitUntil(15_000) { rule.onAllNodesWithText("9 produk").fetchSemanticsNodes().isNotEmpty() }
    }
}
