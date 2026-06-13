<?php

namespace App\Console\Commands;

use App\Models\Loan;
use Illuminate\Console\Command;
use Illuminate\Support\Facades\Log;

class SendLoanReminders extends Command
{
    /**
     * The name and signature of the console command.
     * @var string
     */
    protected $signature = 'app:send-loan-reminders';

    /**
     * The console command description.
     * @var string
     */
    protected $description = 'Envoie des rappels de retour de livre J-1 avant la date d échéance';

    /**
     * Execute the console command.
     */
    public function handle()
    {
        // On cherche les prêts qui expirent demain (Prêt de 14 jours, donc fait il y a 13 jours)
        $reminderDate = now()->subDays(13)->toDateString();

        $loans = Loan::with(['book', 'member.user'])
            ->where('status', 'active')
            ->where('loan_date', $reminderDate)
            ->get();

        $this->info("Envoi de " . $loans->count() . " rappels...");

        foreach ($loans as $loan) {
            $userName = $loan->member->user->name;
            $bookTitle = $loan->book->title;

            // Logique de simulation d'envoi FCM (Firebase Cloud Messaging)
            Log::info("Notification envoyée à $userName : Rappel pour le livre '$bookTitle' à rendre demain.");

            // Dans un cas réel, on appellerait un service FCM ici :
            // $this->sendFCMNotification($loan->member->user->fcm_token, "Rappel MyBiblio", "N'oubliez pas de rendre '$bookTitle' demain !");
        }

        $this->info("Rappels envoyés avec succès.");
    }
}
