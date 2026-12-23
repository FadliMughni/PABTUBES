<?php

namespace Tests\Feature;

use App\Models\Produk;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Storage;
use Tests\TestCase;

/** Kode API-xx mengikuti tabel 5.3 di laporan. */
class ApiTest extends TestCase
{
    use RefreshDatabase;

    protected bool $seed = true;

    private function sebagai(string $email): static
    {
        $this->app['auth']->forgetGuards();
        $token = User::firstWhere('email', $email)->createToken('tes')->plainTextToken;

        return $this->withHeader('Authorization', "Bearer $token");
    }

    private function pemilik(): static
    {
        return $this->sebagai('sari@tokobusari.id');
    }

    private function kasir(): static
    {
        return $this->sebagai('rina.kasir@tokobusari.id');
    }

    private function produk(string $sku): Produk
    {
        return Produk::firstWhere('sku', $sku);
    }

    private function isian(array $ganti = []): array
    {
        return [
            'nama' => 'Teh Uji', 'kategori_id' => $this->produk('BR-001')->kategori_id, 'sku' => 'UJI-1', 'satuan' => 'pcs',
            'harga_beli' => 1000, 'harga_jual' => 1500, 'stok_awal' => 7, 'stok_minimum' => 2, ...$ganti,
        ];
    }

    public function test_api01_login_benar_mendapat_token(): void
    {
        $this->postJson('/api/login', ['email' => 'sari@tokobusari.id', 'password' => 'password123'])
            ->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonPath('data.user.role', 'pemilik')
            ->assertJsonStructure(['success', 'message', 'data' => ['token', 'user' => ['toko']]]);
    }

    public function test_api02_password_salah(): void
    {
        $this->postJson('/api/login', ['email' => 'sari@tokobusari.id', 'password' => 'salah123'])
            ->assertUnauthorized()
            ->assertExactJson(['success' => false, 'message' => 'Email atau password salah']);
    }

    public function test_api03_semua_endpoint_terproteksi_menolak_tanpa_token(): void
    {
        $diperiksa = 0;
        foreach (app('router')->getRoutes() as $route) {
            if (! str_starts_with($route->uri(), 'api/') || in_array($route->uri(), ['api/login', 'api/register'])) {
                continue;
            }
            $this->json($route->methods()[0], '/'.str_replace('{id}', '1', $route->uri()))
                ->assertUnauthorized()->assertJsonPath('success', false);
            $diperiksa++;
        }
        $this->assertSame(19, $diperiksa);
    }

    public function test_api04_daftar_produk_dengan_pencarian_dan_status(): void
    {
        $this->pemilik()->getJson('/api/produk')->assertOk()->assertJsonCount(128, 'data');
        $this->getJson('/api/produk?cari=ramos')->assertJsonCount(1, 'data')->assertJsonPath('data.0.sku', 'BR-001');
        $this->getJson('/api/produk?status=menipis')->assertJsonCount(7, 'data');
        $this->getJson('/api/produk?status=habis')->assertJsonCount(2, 'data');
        $this->getJson('/api/produk?cari=%25')->assertJsonCount(0, 'data');
    }

    public function test_api05_tambah_produk_mencatat_stok_awal_dan_foto(): void
    {
        Storage::fake('public');
        $id = $this->pemilik()->post('/api/produk', $this->isian(['foto' => UploadedFile::fake()->image('a.jpg')]))
            ->assertCreated()->assertJsonPath('data.stok', 7)->json('data.id');

        Storage::disk('public')->assertExists(Produk::find($id)->foto);
        $this->assertDatabaseHas('transaksi_stok', ['produk_id' => $id, 'jenis' => 'masuk', 'jumlah' => 7]);
    }

    public function test_api06_kasir_tidak_bisa_mengelola(): void
    {
        $id = $this->produk('BR-001')->id;
        $this->kasir()->postJson('/api/produk', $this->isian())->assertForbidden()->assertJsonPath('success', false);
        $this->putJson("/api/produk/$id", $this->isian())->assertForbidden();
        $this->deleteJson("/api/produk/$id")->assertForbidden();
        $this->postJson('/api/kategori', ['nama' => 'Rokok'])->assertForbidden();
        $this->getJson('/api/kasir')->assertForbidden();
    }

