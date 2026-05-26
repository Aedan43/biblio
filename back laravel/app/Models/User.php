<?php

namespace App\Models;

use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Laravel\Sanctum\HasApiTokens;
use Illuminate\Database\Eloquent\Relations\HasOne;

class User extends Authenticatable
{
    use HasApiTokens, Notifiable;

    protected $fillable = ['name', 'email', 'password', 'role'];

    protected $hidden = ['password', 'remember_token'];

    protected $casts = [
        'email_verified_at' => 'datetime',
        'password'          => 'hashed',
    ];

    public function member(): HasOne
    {
        return $this->hasOne(Member::class);
    }

    public function isBibliothecaire(): bool
    {
        return $this->role === 'bibliothecaire';
    }

    public function isMembre(): bool
    {
        return $this->role === 'membre';
    }
}
