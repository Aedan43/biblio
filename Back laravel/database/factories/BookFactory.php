<?php

namespace Database\Factories;

use App\Models\Book;
use Illuminate\Database\Eloquent\Factories\Factory;

class BookFactory extends Factory
{
    protected $model = Book::class;

    public function definition()
    {
        return [
            'title' => $this->faker->sentence(3),
            'cover' => 'https://picsum.photos/400/600',
            'isbn' => $this->faker->isbn13(),
            'year' => $this->faker->numberBetween(1900, (int) date('Y')),
            'pages' => $this->faker->numberBetween(50, 1000),
            'summary' => $this->faker->paragraph(5),
            'available' => $this->faker->boolean(80),
            'author_id' => null,
            'category_id' => null,
        ];
    }
}