    public function test_api07_foto_pdf_ditolak(): void
    {
        $this->pemilik()->post('/api/produk', $this->isian(['foto' => UploadedFile::fake()->create('a.pdf', 10, 'application/pdf')]))
            ->assertUnprocessable()->assertJsonValidationErrors('foto');
    }

    public function test_validasi_harga_dan_sku(): void
    {
        $this->pemilik()->postJson('/api/produk', $this->isian(['sku' => 'br-001', 'harga_jual' => 900]))
            ->assertUnprocessable()
            ->assertJsonPath('errors.sku.0', 'SKU sudah dipakai produk lain')
            ->assertJsonPath('errors.harga_jual.0', 'Harga jual tidak boleh lebih rendah dari harga beli');
    }

    public function test_api08_ubah_produk_dengan_foto_tanpa_mengubah_stok(): void
    {
        Storage::fake('public');
        $produk = $this->produk('BR-001');
        $isian = $this->isian(['sku' => 'BR-001', 'stok' => 999, 'stok_awal' => 999, '_method' => 'PUT']);

        $this->pemilik()->post("/api/produk/$produk->id", [...$isian, 'foto' => UploadedFile::fake()->image('a.png')])
            ->assertOk()->assertJsonPath('data.nama', 'Teh Uji')->assertJsonPath('data.stok', 24);
        $lama = $produk->refresh()->foto;

        $this->post("/api/produk/$produk->id", [...$isian, 'foto' => UploadedFile::fake()->image('b.png')])->assertOk();
        Storage::disk('public')->assertMissing($lama);
        Storage::disk('public')->assertExists($produk->refresh()->foto);
    }

    public function test_form_data_tetap_menghasilkan_angka(): void
    {
        $produk = Produk::where('sku', 'BR-001')->firstOrFail();
        $teks = array_map('strval', $this->isian(['sku' => 'BR-001', '_method' => 'PUT']));

        $data = $this->pemilik()->post("/api/produk/$produk->id", $teks)->assertOk()->json('data');

        foreach (['kategori_id', 'harga_beli', 'harga_jual', 'stok', 'stok_minimum'] as $kolom) {
            $this->assertIsInt($data[$kolom], $kolom);
        }
    }

    public function test_api09_toko_lain_tidak_bisa_melihat_data(): void
    {
        $id = $this->produk('BR-001')->id;
        $kategori = $this->produk('BR-001')->kategori_id;
        $this->postJson('/api/register', [
            'nama' => 'Budi', 'nama_toko' => 'Toko Budi', 'email' => 'budi@toko.id',
            'password' => 'rahasia1', 'password_confirmation' => 'rahasia1',
        ])->assertCreated();

        $this->sebagai('budi@toko.id')->getJson("/api/produk/$id")->assertNotFound()->assertJsonPath('success', false);
        $this->getJson('/api/produk')->assertJsonCount(0, 'data');
        $this->getJson('/api/transaksi')->assertJsonCount(0, 'data');
        $this->deleteJson("/api/kategori/$kategori")->assertNotFound();
        $this->postJson('/api/transaksi', ['produk_id' => $id, 'jenis' => 'masuk', 'jumlah' => 1])->assertNotFound();
        $this->postJson('/api/produk', $this->isian())->assertJsonValidationErrors('kategori_id');
    }

    public function test_api10_kategori_berisi_produk_tidak_terhapus(): void
    {
        $this->pemilik()->deleteJson('/api/kategori/'.$this->produk('BR-001')->kategori_id)->assertConflict();

        $id = $this->postJson('/api/kategori', ['nama' => 'Rokok'])->assertCreated()->json('data.id');
        $this->putJson("/api/kategori/$id", ['nama' => 'Rokok'])->assertOk();
        $this->putJson("/api/kategori/$id", ['nama' => 'sembako'])->assertJsonValidationErrors('nama');

        // Kategori yang produknya sudah dihapus semua boleh dihapus.
        $produk = $this->postJson('/api/produk', $this->isian(['kategori_id' => $id]))->json('data.id');
        $this->deleteJson("/api/produk/$produk")->assertOk();
        $this->deleteJson("/api/kategori/$id")->assertOk();
        $this->getJson("/api/transaksi?produk_id=$produk")->assertJsonCount(1, 'data');
        $this->postJson('/api/produk', $this->isian())->assertCreated();
    }

