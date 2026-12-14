<?php

use App\Http\Middleware\CekRole;
use Illuminate\Auth\AuthenticationException;
use Illuminate\Foundation\Application;
use Illuminate\Foundation\Configuration\Exceptions;
use Illuminate\Foundation\Configuration\Middleware;
use Illuminate\Http\Request;
use Illuminate\Validation\ValidationException;
use Symfony\Component\HttpKernel\Exception\HttpExceptionInterface;

return Application::configure(basePath: dirname(__DIR__))
    ->withRouting(
        web: __DIR__.'/../routes/web.php',
        api: __DIR__.'/../routes/api.php',
        commands: __DIR__.'/../routes/console.php',
        health: '/up',
    )
    ->withMiddleware(function (Middleware $middleware): void {
        $middleware->alias(['role' => CekRole::class]);
        $middleware->redirectGuestsTo(fn () => null);
    })
    ->withExceptions(function (Exceptions $exceptions): void {
        // Semua error API memakai susunan yang sama: success, message, dan errors untuk validasi.
        $exceptions->render(function (Throwable $e, Request $request) {
            if (! $request->is('api/*')) {
                return null;
            }
            if ($e instanceof ValidationException) {
                return response()->json([
                    'success' => false,
                    'message' => 'Data tidak valid',
                    'errors' => $e->errors(),
                ], 422);
            }

            [$status, $message] = match (true) {
                $e instanceof AuthenticationException => [401, 'Sesi berakhir, silakan login ulang'],
                $e instanceof HttpExceptionInterface => [$e->getStatusCode(), match ($e->getStatusCode()) {
                    404 => 'Data tidak ditemukan',
                    405 => 'Metode tidak didukung untuk alamat ini',
                    413 => 'Ukuran data terlalu besar',
                    429 => 'Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi.',
                    default => $e->getMessage(),
                }],
                default => [500, 'Terjadi kesalahan di server'],
            };

            return response()->json(['success' => false, 'message' => $message], $status);
        });
    })->create();
