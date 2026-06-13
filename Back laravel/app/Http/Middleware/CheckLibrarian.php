<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation.Response;

class CheckLibrarian
{
    /**
     * Handle an incoming request.
     */
    public function handle(Request $request, Closure $next): Response
    {
        // Vérifie si l'utilisateur est connecté ET s'il est bibliothécaire
        if ($request->user() && $request->user()->role === 'bibliothecaire') {
            return $next($request);
        }

        // Sinon, on renvoie une erreur 403 (Accès interdit)
        return response()->json([
            'message' => 'Accès refusé. Cette action est réservée aux bibliothécaires.'
        ], 403);
    }
}