    public function test_api11_stok_keluar_melebihi_stok(): void
    {
        $produk = $this->produk('MG-002');
        $this->kasir()->postJson('/api/transaksi', ['produk_id' => $produk->id, 'jenis' => 'keluar', 'jumlah' => 5])
            ->assertUnprocessable()->assertJsonValidationErrors('jumlah');
        $this->assertSame(4, $produk->refresh()->stok);

        $this->postJson('/api/transaksi', ['produk_id' => $produk->id, 'jenis' => 'keluar', 'jumlah' => 4])
            ->assertCreated()->assertJsonPath('data.stok_sekarang', 0);
    }

    public function test_api12_kasir_tidak_bisa_stok_masuk_dan_hanya_melihat_catatannya(): void
    {
        $this->kasir()->postJson('/api/transaksi', ['produk_id' => $this->produk('BR-001')->id, 'jenis' => 'masuk', 'jumlah' => 1])
            ->assertForbidden();
        $this->getJson('/api/transaksi')->assertJsonCount(3, 'data');
        $this->getJson('/api/dashboard')->assertOk()
            ->assertJsonPath('data.transaksi_hari_ini', 3)->assertJsonPath('data.barang_keluar_hari_ini', 27);
    }

    public function test_dashboard_pemilik(): void
    {
        $this->pemilik()->getJson('/api/dashboard')->assertOk()
            ->assertJsonPath('data.total_produk', 128)
            ->assertJsonPath('data.stok_menipis', 7)
            ->assertJsonPath('data.stok_habis', 2)
            ->assertJsonCount(5, 'data.perlu_restok');
    }

    public function test_api13_token_tidak_berlaku_setelah_logout(): void
    {
        $this->pemilik()->postJson('/api/logout')->assertOk();
        $this->app['auth']->forgetGuards();
        $this->getJson('/api/profil')->assertUnauthorized();
    }

    public function test_kasir_dinonaktifkan_tidak_bisa_masuk(): void
    {
        $id = $this->pemilik()->postJson('/api/kasir', ['nama' => 'Doni', 'email' => 'doni@toko.id', 'password' => 'rahasia1'])
            ->assertCreated()->json('data.id');
        $this->deleteJson("/api/kasir/$id")->assertOk()->assertJsonPath('data.aktif', false);
        $this->postJson('/api/login', ['email' => 'doni@toko.id', 'password' => 'rahasia1'])->assertForbidden();
    }

    public function test_kasir_bisa_diaktifkan_lagi(): void
    {
        $id = $this->pemilik()->postJson('/api/kasir', ['nama' => 'Doni', 'email' => 'doni@toko.id', 'password' => 'rahasia1'])
            ->assertCreated()->json('data.id');
        $this->deleteJson("/api/kasir/$id")->assertOk();
        $this->putJson("/api/kasir/$id/aktifkan")->assertOk()->assertJsonPath('data.aktif', true);
        $this->postJson('/api/login', ['email' => 'doni@toko.id', 'password' => 'rahasia1'])->assertOk();
        $this->kasir()->putJson("/api/kasir/$id/aktifkan")->assertForbidden();
    }

    public function test_profil_dan_password(): void
    {
        $this->kasir()->putJson('/api/profil', ['nama' => 'Rina A', 'email' => 'rina.kasir@tokobusari.id', 'nama_toko' => 'Dibajak'])
            ->assertOk()->assertJsonPath('data.nama', 'Rina A')->assertJsonPath('data.toko.nama', 'Toko Kelontong Bu Sari');

        $baru = ['password' => 'barubaru1', 'password_confirmation' => 'barubaru1'];
        $this->putJson('/api/profil/password', ['password_lama' => 'salah123', ...$baru])->assertJsonValidationErrors('password_lama');
        $this->putJson('/api/profil/password', ['password_lama' => 'password123', ...$baru])->assertOk();
        $this->postJson('/api/login', ['email' => 'rina.kasir@tokobusari.id', 'password' => 'barubaru1'])->assertOk();
    }
}
