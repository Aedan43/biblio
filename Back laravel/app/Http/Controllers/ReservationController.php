<?php

namespace App\Http\Controllers;

use App\Models\Book;
use App\Models\Reservation;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;

class ReservationController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $user = $request->user();
        if ($user->role !== 'membre') {
             return response()->json(Reservation::with(['book', 'member.user'])->get());
        }

        $member = $user->member;
        $reservations = Reservation::with('book')
            ->where('member_id', $member->id)
            ->orderBy('created_at', 'desc')
            ->get();

        return response()->json($reservations);
    }

    public function store(Request $request): JsonResponse
    {
        $user = $request->user();
        if ($user->role !== 'membre') {
            return response()->json(['message' => 'Seuls les membres peuvent réserver.'], 403);
        }

        $request->validate([
            'book_id' => 'required|exists:books,id',
        ]);

        $book = Book::findOrFail($request->book_id);

        // On peut réserver même si le livre est emprunté (c'est le but d'une réservation)
        // Mais on vérifie si l'utilisateur n'a pas déjà une réservation active pour ce livre
        $exists = Reservation::where('book_id', $book->id)
            ->where('member_id', $user->member->id)
            ->where('status', 'pending')
            ->exists();

        if ($exists) {
            return response()->json(['message' => 'Vous avez déjà une réservation en attente pour ce livre.'], 422);
        }

        $reservation = Reservation::create([
            'book_id' => $book->id,
            'member_id' => $user->member->id,
            'reservation_date' => now()->toDateString(),
            'status' => 'pending',
        ]);

        return response()->json($reservation->load('book'), 201);
    }

    public function cancel(int $id): JsonResponse
    {
        $reservation = Reservation::findOrFail($id);
        $reservation->update(['status' => 'cancelled']);

        return response()->json(['message' => 'Réservation annulée.']);
    }
}
