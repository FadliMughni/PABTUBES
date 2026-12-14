<?php

namespace App\Http\Controllers;

use App\Http\Requests\KategoriRequest;
use App\Models\Kategori;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class KategoriController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $kategori = $request->user()->toko->kategori()->withCount('produk')->orderBy('id')->get();

        return $this->ok('Daftar kategori diambil', $kategori->map($this->format(...)));
    }

    public function store(KategoriRequest $request): JsonResponse
    {
        $kategori = $request->user()->toko->kategori()->create($request->validated());

        return $this->ok('Kategori ditambahkan', $this->format($kategori), 201);
    }

    public function update(KategoriRequest $request, int $id): JsonResponse
    {
        $kategori = $request->user()->toko->kategori()->withCount('produk')->findOrFail($id);
        $kategori->update($request->validated());

        return $this->ok('Kategori diperbarui', $this->format($kategori));
    }

    public function destroy(Request $request, int $id): JsonResponse
    {
        $kategori = $request->user()->toko->kategori()->withCount('produk')->findOrFail($id);

        abort_if(
            $kategori->produk_count > 0,
            409,
            "Kategori {$kategori->nama} masih berisi {$kategori->produk_count} produk. Pindahkan atau hapus produknya dulu."
        );
        $kategori->delete();

        return $this->ok('Kategori dihapus');
    }

    private function format(Kategori $kategori): array
    {
        return [
            'id' => $kategori->id,
            'nama' => $kategori->nama,
            'jumlah_produk' => $kategori->produk_count ?? 0,
        ];
    }
}
