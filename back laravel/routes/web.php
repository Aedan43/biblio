<?php

use App\Http\Controllers\DashboardController;
use Illuminate\Support\Facades\Route;

Route::middleware(['auth'])->group(function () {
    Route::get('/', [DashboardController::class, 'index'])->name('dashboard');
    Route::get('/dashboard', [DashboardController::class, 'index']);

    // Web routes for books, members, loans, reservations
    Route::resource('books',        \App\Http\Controllers\BookController::class)->except(['store','update','destroy']);
    Route::resource('members',      \App\Http\Controllers\MemberController::class);
    Route::resource('loans',        \App\Http\Controllers\LoanController::class)->only(['index','show']);
    Route::resource('reservations', \App\Http\Controllers\ReservationController::class)->only(['index','show']);
});

require __DIR__ . '/auth.php';
