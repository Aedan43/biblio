<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;

class CategorySeeder extends Seeder
{
    public function run(): void
    {
        $categories = [
            'Roman', 'Science-Fiction', 'Fantasy', 'Biographie',
            'Histoire', 'Sciences', 'Philosophie', 'Poésie',
            'Jeunesse', 'Policier', 'Développement personnel', 'Art',
        ];

        foreach ($categories as $category) {
            DB::table('categories')->insert([
                'name'        => $category,
                'slug'        => Str::slug($category),
                'description' => "Collection $category de la bibliothèque.",
                'created_at'  => now(),
                'updated_at'  => now(),
            ]);
        }
    }
}
