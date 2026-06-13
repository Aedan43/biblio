<?php

namespace Database\Factories;

use App\Models\Loan;
use App\Models\Member;
use App\Models\Book;
use Illuminate\Database\Eloquent\Factories\Factory;

class LoanFactory extends Factory
{
    protected $model = Loan::class;

    public function definition()
    {
        return [
            'book_id' => Book::factory(),
            'member_id' => Member::factory(),
            'loan_date' => $this->faker->dateTimeBetween('-30 days', 'now')->format('Y-m-d'),
            'return_date' => null,
            'status' => 'active',
            'late_fee' => 0,
        ];
    }
}
