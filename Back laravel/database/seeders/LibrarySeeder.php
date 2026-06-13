<?php

namespace Database\Seeders;

use App\Models\Author;
use App\Models\Book;
use App\Models\Category;
use App\Models\Loan;
use App\Models\Member;
use App\Models\Reservation;
use Carbon\Carbon;
use Illuminate\Database\Seeder;

class LibrarySeeder extends Seeder
{
    public function run(): void
    {
        $authors = Author::factory()->count(10)->create();
        $categories = Category::factory()->count(6)->create();

        // On génère les livres en passant directement les IDs d'auteur et de catégorie au moment de la création
        for ($i = 0; $i < 100; $i++) {
            Book::factory()->create([
                'author_id' => $authors->random()->id,
                'category_id' => $categories->random()->id,
            ]);
        }

        $books = Book::all();
        $members = Member::factory()->count(20)->create();

        $loanBooks = $books->shuffle()->take(20);
        foreach ($loanBooks->values() as $index => $book) {
            $member = $members->random();
            $loanDate = Carbon::now()->subDays(rand(1, 30));
            $isReturned = $index >= 12;
            $returnDate = null;
            $lateFee = 0;

            if ($isReturned) {
                $returnDate = $loanDate->copy()->addDays(rand(5, 25));
                $lateDays = max(0, $returnDate->diffInDays($loanDate) - 14);
                $lateFee = $lateDays * 1.00;
                $book->available = true;
            } else {
                $book->available = false;
            }
            $book->save();

            Loan::create([
                'book_id' => $book->id,
                'member_id' => $member->id,
                'loan_date' => $loanDate->toDateString(),
                'return_date' => $returnDate ? $returnDate->toDateString() : null,
                'status' => $isReturned ? 'returned' : 'active',
                'late_fee' => $lateFee,
            ]);
        }

        $reservationBooks = $books->shuffle()->take(15);
        foreach ($reservationBooks as $book) {
            Reservation::create([
                'book_id' => $book->id,
                'member_id' => $members->random()->id,
                'reservation_date' => Carbon::now()->subDays(rand(0, 10))->toDateString(),
                'status' => 'pending',
            ]);
        }
    }
}
