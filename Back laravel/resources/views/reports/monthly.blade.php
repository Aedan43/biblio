<!DOCTYPE html>
<html>
<head>
    <title>Rapport Mensuel MyBiblio</title>
    <style>
        body { font-family: sans-serif; padding: 20px; }
        h1 { color: #004D73; text-align: center; }
        .stats-container { display: flex; justify-content: space-around; margin: 30px 0; }
        .stat-box { border: 1px solid #ddd; padding: 15px; border-radius: 8px; text-align: center; width: 22%; }
        .stat-box h3 { margin: 0; color: #666; font-size: 14px; }
        .stat-box p { font-size: 24px; font-weight: bold; margin: 10px 0 0 0; color: #004D73; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #f8f9fa; color: #333; }
        .overdue { color: #C94C4C; font-weight: bold; }
    </style>
</head>
<body>
    <h1>Rapport Mensuel MyBiblio - {{ now()->format('F Y') }}</h1>

    <div class="stats-container">
        <div class="stat-box">
            <h3>Nouveaux Livres</h3>
            <p>{{ $stats['new_books'] }}</p>
        </div>
        <div class="stat-box">
            <h3>Emprunts Totaux</h3>
            <p>{{ $stats['total_loans'] }}</p>
        </div>
        <div class="stat-box">
            <h3>Retards Actuels</h3>
            <p>{{ $stats['overdue_count'] }}</p>
        </div>
        <div class="stat-box">
            <h3>Amendes Collectées</h3>
            <p>{{ number_format($stats['fines_total'], 2) }} €</p>
        </div>
    </div>

    <h2>Détails des Emprunts Récents</h2>
    <table>
        <thead>
            <tr>
                <th>Livre</th>
                <th>Membre</th>
                <th>Date Prêt</th>
                <th>Statut</th>
            </tr>
        </thead>
        <tbody>
            @foreach($recent_loans as $loan)
            <tr>
                <td>{{ $loan->book->title }}</td>
                <td>{{ $loan->member->user->name }}</td>
                <td>{{ $loan->loan_date }}</td>
                <td class="{{ $loan->status == 'overdue' ? 'overdue' : '' }}">
                    {{ ucfirst($loan->status) }}
                </td>
            </tr>
            @endforeach
        </tbody>
    </table>

    <div style="margin-top: 50px; font-size: 12px; color: #999; text-align: center;">
        Généré automatiquement par le Système MyBiblio le {{ now()->format('d/m/Y H:i') }}
    </div>
</body>
</html>
