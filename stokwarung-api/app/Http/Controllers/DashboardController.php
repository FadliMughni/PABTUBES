<?php

namespace App\Http\Controllers;

use App\Http\Resources\ProdukResource;
use App\Http\Resources\TransaksiResource;
use App\Models\TransaksiStok;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class DashboardController extends Controller
{
    public function __invoke(Request $request): JsonResponse
    {
        $user = $request->user();

        return $this->ok('Ringkasan diambil', $user->isPemilik() ? $this->pemilik($user) : $this->kasir($user));
    }

    private function pemilik(User $user): array
    {
        $produk = fn () => $user->toko->produk();

        return [
            'total_produk' => $produk()->count(),
            'stok_menipis' => $produk()->status('menipis')->count(),
            'stok_habis' => $produk()->status('habis')->count(),
            'nilai_stok' => (int) $produk()->selectRaw('COALESCE(SUM(harga_beli * stok), 0) AS nilai')->value('nilai'),
            'perlu_restok' => ProdukResource::collection(
                $produk()->with('kategori')
                    ->where(fn ($q) => $q->where('stok', 0)->orWhereColumn('stok', '<=', 'stok_minimum'))
                    ->orderBy('stok')->limit(5)->get()
            ),
        ];
    }

    private function kasir(User $user): array
    {
        $hariIni = fn () => TransaksiStok::terlihatOleh($user)
            ->where('jenis', 'keluar')
            ->where('tanggal', today()->toDateString());

        return [
            'transaksi_hari_ini' => $hariIni()->count(),
            'barang_keluar_hari_ini' => (int) $hariIni()->sum('jumlah'),
            'aktivitas_terakhir' => TransaksiResource::collection(
                TransaksiStok::terlihatOleh($user)->with(['produk', 'user'])->latest('id')->limit(3)->get()
            ),
        ];
    }
}
