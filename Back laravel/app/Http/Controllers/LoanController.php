<?php

namespace App\Http\Controllers;

use App\Models\Book;
use App\Models\Loan;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;
use Illuminate\Support\Carbon;

class LoanController extends Controller
{
    public const DUE_DAYS = 14;
    public const DAILY_LATE_FEE = 1.00;

    public function index(Request $request): JsonResponse
    {
        $user = $request->user();
        if ($user->role !== 'membre') {
            return response()->json(['message' => 'Accès réservé aux membres.'], 403);
        }

        $member = $user->member;
        if (!$member) {
            return response()->json(['message' => 'Profil membre non trouvé.'], 404);
        }

        $loans = Loan::with('book')
            ->where('member_id', $member->id)
            ->orderBy('created_at', 'desc')
            ->get();

        return response()->json($loans);
    }

    public function store(Request $request): JsonResponse
    {
        $user = $request->user();
        $memberId = null;

        if ($user->role === 'membre') {
            // Vérifier si le profil membre existe
            if (!$user->member) {
                return response()->json(['message' => 'Profil membre manquant. Veuillez contacter la bibliothèque.'], 403);
            }
            $memberId = $user->member->id;
        } else {
            // Pour le bibliothécaire, le member_id doit être fourni
            $request->validate(['member_id' => 'required|exists:members,id']);
            $memberId = $request->member_id;
        }

        $request->validate([
            'book_id' => 'required|exists:books,id',
        ]);

        $book = Book::findOrFail($request->book_id);

        if (! $book->available) {
            return response()->json(['message' => 'Livre non disponible.'], 422);
        }

        $loan = Loan::create([
            'book_id' => $book->id,
            'member_id' => $memberId,
            'loan_date' => now()->toDateString(),
            'status' => 'active',
            'late_fee' => 0,
        ]);

        $book->update(['available' => false]);

        return response()->json($loan->load(['book', 'member']), 201);
    }

    public function returnLoan(int $id): JsonResponse
    {
        $loan = Loan::with(['book', 'member'])->findOrFail($id);

        if ($loan->status !== 'active') {
            return response()->json(['message' => 'Le prêt est déjà retourné.'], 422);
        }

        $returnDate = now()->toDateString();
        $loanDuration = Carbon::parse($loan->loan_date)->diffInDays($returnDate);
        $lateDays = max(0, $loanDuration - self::DUE_DAYS);
        $lateFee = $lateDays * self::DAILY_LATE_FEE;

        $loan->update([
            'return_date' => $returnDate,
            'status' => 'returned',
            'late_fee' => $lateFee,
        ]);

        $loan->book->update(['available' => true]);

        return response()->json([
            'loan' => $loan->fresh()->load(['book', 'member']),
            'late_fee' => number_format($lateFee, 2),
        ]);
    }
}
