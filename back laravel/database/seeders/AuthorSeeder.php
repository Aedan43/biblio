<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;

class AuthorSeeder extends Seeder
{
    public function run(): void
    {
        $authors = [
            ['name' => 'Victor Hugo',         'nationality' => 'Français',    'birth_date' => '1802-02-26'],
            ['name' => 'Albert Camus',         'nationality' => 'Français',    'birth_date' => '1913-11-07'],
            ['name' => 'Simone de Beauvoir',   'nationality' => 'Français',    'birth_date' => '1908-01-09'],
            ['name' => 'Jules Verne',          'nationality' => 'Français',    'birth_date' => '1828-02-08'],
            ['name' => 'Marcel Proust',        'nationality' => 'Français',    'birth_date' => '1871-07-10'],
            ['name' => 'Gustave Flaubert',     'nationality' => 'Français',    'birth_date' => '1821-12-12'],
            ['name' => 'Émile Zola',           'nationality' => 'Français',    'birth_date' => '1840-04-02'],
            ['name' => 'Molière',              'nationality' => 'Français',    'birth_date' => '1622-01-15'],
            ['name' => 'Jean-Paul Sartre',     'nationality' => 'Français',    'birth_date' => '1905-06-21'],
            ['name' => 'George Orwell',        'nationality' => 'Britannique', 'birth_date' => '1903-06-25'],
            ['name' => 'J.R.R. Tolkien',       'nationality' => 'Britannique', 'birth_date' => '1892-01-03'],
            ['name' => 'Agatha Christie',      'nationality' => 'Britannique', 'birth_date' => '1890-09-15'],
            ['name' => 'William Shakespeare',  'nationality' => 'Britannique', 'birth_date' => '1564-04-23'],
            ['name' => 'Franz Kafka',          'nationality' => 'Tchèque',     'birth_date' => '1883-07-03'],
            ['name' => 'Fyodor Dostoïevski',   'nationality' => 'Russe',       'birth_date' => '1821-11-11'],
            ['name' => 'Leo Tolstoï',          'nationality' => 'Russe',       'birth_date' => '1828-09-09'],
            ['name' => 'Gabriel García Márquez','nationality' => 'Colombien',   'birth_date' => '1927-03-06'],
            ['name' => 'Jorge Luis Borges',    'nationality' => 'Argentin',    'birth_date' => '1899-08-24'],
            ['name' => 'Haruki Murakami',      'nationality' => 'Japonais',    'birth_date' => '1949-01-12'],
            ['name' => 'Chinua Achebe',        'nationality' => 'Nigérian',    'birth_date' => '1930-11-16'],
        ];

        foreach ($authors as $author) {
            DB::table('authors')->insert(array_merge($author, [
                'bio'        => "Auteur reconnu de la littérature mondiale.",
                'created_at' => now(),
                'updated_at' => now(),
            ]));
        }
    }
}
