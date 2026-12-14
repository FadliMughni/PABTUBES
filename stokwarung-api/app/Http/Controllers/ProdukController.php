<?php

namespace App\Http\Controllers;

use App\Http\Requests\ProdukRequest;
use App\Http\Resources\ProdukResource;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;

class ProdukController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $filter = $request->validate([
            'cari' => ['nullable', 'string', 'max:100'],
            'kategori_id' => ['nullable', 'integer'],
            'status' => ['nullable', 'in:aman,menipis,habis'],
        ]);

        $produk = $request->user()->toko->produk()
            ->with('kategori')
            ->when($filter['cari'] ?? null, function ($query, $cari) {
                $pola = '%'.addcslashes($cari, '%_\\').'%';
                $query->where(fn ($q) => $q->where('nama', 'like', $pola)->orWhere('sku', 'like', $pola));
            })
            ->when($filter['kategori_id'] ?? null, fn ($query, $id) => $query->where('kategori_id', $id))
            ->when($filter['status'] ?? null, fn ($query, $status) => $query->status($status))
            ->latest('id')
            ->get();

        return $this->ok('Daftar produk diambil', ProdukResource::collection($produk));
    }

    public function show(Request $request, int $id): JsonResponse
    {
        $produk = $request->user()->toko->produk()->with('kategori')->findOrFail($id);

        return $this->ok('Detail produk diambil', new ProdukResource($produk));
    }

    public function store(ProdukRequest $request): JsonResponse
    {
        $data = $this->data($request);

        $produk = DB::transaction(function () use ($request, $data) {
            $produk = $request->user()->toko->produk()->create($data);

            if ($request->integer('stok_awal') > 0) {
                $produk->catatStok($request->user(), 'masuk', $request->integer('stok_awal'), 'Stok awal');
            }

            return $produk;
        });

        return $this->ok('Produk ditambahkan', new ProdukResource($produk->load('kategori')), 201);
    }

    public function update(ProdukRequest $request, int $id): JsonResponse
    {
        $produk = $request->user()->toko->produk()->findOrFail($id);
        $fotoLama = $produk->foto;
        $produk->update($this->data($request));

        if ($fotoLama && $produk->foto !== $fotoLama) {
            Storage::disk('public')->delete($fotoLama);
        }

        return $this->ok('Produk diperbarui', new ProdukResource($produk->load('kategori')));
    }

    public function destroy(Request $request, int $id): JsonResponse
    {
        $produk = $request->user()->toko->produk()->findOrFail($id);

        DB::transaction(function () use ($produk) {
            // SKU dilepas supaya bisa dipakai lagi oleh produk baru.
            $produk->update(['sku' => null]);
            $produk->delete();
        });

        return $this->ok('Produk dihapus');
    }

    private function data(ProdukRequest $request): array
    {
        $data = $request->safe()->except(['foto', 'stok_awal']);

        if ($request->hasFile('foto')) {
            $data['foto'] = $request->file('foto')->store('produk', 'public');
        }

        return $data;
    }
}
