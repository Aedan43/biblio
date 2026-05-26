<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::create('members', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            $table->string('member_number')->unique();
            $table->string('phone')->nullable();
            $table->text('address')->nullable();
            $table->date('membership_start');
            $table->date('membership_end')->nullable();
            $table->enum('status', ['active', 'suspended', 'expired'])->default('active');
            $table->integer('max_loans')->default(3);
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('members');
    }
};
