<?php

use Illuminate\Support\Facades\Route;

use App\Http\Controllers\DashboardController;

Route::get('/', function () {
    return view('welcome');
});

Route::get('/dashboard', [DashboardController::class, 'index'])->name('dashboard');
Route::get('/report', [DashboardController::class, 'downloadReport']);
Route::get('/members', [DashboardController::class, 'members']);
Route::get('/books-list', [DashboardController::class, 'books']);
Route::get('/web-logout', [DashboardController::class, 'logout']);

// Simple import UI (for local testing)
Route::get('/import', function () {
    return view('import');
});
