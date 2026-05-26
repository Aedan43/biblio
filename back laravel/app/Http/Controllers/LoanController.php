<?php

namespace App\Http\Controllers;

use App\Models\Book;
use App\Models\Loan;
use App\Models\Member;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;
use Illuminate\Support\Facades\DB;

class LoanController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $query = Loan::with(['member.user', 'book', 'issuedBy']);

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
            'due_date'  => 'required|date|after:today',
        ]);

        $member = Member::findOrFail($data['member_id']);
        $book   = Book::findOrFail($data['book_id']);

        if (! $member->canBorrow()) {
            return response()->json(['message' => 'Ce membre ne peut pas emprunter davantage.'], 422);
        }

        if (! $book->isAvailable()) {
            return response()->json(['message' => 'Ce livre n\'est pas disponible.'], 422);
        }

        $loan = DB::transaction(function () use ($data, $book, $request) {
            $book->decrement('available_copies');

            return Loan::create([
                'member_id' => $data['member_id'],
                'book_id'   => $data['book_id'],
                'loan_date' => now()->toDateString(),
                'due_date'  => $data['due_date'],
                'status'    => 'active',
                'issued_by' => $request->user()->id,
            ]);
        });

        return response()->json($loan->load(['member.user', 'book']), 201);
    }

    public function returnBook(Request $request, Loan $loan): JsonResponse
    {
        if ($loan->status !== 'active') {
            return response()->json(['message' => 'Ce prêt n\'est pas actif.'], 422);
        }

        DB::transaction(function () use ($loan) {
            $fine = $loan->calculateFine();

            $loan->update([
                'returned_date' => now()->toDateString(),
                'status'        => 'returned',
                'fine_amount'   => $fine,
            ]);

            $loan->book->increment('available_copies');
        });

        return response()->json($loan->fresh()->load(['member.user', 'book']));
    }

    public function show(Loan $loan): JsonResponse
    {
        return response()->json($loan->load(['member.user', 'book', 'issuedBy']));
    }
}
