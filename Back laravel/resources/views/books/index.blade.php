<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion du Catalogue - MyBiblio</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-100 min-h-screen">
    <nav class="bg-[#004D73] text-white shadow-lg">
        <div class="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
            <h1 class="text-2xl font-bold flex items-center">
                <a href="/dashboard" class="flex items-center">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
                    </svg>
                    MyBiblio Catalogue
                </a>
            </h1>
        </div>
    </nav>

    <main class="max-w-7xl mx-auto px-4 py-10">
        <div class="flex justify-between items-center mb-8">
            <h2 class="text-3xl font-bold text-gray-800">Catalogue des Livres</h2>
            <div class="space-x-2">
                <a href="/import" class="bg-green-600 text-white px-4 py-2 rounded-lg font-bold hover:bg-green-700">+ Importer</a>
            </div>
        </div>

        <div class="bg-white rounded-xl shadow-md overflow-hidden">
            <table class="w-full text-left">
                <thead class="bg-gray-50 text-gray-400 text-xs uppercase font-medium">
                    <tr>
                        <th class="px-6 py-3">Titre</th>
                        <th class="px-6 py-3">Auteur</th>
                        <th class="px-6 py-3">Catégorie</th>
                        <th class="px-6 py-3">Disponibilité</th>
                        <th class="px-6 py-3">Année</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-gray-100">
                    @foreach($books as $book)
                    <tr class="hover:bg-gray-50 transition-colors">
                        <td class="px-6 py-4">
                            <div class="flex items-center">
                                @if($book->cover)
                                    <img class="h-10 w-8 object-cover rounded mr-3" src="{{ $book->cover }}" alt="">
                                @else
                                    <div class="h-10 w-8 bg-gray-200 rounded mr-3"></div>
                                @endif
                                <div class="font-medium text-gray-900">{{ $book->title }}</div>
                            </div>
                        </td>
                        <td class="px-6 py-4 text-gray-600">{{ $book->author->name ?? 'Inconnu' }}</td>
                        <td class="px-6 py-4 text-gray-600">{{ $book->category->name ?? 'N/A' }}</td>
                        <td class="px-6 py-4">
                            @if($book->available)
                                <span class="px-2 py-1 rounded-full text-xs font-bold bg-green-100 text-green-700">Disponible</span>
                            @else
                                <span class="px-2 py-1 rounded-full text-xs font-bold bg-red-100 text-red-700">Emprunté</span>
                            @endif
                        </td>
                        <td class="px-6 py-4 text-gray-600">{{ $book->year }}</td>
                    </tr>
                    @endforeach
                </tbody>
            </table>
        </div>
        <div class="mt-6">
            {{ $books->links() }}
        </div>
    </main>
</body>
</html>
