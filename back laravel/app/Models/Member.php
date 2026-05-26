<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Member extends Model
{
    protected $fillable = [
        'user_id', 'member_number', 'phone', 'address',
        'membership_start', 'membership_end', 'status', 'max_loans',
    ];

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function loans(): HasMany
    {
        return $this->hasMany(Loan::class);
    }

    public function reservations(): HasMany
    {
        return $this->hasMany(Reservation::class);
    }

    public function activeLoansCount(): int
    {
        return $this->loans()->where('status', 'active')->count();
    }

    public function canBorrow(): bool
    {
        return $this->status === 'active' && $this->activeLoansCount() < $this->max_loans;
    }
}
