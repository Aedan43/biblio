<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;

class MemberSeeder extends Seeder
{
    public function run(): void
    {
        // Les users membres commencent à l'id 2 (id 1 = admin)
        $userIds = DB::table('users')->where('role', 'membre')->pluck('id');

        foreach ($userIds as $i => $userId) {
            $memberNumber = 'MBR-' . str_pad($i + 1, 4, '0', STR_PAD_LEFT);
            DB::table('members')->insert([
                'user_id'          => $userId,
                'member_number'    => $memberNumber,
                'phone'            => '+261 3' . rand(2, 4) . ' ' . rand(100, 999) . ' ' . rand(100, 999),
                'address'          => 'Antananarivo, Madagascar',
                'membership_start' => now()->subMonths(rand(1, 12)),
                'membership_end'   => now()->addYear(),
                'status'           => 'active',
                'max_loans'        => 3,
                'created_at'       => now(),
                'updated_at'       => now(),
            ]);
        }
    }
}
