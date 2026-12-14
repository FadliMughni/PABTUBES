<?php

namespace App\Http\Controllers;

use App\Http\Requests\LoginRequest;
use App\Http\Requests\PasswordRequest;
use App\Http\Requests\ProfilRequest;
use App\Http\Requests\RegisterRequest;
use App\Http\Resources\UserResource;
use App\Models\Toko;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

class AuthController extends Controller
{
    public function register(RegisterRequest $request): JsonResponse
    {
        $user = DB::transaction(function () use ($request) {
            $toko = Toko::create([
                'nama' => $request->nama_toko,
                'alamat' => $request->alamat,
                'telepon' => $request->telepon,
            ]);

            return $toko->users()->create([
                ...$request->safe()->only(['nama', 'email', 'password']),
                'role' => 'pemilik',
                'aktif' => true,
            ]);
        });

        return $this->ok('Registrasi berhasil', $this->sesi($user), 201);
    }

    public function login(LoginRequest $request): JsonResponse
    {
        $user = User::firstWhere('email', $request->email);

        abort_unless($user && Hash::check($request->password, $user->password), 401, 'Email atau password salah');
        abort_unless($user->aktif, 403, 'Akun ini sudah dinonaktifkan. Hubungi pemilik toko.');

        return $this->ok('Login berhasil', $this->sesi($user));
    }

    public function logout(Request $request): JsonResponse
    {
        $request->user()->currentAccessToken()->delete();

        return $this->ok('Logout berhasil');
    }

    public function profil(Request $request): JsonResponse
    {
        return $this->ok('Profil diambil', new UserResource($request->user()->load('toko')));
    }

    public function updateProfil(ProfilRequest $request): JsonResponse
    {
        $user = $request->user();

        DB::transaction(function () use ($request, $user) {
            $user->update($request->safe()->only(['nama', 'email']));

            if ($user->isPemilik() && $request->has('nama_toko')) {
                $user->toko->update([
                    'nama' => $request->nama_toko,
                    'alamat' => $request->alamat,
                    'telepon' => $request->telepon,
                ]);
            }
        });

        return $this->ok('Profil diperbarui', new UserResource($user->load('toko')));
    }

    public function updatePassword(PasswordRequest $request): JsonResponse
    {
        $user = $request->user();
        $user->update(['password' => $request->password]);
        // Perangkat lain harus login ulang dengan password baru.
        $user->tokens()->whereKeyNot($user->currentAccessToken()->getKey())->delete();

        return $this->ok('Password diubah');
    }

    private function sesi(User $user): array
    {
        return [
            'token' => $user->createToken('android')->plainTextToken,
            'user' => new UserResource($user->load('toko')),
        ];
    }
}
