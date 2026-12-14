<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class CekRole
{
    public function handle(Request $request, Closure $next, string $role): Response
    {
        abort_unless($request->user()->role === $role, 403, 'Hanya Pemilik yang bisa melakukan ini');

        return $next($request);
    }
}
