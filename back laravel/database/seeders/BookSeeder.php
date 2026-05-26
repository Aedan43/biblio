<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;

class BookSeeder extends Seeder
{
    public function run(): void
    {
        $books = [
            // Victor Hugo (id=1)
            ['title' => 'Les Misérables', 'author_id' => 1, 'category_id' => 1, 'year' => 1862],
            ['title' => 'Notre-Dame de Paris', 'author_id' => 1, 'category_id' => 1, 'year' => 1831],
            ['title' => 'L\'Homme qui rit', 'author_id' => 1, 'category_id' => 1, 'year' => 1869],
            ['title' => 'Bug-Jargal', 'author_id' => 1, 'category_id' => 1, 'year' => 1826],
            ['title' => 'Les Contemplations', 'author_id' => 1, 'category_id' => 8, 'year' => 1856],
            // Albert Camus (id=2)
            ['title' => 'L\'Étranger', 'author_id' => 2, 'category_id' => 1, 'year' => 1942],
            ['title' => 'La Peste', 'author_id' => 2, 'category_id' => 1, 'year' => 1947],
            ['title' => 'Le Mythe de Sisyphe', 'author_id' => 2, 'category_id' => 7, 'year' => 1942],
            ['title' => 'La Chute', 'author_id' => 2, 'category_id' => 1, 'year' => 1956],
            ['title' => 'Caligula', 'author_id' => 2, 'category_id' => 1, 'year' => 1944],
            // Simone de Beauvoir (id=3)
            ['title' => 'Le Deuxième Sexe', 'author_id' => 3, 'category_id' => 7, 'year' => 1949],
            ['title' => 'Les Mandarins', 'author_id' => 3, 'category_id' => 1, 'year' => 1954],
            ['title' => 'Mémoires d\'une jeune fille rangée', 'author_id' => 3, 'category_id' => 4, 'year' => 1958],
            // Jules Verne (id=4)
            ['title' => 'Vingt mille lieues sous les mers', 'author_id' => 4, 'category_id' => 2, 'year' => 1870],
            ['title' => 'Le Tour du monde en quatre-vingts jours', 'author_id' => 4, 'category_id' => 2, 'year' => 1872],
            ['title' => 'De la Terre à la Lune', 'author_id' => 4, 'category_id' => 2, 'year' => 1865],
            ['title' => 'Voyage au centre de la Terre', 'author_id' => 4, 'category_id' => 2, 'year' => 1864],
            ['title' => 'L\'Île mystérieuse', 'author_id' => 4, 'category_id' => 2, 'year' => 1874],
            ['title' => 'Michel Strogoff', 'author_id' => 4, 'category_id' => 2, 'year' => 1876],
            // Marcel Proust (id=5)
            ['title' => 'Du côté de chez Swann', 'author_id' => 5, 'category_id' => 1, 'year' => 1913],
            ['title' => 'À l\'ombre des jeunes filles en fleurs', 'author_id' => 5, 'category_id' => 1, 'year' => 1919],
            ['title' => 'Le Côté de Guermantes', 'author_id' => 5, 'category_id' => 1, 'year' => 1920],
            // Gustave Flaubert (id=6)
            ['title' => 'Madame Bovary', 'author_id' => 6, 'category_id' => 1, 'year' => 1857],
            ['title' => 'L\'Éducation sentimentale', 'author_id' => 6, 'category_id' => 1, 'year' => 1869],
            ['title' => 'Salammbô', 'author_id' => 6, 'category_id' => 1, 'year' => 1862],
            // Émile Zola (id=7)
            ['title' => 'Germinal', 'author_id' => 7, 'category_id' => 1, 'year' => 1885],
            ['title' => 'Nana', 'author_id' => 7, 'category_id' => 1, 'year' => 1880],
            ['title' => 'L\'Assommoir', 'author_id' => 7, 'category_id' => 1, 'year' => 1877],
            ['title' => 'Au Bonheur des Dames', 'author_id' => 7, 'category_id' => 1, 'year' => 1883],
            ['title' => 'La Bête humaine', 'author_id' => 7, 'category_id' => 10, 'year' => 1890],
            // Molière (id=8)
            ['title' => 'Le Bourgeois gentilhomme', 'author_id' => 8, 'category_id' => 1, 'year' => 1670],
            ['title' => 'Tartuffe', 'author_id' => 8, 'category_id' => 1, 'year' => 1664],
            ['title' => 'L\'Avare', 'author_id' => 8, 'category_id' => 1, 'year' => 1668],
            // Jean-Paul Sartre (id=9)
            ['title' => 'La Nausée', 'author_id' => 9, 'category_id' => 1, 'year' => 1938],
            ['title' => 'L\'Être et le Néant', 'author_id' => 9, 'category_id' => 7, 'year' => 1943],
            ['title' => 'Huis clos', 'author_id' => 9, 'category_id' => 1, 'year' => 1944],
            // George Orwell (id=10)
            ['title' => '1984', 'author_id' => 10, 'category_id' => 2, 'year' => 1949],
            ['title' => 'La Ferme des animaux', 'author_id' => 10, 'category_id' => 1, 'year' => 1945],
            ['title' => 'Hommage à la Catalogne', 'author_id' => 10, 'category_id' => 4, 'year' => 1938],
            // J.R.R. Tolkien (id=11)
            ['title' => 'Le Seigneur des Anneaux - La Communauté de l\'Anneau', 'author_id' => 11, 'category_id' => 3, 'year' => 1954],
            ['title' => 'Le Seigneur des Anneaux - Les Deux Tours', 'author_id' => 11, 'category_id' => 3, 'year' => 1954],
            ['title' => 'Le Seigneur des Anneaux - Le Retour du Roi', 'author_id' => 11, 'category_id' => 3, 'year' => 1955],
            ['title' => 'Le Hobbit', 'author_id' => 11, 'category_id' => 3, 'year' => 1937],
            ['title' => 'Le Silmarillion', 'author_id' => 11, 'category_id' => 3, 'year' => 1977],
            // Agatha Christie (id=12)
            ['title' => 'Le Meurtre de Roger Ackroyd', 'author_id' => 12, 'category_id' => 10, 'year' => 1926],
            ['title' => 'Dix Petits Nègres', 'author_id' => 12, 'category_id' => 10, 'year' => 1939],
            ['title' => 'Mort sur le Nil', 'author_id' => 12, 'category_id' => 10, 'year' => 1937],
            ['title' => 'Le Crime de l\'Orient-Express', 'author_id' => 12, 'category_id' => 10, 'year' => 1934],
            // Shakespeare (id=13)
            ['title' => 'Hamlet', 'author_id' => 13, 'category_id' => 1, 'year' => 1603],
            ['title' => 'Roméo et Juliette', 'author_id' => 13, 'category_id' => 1, 'year' => 1597],
            ['title' => 'Macbeth', 'author_id' => 13, 'category_id' => 1, 'year' => 1606],
            // Kafka (id=14)
            ['title' => 'La Métamorphose', 'author_id' => 14, 'category_id' => 1, 'year' => 1915],
            ['title' => 'Le Procès', 'author_id' => 14, 'category_id' => 1, 'year' => 1925],
            ['title' => 'Le Château', 'author_id' => 14, 'category_id' => 1, 'year' => 1926],
            // Dostoïevski (id=15)
            ['title' => 'Crime et Châtiment', 'author_id' => 15, 'category_id' => 1, 'year' => 1866],
            ['title' => 'L\'Idiot', 'author_id' => 15, 'category_id' => 1, 'year' => 1869],
            ['title' => 'Les Frères Karamazov', 'author_id' => 15, 'category_id' => 1, 'year' => 1880],
            ['title' => 'Les Démons', 'author_id' => 15, 'category_id' => 1, 'year' => 1872],
            // Tolstoï (id=16)
            ['title' => 'Guerre et Paix', 'author_id' => 16, 'category_id' => 1, 'year' => 1869],
            ['title' => 'Anna Karénine', 'author_id' => 16, 'category_id' => 1, 'year' => 1878],
            ['title' => 'La Mort d\'Ivan Ilitch', 'author_id' => 16, 'category_id' => 1, 'year' => 1886],
            // García Márquez (id=17)
            ['title' => 'Cent Ans de Solitude', 'author_id' => 17, 'category_id' => 3, 'year' => 1967],
            ['title' => 'L\'Amour aux temps du choléra', 'author_id' => 17, 'category_id' => 1, 'year' => 1985],
            ['title' => 'Chronique d\'une mort annoncée', 'author_id' => 17, 'category_id' => 10, 'year' => 1981],
            // Borges (id=18)
            ['title' => 'Fictions', 'author_id' => 18, 'category_id' => 1, 'year' => 1944],
            ['title' => 'L\'Aleph', 'author_id' => 18, 'category_id' => 1, 'year' => 1949],
            ['title' => 'Labyrinths', 'author_id' => 18, 'category_id' => 1, 'year' => 1962],
            // Murakami (id=19)
            ['title' => 'Norwegian Wood', 'author_id' => 19, 'category_id' => 1, 'year' => 1987],
            ['title' => 'Kafka sur le rivage', 'author_id' => 19, 'category_id' => 1, 'year' => 2002],
            ['title' => 'La Fin des temps', 'author_id' => 19, 'category_id' => 2, 'year' => 1985],
            ['title' => '1Q84', 'author_id' => 19, 'category_id' => 2, 'year' => 2009],
            // Achebe (id=20)
            ['title' => 'Le Monde s\'effondre', 'author_id' => 20, 'category_id' => 1, 'year' => 1958],
            ['title' => 'Le Malaise', 'author_id' => 20, 'category_id' => 1, 'year' => 1960],
            ['title' => 'La Flèche de Dieu', 'author_id' => 20, 'category_id' => 1, 'year' => 1964],
            // Livres supplémentaires divers
            ['title' => 'Le Petit Prince', 'author_id' => 1, 'category_id' => 9, 'year' => 1943],
            ['title' => 'Candide', 'author_id' => 2, 'category_id' => 7, 'year' => 1759],
            ['title' => 'Les Fleurs du mal', 'author_id' => 3, 'category_id' => 8, 'year' => 1857],
            ['title' => 'L\'Art de la guerre', 'author_id' => 4, 'category_id' => 5, 'year' => 500],
            ['title' => 'Sapiens', 'author_id' => 5, 'category_id' => 5, 'year' => 2011],
            ['title' => 'Une brève histoire du temps', 'author_id' => 6, 'category_id' => 6, 'year' => 1988],
            ['title' => 'Le Cosmos', 'author_id' => 7, 'category_id' => 6, 'year' => 1980],
            ['title' => 'Think and Grow Rich', 'author_id' => 8, 'category_id' => 11, 'year' => 1937],
            ['title' => 'Les 7 habitudes des gens efficaces', 'author_id' => 9, 'category_id' => 11, 'year' => 1989],
            ['title' => 'Harry Potter à l\'école des sorciers', 'author_id' => 10, 'category_id' => 9, 'year' => 1997],
            ['title' => 'Harry Potter et la chambre des secrets', 'author_id' => 10, 'category_id' => 9, 'year' => 1998],
            ['title' => 'Harry Potter et le prisonnier d\'Azkaban', 'author_id' => 10, 'category_id' => 9, 'year' => 1999],
            ['title' => 'Dune', 'author_id' => 11, 'category_id' => 2, 'year' => 1965],
            ['title' => 'Fondation', 'author_id' => 12, 'category_id' => 2, 'year' => 1951],
            ['title' => 'Le Guide du voyageur galactique', 'author_id' => 13, 'category_id' => 2, 'year' => 1979],
            ['title' => 'Neuromancien', 'author_id' => 14, 'category_id' => 2, 'year' => 1984],
            ['title' => 'Solaris', 'author_id' => 15, 'category_id' => 2, 'year' => 1961],
            ['title' => 'Le Nom de la Rose', 'author_id' => 16, 'category_id' => 10, 'year' => 1980],
            ['title' => 'Da Vinci Code', 'author_id' => 17, 'category_id' => 10, 'year' => 2003],
            ['title' => 'Inferno', 'author_id' => 18, 'category_id' => 10, 'year' => 2013],
            ['title' => 'L\'Alchimiste', 'author_id' => 19, 'category_id' => 11, 'year' => 1988],
            ['title' => 'Demian', 'author_id' => 20, 'category_id' => 1, 'year' => 1919],
        ];

        foreach ($books as $book) {
            $copies = rand(1, 5);
            DB::table('books')->insert([
                'title'            => $book['title'],
                'author_id'        => $book['author_id'],
                'category_id'      => $book['category_id'],
                'published_year'   => $book['year'],
                'total_copies'     => $copies,
                'available_copies' => $copies,
                'description'      => "Un ouvrage incontournable de la littérature mondiale.",
                'created_at'       => now(),
                'updated_at'       => now(),
            ]);
        }
    }
}
