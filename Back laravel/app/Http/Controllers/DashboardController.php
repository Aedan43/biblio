<?php

namespace App\Http\Controllers;

use App\Models\Book;
use App\Models\Loan;
use App\Models\User;
use Illuminate\Http\Request;

class DashboardController extends Controller
{
    public function index()
    {
        $stats = [
            'books_count' => Book::count(),
            'active_loans' => Loan::where('status', 'active')->count(),
            'users_count' => User::count(),
            'overdue_loans' => Loan::where('status', 'active')->where('return_date', '<', now())->count(),
        ];

        $recent_loans = Loan::with(['book', 'member.user'])->latest()->take(5)->get();

        return view('dashboard', compact('stats', 'recent_loans'));
    }

    public function librarianStats()
    {
        $totalLoans = Loan::count();
        $overdueBooks = Loan::where('status', 'active')
            ->whereRaw('DATE_ADD(loan_date, INTERVAL 14 DAY) < ?', [now()->toDateString()])
            ->count();

        // Calcul d'une tendance fictive pour le badge
        $loansTrend = "+12%";

        return response()->json([
            'total_loans' => (string)$totalLoans,
            'overdue_books' => (string)$overdueBooks,
            'loans_trend' => $loansTrend,
        ]);
    }

    public function popularBooks()
    {
        // Livres les plus empruntés avec relations
        return Book::with(['author', 'category'])
            ->withCount('loans')
            ->orderBy('loans_count', 'desc')
            ->take(10)
            ->get();
    }

    public function downloadReport()
    {
        $stats = [
            'new_books' => Book::whereMonth('created_at', now()->month)->count(),
            'total_loans' => Loan::whereMonth('created_at', now()->month)->count(),
            'overdue_count' => Loan::where('status', 'active')
                ->whereRaw('DATE_ADD(loan_date, INTERVAL 14 DAY) < ?', [now()->toDateString()])
                ->count(),
            'fines_total' => Loan::whereMonth('return_date', now()->month)->sum('late_fee'),
        ];

        $recent_loans = Loan::with(['book', 'member.user'])->latest()->take(20)->get();

        return view('reports.monthly', compact('stats', 'recent_loans'));
    }

    public function members()
    {
        $members = \App\Models\Member::with('user')
            ->withCount(['loans' => function($query) {
                $query->where('status', 'active');
            }])
            ->get();

        return view('members.index', compact('members'));
    }

    public function books()
    {
        $books = Book::with(['author', 'category'])->paginate(15);
        return view('books.index', compact('books'));
    }

    public function logout(Request $request)
    {
        // Pour le web, on redirige simplement vers l'accueil ou le login
        return redirect('/')->with('message', 'Déconnecté');
    }
}
