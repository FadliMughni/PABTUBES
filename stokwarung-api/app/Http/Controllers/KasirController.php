<?php

namespace App\Http\Controllers;

use App\Http\Requests\KasirRequest;
use App\Http\Resources\UserResource;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class KasirController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $kasir = $request->user()->toko->users()->where('role', 'kasir')->orderByDesc('aktif')->orderBy('nama')->get();

        return $this->ok('Daftar kasir diambil', UserResource::collection($kasir));
    }

    public function store(KasirRequest $request): JsonResponse
    {
        $kasir = $request->user()->toko->users()->create([
            ...$request->validated(),
            'role' => 'kasir',
            'aktif' => true,
        ]);

        return $this->ok('Akun kasir ditambahkan', new UserResource($kasir), 201);
    }

    /** Akun dinonaktifkan, bukan dihapus, supaya riwayat stoknya tetap ada. */
    public function destroy(Request $request, int $id): JsonResponse
    {
        $kasir = $request->user()->toko->users()->where('role', 'kasir')->findOrFail($id);

        DB::transaction(function () use ($kasir) {
            $kasir->update(['aktif' => false]);
            $kasir->tokens()->delete();
        });

        return $this->ok('Akun kasir dinonaktifkan', new UserResource($kasir));
    }

    /** Mengaktifkan lagi akun kasir yang pernah dinonaktifkan. Password-nya tetap yang lama. */
    public function activate(Request $request, int $id): JsonResponse
    {
        $kasir = $request->user()->toko->users()->where('role', 'kasir')->findOrFail($id);
        $kasir->update(['aktif' => true]);

        return $this->ok('Akun kasir diaktifkan lagi', new UserResource($kasir));
    }
}
