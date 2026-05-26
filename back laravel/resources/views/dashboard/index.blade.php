<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard — Bibliothèque</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }

        body {
            font-family: 'Segoe UI', sans-serif;
            background: #f4f6f9;
            color: #333;
        }

        /* Sidebar */
        .sidebar {
            position: fixed;
            top: 0; left: 0;
            width: 240px; height: 100vh;
            background: #1a2340;
            color: #fff;
            display: flex;
            flex-direction: column;
            padding: 1.5rem 1rem;
        }
        .sidebar-logo {
            font-size: 1.3rem;
            font-weight: 700;
            color: #7ecac3;
            margin-bottom: 2rem;
            padding: 0 0.5rem;
        }
        .sidebar-logo span { color: #fff; }
        .nav-link {
            display: flex;
            align-items: center;
            gap: 0.75rem;
            padding: 0.75rem 0.75rem;
            border-radius: 8px;
            color: #bbc5d6;
            text-decoration: none;
            font-size: 0.9rem;
            margin-bottom: 0.25rem;
            transition: background 0.2s, color 0.2s;
        }
        .nav-link:hover, .nav-link.active {
            background: #2d3b5e;
            color: #fff;
        }
        .nav-link .icon { font-size: 1.1rem; width: 20px; text-align: center; }

        /* Main */
        .main {
            margin-left: 240px;
            padding: 2rem;
        }
        .topbar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 2rem;
        }
        .topbar h1 { font-size: 1.5rem; color: #1a2340; }
        .topbar .user-badge {
            background: #1a2340;
            color: #7ecac3;
            padding: 0.4rem 1rem;
            border-radius: 20px;
            font-size: 0.85rem;
        }

        /* Stats cards */
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 1.25rem;
            margin-bottom: 2rem;
        }
        .stat-card {
            background: #fff;
            border-radius: 12px;
            padding: 1.25rem;
            display: flex;
            align-items: center;
            gap: 1rem;
            box-shadow: 0 2px 8px rgba(0,0,0,.06);
        }
        .stat-icon {
            width: 52px; height: 52px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.5rem;
            flex-shrink: 0;
        }
        .stat-icon.green  { background: #e6f7f5; }
        .stat-icon.blue   { background: #e8f0fe; }
        .stat-icon.orange { background: #fff3e0; }
        .stat-icon.red    { background: #fdecea; }
        .stat-value { font-size: 1.8rem; font-weight: 700; color: #1a2340; }
        .stat-label { font-size: 0.8rem; color: #8692a6; }

        /* Tables */
        .section {
            background: #fff;
            border-radius: 12px;
            padding: 1.5rem;
            box-shadow: 0 2px 8px rgba(0,0,0,.06);
            margin-bottom: 1.5rem;
        }
        .section-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 1.25rem;
        }
        .section-header h2 { font-size: 1rem; color: #1a2340; }
        .btn {
            display: inline-block;
            padding: 0.45rem 1rem;
            border-radius: 8px;
            font-size: 0.8rem;
            font-weight: 600;
            text-decoration: none;
            cursor: pointer;
            border: none;
        }
        .btn-primary { background: #1a2340; color: #fff; }
        .btn-sm.btn-outline { background: transparent; border: 1px solid #dde2ec; color: #555; }

        table { width: 100%; border-collapse: collapse; font-size: 0.875rem; }
        th { text-align: left; padding: 0.5rem 0.75rem; color: #8692a6; font-weight: 600; font-size: 0.75rem; text-transform: uppercase; border-bottom: 1px solid #f0f2f7; }
        td { padding: 0.75rem; border-bottom: 1px solid #f7f8fb; color: #444; vertical-align: middle; }
        tr:last-child td { border-bottom: none; }

        .badge {
            display: inline-block;
            padding: 0.2rem 0.6rem;
            border-radius: 20px;
            font-size: 0.7rem;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: .5px;
        }
        .badge-active   { background: #e6f7f5; color: #00897b; }
        .badge-overdue  { background: #fdecea; color: #e53935; }
        .badge-returned { background: #e8f0fe; color: #1a73e8; }
        .badge-pending  { background: #fff3e0; color: #f57c00; }

        /* Search bar */
        .search-bar {
            display: flex;
            gap: 0.75rem;
            margin-bottom: 1.5rem;
        }
        .search-bar input, .search-bar select {
            padding: 0.5rem 0.9rem;
            border: 1px solid #dde2ec;
            border-radius: 8px;
            font-size: 0.875rem;
            color: #333;
            background: #fff;
            outline: none;
        }
        .search-bar input { flex: 1; }
        .search-bar input:focus { border-color: #7ecac3; }
    </style>
</head>
<body>

{{-- Sidebar --}}
<nav class="sidebar">
    <div class="sidebar-logo">📚 <span>Biblio</span>Thèque</div>

    <a href="{{ route('dashboard') }}" class="nav-link active">
        <span class="icon">🏠</span> Tableau de bord
    </a>
    <a href="{{ route('books.index') }}" class="nav-link">
        <span class="icon">📖</span> Livres
    </a>
    <a href="{{ route('members.index') }}" class="nav-link">
        <span class="icon">👥</span> Membres
    </a>
    <a href="{{ route('loans.index') }}" class="nav-link">
        <span class="icon">🔄</span> Prêts
    </a>
    <a href="{{ route('reservations.index') }}" class="nav-link">
        <span class="icon">📌</span> Réservations
    </a>

    <div style="margin-top:auto; padding-top:1rem; border-top:1px solid #2d3b5e;">
        <form method="POST" action="{{ route('logout') }}">
            @csrf
            <button type="submit" class="nav-link" style="width:100%; background:none; border:none; cursor:pointer; text-align:left;">
                <span class="icon">🚪</span> Déconnexion
            </button>
        </form>
    </div>
</nav>

{{-- Main --}}
<main class="main">
    <div class="topbar">
        <h1>Tableau de bord</h1>
        <div class="user-badge">🧑‍💼 {{ auth()->user()->name }}</div>
    </div>

    {{-- Stats --}}
    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-icon green">📚</div>
            <div>
                <div class="stat-value">{{ $totalBooks }}</div>
                <div class="stat-label">Livres total</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon blue">👥</div>
            <div>
                <div class="stat-value">{{ $totalMembers }}</div>
                <div class="stat-label">Membres actifs</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon orange">🔄</div>
            <div>
                <div class="stat-value">{{ $activeLoans }}</div>
                <div class="stat-label">Prêts en cours</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon red">⚠️</div>
            <div>
                <div class="stat-value">{{ $overdueLoans }}</div>
                <div class="stat-label">Prêts en retard</div>
            </div>
        </div>
    </div>

    {{-- Prêts récents --}}
    <div class="section">
        <div class="section-header">
            <h2>Prêts récents</h2>
            <a href="{{ route('loans.index') }}" class="btn btn-sm btn-outline">Voir tout</a>
        </div>
        <table>
            <thead>
                <tr>
                    <th>Membre</th>
                    <th>Livre</th>
                    <th>Date prêt</th>
                    <th>Date retour</th>
                    <th>Statut</th>
                </tr>
            </thead>
            <tbody>
                @forelse($recentLoans as $loan)
                <tr>
                    <td>{{ $loan->member->user->name }}</td>
                    <td>{{ $loan->book->title }}</td>
                    <td>{{ $loan->loan_date->format('d/m/Y') }}</td>
                    <td>{{ $loan->due_date->format('d/m/Y') }}</td>
                    <td>
                        @if($loan->isOverdue())
                            <span class="badge badge-overdue">En retard</span>
                        @elseif($loan->status === 'active')
                            <span class="badge badge-active">Actif</span>
                        @else
                            <span class="badge badge-returned">Retourné</span>
                        @endif
                    </td>
                </tr>
                @empty
                <tr><td colspan="5" style="text-align:center; color:#aaa;">Aucun prêt pour l'instant.</td></tr>
                @endforelse
            </tbody>
        </table>
    </div>

    {{-- Réservations en attente --}}
    <div class="section">
        <div class="section-header">
            <h2>Réservations en attente</h2>
            <a href="{{ route('reservations.index') }}" class="btn btn-sm btn-outline">Voir tout</a>
        </div>
        <table>
            <thead>
                <tr>
                    <th>Membre</th>
                    <th>Livre</th>
                    <th>Date réservation</th>
                    <th>Expiration</th>
                    <th>Statut</th>
                </tr>
            </thead>
            <tbody>
                @forelse($pendingReservations as $res)
                <tr>
                    <td>{{ $res->member->user->name }}</td>
                    <td>{{ $res->book->title }}</td>
                    <td>{{ $res->reserved_date->format('d/m/Y') }}</td>
                    <td>{{ $res->expiry_date->format('d/m/Y') }}</td>
                    <td><span class="badge badge-pending">En attente</span></td>
                </tr>
                @empty
                <tr><td colspan="5" style="text-align:center; color:#aaa;">Aucune réservation en attente.</td></tr>
                @endforelse
            </tbody>
        </table>
    </div>
</main>

</body>
</html>
