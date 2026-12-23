<?php

use App\Http\Controllers\AuthController;
use App\Http\Controllers\DashboardController;
use App\Http\Controllers\KasirController;
use App\Http\Controllers\KategoriController;
use App\Http\Controllers\ProdukController;
use App\Http\Controllers\TransaksiController;
use Illuminate\Support\Facades\Route;

Route::pattern('id', '[0-9]+');

// Dibatasi per menit supaya password tidak bisa dicoba terus-menerus.
Route::middleware('throttle:30,1')->group(function () {
    Route::post('/register', [AuthController::class, 'register']);
    Route::post('/login', [AuthController::class, 'login']);
});

Route::middleware('auth:sanctum')->group(function () {
    // Semua peran
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/profil', [AuthController::class, 'profil']);
    Route::put('/profil', [AuthController::class, 'updateProfil']);
    Route::put('/profil/password', [AuthController::class, 'updatePassword']);
    Route::get('/dashboard', DashboardController::class);
    Route::get('/produk', [ProdukController::class, 'index']);
    Route::get('/produk/{id}', [ProdukController::class, 'show']);
    Route::get('/kategori', [KategoriController::class, 'index']);
    Route::get('/transaksi', [TransaksiController::class, 'index']);
    Route::post('/transaksi', [TransaksiController::class, 'store']);

    // Khusus Pemilik
    Route::middleware('role:pemilik')->group(function () {
        Route::post('/produk', [ProdukController::class, 'store']);
        Route::put('/produk/{id}', [ProdukController::class, 'update']);
        Route::delete('/produk/{id}', [ProdukController::class, 'destroy']);
        Route::post('/kategori', [KategoriController::class, 'store']);
        Route::put('/kategori/{id}', [KategoriController::class, 'update']);
        Route::delete('/kategori/{id}', [KategoriController::class, 'destroy']);
        Route::get('/kasir', [KasirController::class, 'index']);
        Route::post('/kasir', [KasirController::class, 'store']);
        Route::delete('/kasir/{id}', [KasirController::class, 'destroy']);
        Route::put('/kasir/{id}/aktifkan', [KasirController::class, 'activate']);
    });
});
