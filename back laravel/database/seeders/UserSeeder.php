<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

class UserSeeder extends Seeder
{
    public function run(): void
    {
        // Bibliothécaire admin
        DB::table('users')->insert([
            'name'       => 'Admin Bibliothécaire',
            'email'      => 'admin@bibliotheque.mg',
            'password'   => Hash::make('password'),
            'role'       => 'bibliothecaire',
            'created_at' => now(),
            'updated_at' => now(),
        ]);

        // 20 membres
        $membres = [
            'Rakoto Jean', 'Rasoa Marie', 'Randria Paul', 'Rakotondrabe Hery',
            'Rabearivelo Lala', 'Randrianasolo Fidy', 'Ramaroson Clara', 'Andriantsoa Mamy',
            'Razafimahaleo Zo', 'Rakotoarisoa Tiana', 'Rasolofonirina Nivo', 'Rakotomanga Aina',
            'Ratsimbazafy Dina', 'Andriamahefazafy Lova', 'Razanamparany Soa', 'Rakotovao Haja',
            'Raharinoro Vonjy', 'Andrianjafy Tojo', 'Rakotomalala Rina', 'Ramiandrisoa Ny',
        ];

        foreach ($membres as $i => $name) {
            $email = strtolower(str_replace(' ', '.', iconv('UTF-8', 'ASCII//TRANSLIT', $name))) . "@mail.mg";
            DB::table('users')->insert([
                'name'       => $name,
                'email'      => $email,
                'password'   => Hash::make('password'),
                'role'       => 'membre',
                'created_at' => now(),
                'updated_at' => now(),
            ]);
        }
    }
}
