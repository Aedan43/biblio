<?php

namespace App\Http\Controllers;

use App\Models\Book;
use App\Models\Loan;
use App\Models\Member;
use App\Models\Reservation;
use Illuminate\View\View;

class DashboardController extends Controller
{
    public function index(): View
    {
        return view('dashboard.index', [
            'totalBooks'          => Book::count(),
            'totalMembers'        => Member::where('status', 'active')->count(),
            'activeLoans'         => Loan::where('status', 'active')->count(),
            'overdueLoans'        => Loan::where('status', 'active')
                                         ->where('due_date', '<', now())
                                         ->count(),
            'recentLoans'         => Loan::with(['member.user', 'book'])
                                         ->latest()
                                         ->take(8)
                                         ->get(),
            'pendingReservations' => Reservation::with(['member.user', 'book'])
                                                ->where('status', 'pending')
                                                ->latest()
                                                ->take(6)
                                                ->get(),
        ]);
    }
}
