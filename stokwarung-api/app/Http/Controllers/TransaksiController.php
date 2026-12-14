<?php

namespace App\Http\Controllers;

use App\Http\Requests\TransaksiRequest;
use App\Http\Resources\TransaksiResource;
use App\Models\TransaksiStok;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;

class TransaksiController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $request->validate(['produk_id' => ['nullable', 'integer']]);

        $transaksi = TransaksiStok::terlihatOleh($request->user())
            ->with(['produk', 'user'])
            ->when($request->produk_id, fn ($query, $id) => $query->where('produk_id', $id))
            ->latest('id')
            // shortcut: hanya 200 catatan terbaru, ganti dengan paginate() jika riwayat lama perlu dibuka
            ->limit(200)
            ->get();

        return $this->ok('Riwayat stok diambil', TransaksiResource::collection($transaksi));
    }

    public function store(TransaksiRequest $request): JsonResponse
    {
        $user = $request->user();
        abort_if($request->jenis === 'masuk' && ! $user->isPemilik(), 403, 'Stok masuk hanya bisa dicatat Pemilik');

        $transaksi = DB::transaction(function () use ($request, $user) {
            // Baris produk dikunci supaya dua pencatatan bersamaan tidak memakai angka stok yang sama.
            $produk = $user->toko->produk()->lockForUpdate()->findOrFail($request->produk_id);

            if ($request->jenis === 'keluar' && $request->integer('jumlah') > $produk->stok) {
                throw ValidationException::withMessages([
                    'jumlah' => "Stok tidak cukup. Stok tersedia {$produk->stok} {$produk->satuan}.",
                ]);
            }

            return $produk->catatStok(
                $user,
                $request->jenis,
                $request->integer('jumlah'),
                $request->keterangan,
                $request->tanggal,
            );
        });

        return $this->ok('Transaksi berhasil disimpan', new TransaksiResource($transaksi->load(['produk', 'user'])), 201);
    }
}
