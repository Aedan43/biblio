<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard Bibliothécaire</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-100 min-h-screen">
    <nav class="bg-[#004D73] text-white shadow-lg">
        <div class="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
            <h1 class="text-2xl font-bold flex items-center">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
                </svg>
                Bibliothèque Admin
            </h1>
            <div class="flex items-center space-x-4">
                <span>Admin Bibliothécaire</span>
                <a href="/web-logout" class="bg-white text-[#004D73] px-4 py-2 rounded-lg font-bold hover:bg-gray-200 text-sm">Déconnexion</a>
            </div>
        </div>
    </nav>

    <main class="max-w-7xl mx-auto px-4 py-10">
        <!-- Stats -->
        <div class="grid grid-cols-1 md:grid-cols-4 gap-6 mb-10">
            <div class="bg-white p-6 rounded-xl shadow-md border-l-4 border-[#004D73]">
                <p class="text-gray-500 text-sm font-bold uppercase">Total Livres</p>
                <p class="text-3xl font-black">{{ $stats['books_count'] }}</p>
            </div>
            <div class="bg-white p-6 rounded-xl shadow-md border-l-4 border-yellow-500">
                <p class="text-gray-500 text-sm font-bold uppercase">Prêts Actifs</p>
                <p class="text-3xl font-black">{{ $stats['active_loans'] }}</p>
            </div>
            <div class="bg-white p-6 rounded-xl shadow-md border-l-4 border-green-500">
                <p class="text-gray-500 text-sm font-bold uppercase">Membres</p>
                <p class="text-3xl font-black">{{ $stats['users_count'] }}</p>
            </div>
            <div class="bg-white p-6 rounded-xl shadow-md border-l-4 border-red-500">
                <p class="text-gray-500 text-sm font-bold uppercase">En Retard</p>
                <p class="text-3xl font-black">{{ $stats['overdue_loans'] }}</p>
            </div>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
            <!-- Table des prêts récents -->
            <div class="lg:col-span-2 bg-white rounded-xl shadow-md overflow-hidden">
                <div class="p-6 bg-gray-50 border-b border-gray-100">
                    <h3 class="text-lg font-bold text-gray-800">Derniers Emprunts</h3>
                </div>
                <div class="overflow-x-auto">
                    <table class="w-full text-left">
                        <thead class="bg-gray-50 text-gray-400 text-xs uppercase font-medium">
                            <tr>
                                <th class="px-6 py-3">Livre</th>
                                <th class="px-6 py-3">Membre</th>
                                <th class="px-6 py-3">Date</th>
                                <th class="px-6 py-3">Statut</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100">
                            @forelse($recent_loans as $loan)
                            <tr class="hover:bg-gray-50 transition-colors">
                                <td class="px-6 py-4 font-medium text-gray-900">{{ $loan->book->title }}</td>
                                <td class="px-6 py-4 text-gray-600">{{ $loan->member->user->name }}</td>
                                <td class="px-6 py-4 text-gray-600">{{ $loan->loan_date }}</td>
                                <td class="px-6 py-4">
                                    <span class="px-2 py-1 rounded text-xs font-bold {{ $loan->status == 'active' ? 'bg-yellow-100 text-yellow-700' : 'bg-green-100 text-green-700' }}">
                                        {{ strtoupper($loan->status) }}
                                    </span>
                                </td>
                            </tr>
                            @empty
                            <tr>
                                <td colspan="4" class="px-6 py-10 text-center text-gray-400 italic">
                                    Aucun emprunt enregistré pour le moment.
                                </td>
                            </tr>
                            @endforelse
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Actions Rapides -->
            <div class="bg-white rounded-xl shadow-md p-6">
                <h3 class="text-lg font-bold text-gray-800 mb-6">Actions Rapides</h3>
                <div class="space-y-4">
                    <a href="/import" class="block w-full text-center bg-[#004D73] text-white py-3 rounded-lg font-bold hover:bg-[#003a5a] transition-colors">
                        + Ajouter un Livre (Import)
                    </a>
                    <a href="/members" class="block w-full text-center border-2 border-[#004D73] text-[#004D73] py-3 rounded-lg font-bold hover:bg-[#004D73] hover:text-white transition-colors">
                        Gérer les Membres
                    </a>
                    <a href="/report" target="_blank" class="block w-full text-center bg-gray-100 text-gray-700 py-3 rounded-lg font-bold hover:bg-gray-200 transition-colors">
                        Rapports de Retard (PDF)
                    </a>
                </div>
            </div>
        </div>
    </main>
</body>
</html>
