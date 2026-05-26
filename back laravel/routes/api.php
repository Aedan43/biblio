<?php

use App\Http\Controllers\AuthController;
use App\Http\Controllers\BookController;
use App\Http\Controllers\LoanController;
use App\Http\Controllers\ReservationController;
use Illuminate\Support\Facades\Route;

/*
|--------------------------------------------------------------------------
| Routes publiques
|--------------------------------------------------------------------------
*/

Route::post('/register', [AuthController::class, 'register']);
Route::post('/login',    [AuthController::class, 'login']);

/*
|--------------------------------------------------------------------------
| Routes protégées (Sanctum)
|--------------------------------------------------------------------------
*/

Route::middleware('auth:sanctum')->group(function () {

    // Auth
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/me',      [AuthController::class, 'me']);

    // Livres — lecture accessible à tous les authentifiés
    Route::get('/books',       [BookController::class, 'index']);
    Route::get('/books/{book}', [BookController::class, 'show']);

    // Réservations — membres et bibliothécaires
    Route::get('/reservations',                          [ReservationController::class, 'index']);
    Route::post('/reservations',                         [ReservationController::class, 'store']);
    Route::get('/reservations/{reservation}',            [ReservationController::class, 'show']);
    Route::patch('/reservations/{reservation}/cancel',   [ReservationController::class, 'cancel']);

    /*
    |----------------------------------------------------------------------
    | Routes bibliothécaires uniquement
    |----------------------------------------------------------------------
    */
    Route::middleware('role:bibliothecaire')->group(function () {

        // CRUD livres
        Route::post('/books',           [BookController::class, 'store']);
        Route::put('/books/{book}',     [BookController::class, 'update']);
        Route::delete('/books/{book}',  [BookController::class, 'destroy']);

        // Prêts
        Route::get('/loans',                         [LoanController::class, 'index']);
        Route::post('/loans',                        [LoanController::class, 'store']);
        Route::get('/loans/{loan}',                  [LoanController::class, 'show']);
        Route::patch('/loans/{loan}/return',         [LoanController::class, 'returnBook']);
    });
});
