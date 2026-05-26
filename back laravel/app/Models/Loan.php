<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Loan extends Model
{
    protected $fillable = [
        'member_id', 'book_id', 'loan_date', 'due_date',
        'returned_date', 'status', 'fine_amount', 'fine_paid',
        'notes', 'issued_by',
    ];

    protected $casts = [
        'loan_date'     => 'date',
        'due_date'      => 'date',
        'returned_date' => 'date',
    ];

    public function member(): BelongsTo
    {
        return $this->belongsTo(Member::class);
    }

    public function book(): BelongsTo
    {
        return $this->belongsTo(Book::class);
    }

    public function issuedBy(): BelongsTo
    {
        return $this->belongsTo(User::class, 'issued_by');
    }

    public function isOverdue(): bool
    {
        return $this->status === 'active' && $this->due_date->isPast();
    }

    public function calculateFine(float $dailyRate = 100.0): float
    {
        if (! $this->isOverdue()) return 0;
        $days = $this->due_date->diffInDays(now());
        return $days * $dailyRate;
    }
}
