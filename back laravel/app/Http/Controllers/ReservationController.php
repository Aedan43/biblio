<?php

namespace App\Http\Controllers;

use App\Models\Reservation;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;

class ReservationController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $query = Reservation::with(['member.user', 'book']);

        if ($memberId = $request->get('member_id')) {
            $query->where('member_id', $memberId);
        }
        if ($status = $request->get('status')) {
            $query->where('status', $status);
        }

        return response()->json($query->latest()->paginate(15));
    }

    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'member_id' => 'required|exists:members,id',
            'book_id'   => 'required|exists:books,id',
        ]);

        $exists = Reservation::where('member_id', $data['member_id'])
            ->where('book_id', $data['book_id'])
            ->whereIn('status', ['pending', 'ready'])
            ->exists();

        if ($exists) {
            return response()->json(['message' => 'Ce membre a déjà une réservation active pour ce livre.'], 422);
        }

        $reservation = Reservation::create([
            'member_id'     => $data['member_id'],
            'book_id'       => $data['book_id'],
            'reserved_date' => now()->toDateString(),
            'expiry_date'   => now()->addDays(7)->toDateString(),
            'status'        => 'pending',
        ]);

        return response()->json($reservation->load(['member.user', 'book']), 201);
    }

    public function cancel(Reservation $reservation): JsonResponse
    {
        $reservation->update(['status' => 'cancelled']);
        return response()->json(['message' => 'Réservation annulée.']);
    }

    public function show(Reservation $reservation): JsonResponse
    {
        return response()->json($reservation->load(['member.user', 'book']));
    }
}
