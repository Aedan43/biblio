<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\AuthController;

/*
|--------------------------------------------------------------------------
| API Routes
|--------------------------------------------------------------------------
*/

// --- ROUTES PUBLIQUES ---
Route::post('/login', [AuthController::class, 'login']);
Route::post('/register', [AuthController::class, 'register']);
Route::post('/forgot-password', [AuthController::class, 'forgotPassword']);
Route::get('/books', [App\Http\Controllers\BookController::class, 'index']); // Public
Route::get('/books/{book}', [App\Http\Controllers\BookController::class, 'show']); // Public

// Affiche le formulaire de réinitialisation
Route::get('/reset-password/{token}', function (string $token) {
    return view('auth.reset-password', ['token' => $token]);
})->name('password.reset');

// Traite la soumission du formulaire
Route::post('/reset-password', [AuthController::class, 'resetPassword']);

// --- ROUTES PROTÉGÉES (Nécessitent un Token) ---
Route::middleware('auth:sanctum')->group(function () {

    // Déconnexion
    Route::post('/logout', [AuthController::class, 'logout']);

    // Exemple d'obtention de l'utilisateur connecté
    Route::get('/user', function (Request $request) {
        return $request->user();
    });

    // Routes accessibles par tout le monde connecté (Lecteurs et Biblio)
    Route::get('/books', [App\Http\Controllers\BookController::class, 'index']);
    Route::get('/books/{book}', [App\Http\Controllers\BookController::class, 'show']);
    Route::get('/loans', [App\Http\Controllers\LoanController::class, 'index']);
    Route::post('/loans', [App\Http\Controllers\LoanController::class, 'store']);
    Route::get('/reservations', [App\Http\Controllers\ReservationController::class, 'index']);
    Route::post('/reservations', [App\Http\Controllers\ReservationController::class, 'store']);
    Route::post('/books/{id}/reviews', [App\Http\Controllers\BookController::class, 'storeReview']);

    // Profil
    Route::post('/profile/photo', [App\Http\Controllers\ProfileController::class, 'updatePhoto']);
    Route::post('/profile/password', [App\Http\Controllers\ProfileController::class, 'changePassword']);

    // Stats publiques
    Route::get('/stats/popular-books', [App\Http\Controllers\DashboardController::class, 'popularBooks']);

    // --- ROUTES RÉSERVÉES AUX BIBLIOTHÉCAIRES ---
    Route::middleware([\App\Http\Middleware\CheckLibrarian::class])->group(function () {
        // Ajouter un livre
        Route::post('/books', [App\Http\Controllers\BookController::class, 'store']);
        // Importation
        Route::post('/books/import', [App\Http\Controllers\ImportController::class, 'books']);
        // Supprimer ou modifier un livre
        Route::delete('/books/{book}', [App\Http\Controllers\BookController::class, 'destroy']);
        Route::patch('/books/{book}', [App\Http\Controllers\BookController::class, 'update']);
        // Valider un retour (via scan)
        Route::patch('/loans/{id}/return', [App\Http\Controllers\LoanController::class, 'returnLoan']);
        // Stats Bibliothécaire
        Route::get('/stats/librarian', [App\Http\Controllers\DashboardController::class, 'librarianStats']);
        Route::get('/reports/monthly', [App\Http\Controllers\DashboardController::class, 'downloadReport']);
    });
});
