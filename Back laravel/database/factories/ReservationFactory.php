<?php

namespace Database\Factories;

use App\Models\Reservation;
use App\Models\Member;
use App\Models\Book;
use Illuminate\Database\Eloquent\Factories\Factory;

class ReservationFactory extends Factory
{
    protected $model = Reservation::class;

    public function definition()
    {
        return [
            'book_id' => Book::factory(),
            'member_id' => Member::factory(),
            'reservation_date' => $this->faker->dateTimeBetween('-10 days', 'now')->format('Y-m-d'),
            'status' => 'pending',
        ];
    }
}
