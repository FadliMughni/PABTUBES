<?php

namespace Database\Seeders;

use App\Models\Toko;
use Illuminate\Database\Seeder;
use Illuminate\Support\Carbon;
use Illuminate\Support\Facades\DB;

/**
 * Data contoh untuk demo.
 * Pemilik: sari@tokobusari.id, kasir: rina.kasir@tokobusari.id, password keduanya "password123".
 */
class DatabaseSeeder extends Seeder
{
    /** Barang yang dicatat keluar oleh kasir hari ini: SKU => jumlah. */
    private const KELUAR_HARI_INI = ['KP-015' => 10, 'AQ-021' => 12, 'IM-010' => 5];

    public function run(): void
    {
        DB::transaction(function () {
            $toko = Toko::create([
                'nama' => 'Toko Kelontong Bu Sari',
                'alamat' => 'Jl. Melati No. 12, Bandung',
                'telepon' => '081234567890',
            ]);
            $akun = fn ($nama, $email, $role) => $toko->users()->create([
                'nama' => $nama, 'email' => $email, 'password' => 'password123', 'role' => $role, 'aktif' => true,
            ]);
            $pemilik = $akun('Sari Wulandari', 'sari@tokobusari.id', 'pemilik');
            $kasir = $akun('Rina Anggraini', 'rina.kasir@tokobusari.id', 'kasir');

            $daftar = collect(json_decode(file_get_contents(__DIR__.'/data/produk.json'), true, flags: JSON_THROW_ON_ERROR));
            $kategori = $daftar->pluck('kategori')->unique()
                ->mapWithKeys(fn ($nama) => [$nama => $toko->kategori()->create(['nama' => $nama])->id]);

            $produk = [];
            // Stok awal dicatat seolah-olah seminggu yang lalu.
            Carbon::setTestNow(now()->subWeek());
            // Dibalik supaya produk pertama di berkas tampil paling atas (urutan terbaru).
            foreach ($daftar->reverse() as $item) {
                $baris = $toko->produk()->create([
                    ...collect($item)->except(['kategori', 'stok'])->all(),
                    'kategori_id' => $kategori[$item['kategori']],
                ]);
                $awal = $item['stok'] + (self::KELUAR_HARI_INI[$item['sku']] ?? 0);
                if ($awal > 0) {
                    $baris->catatStok($pemilik, 'masuk', $awal, 'Stok awal');
                }
                $produk[$item['sku']] = $baris;
            }
            Carbon::setTestNow();
            foreach (self::KELUAR_HARI_INI as $sku => $jumlah) {
                $produk[$sku]->catatStok($kasir, 'keluar', $jumlah, 'Penjualan eceran');
            }
        });
    }
}
