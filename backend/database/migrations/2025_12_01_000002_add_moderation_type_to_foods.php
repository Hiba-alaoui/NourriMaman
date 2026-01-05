<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
use Illuminate\Support\Facades\DB;

return new class extends Migration
{
    public function up(): void
    {
        // Modifier l'ENUM pour ajouter 'moderation'
        DB::statement("ALTER TABLE foods MODIFY COLUMN type ENUM('recommended', 'avoid', 'neutral', 'moderation') DEFAULT 'neutral'");
    }

    public function down(): void
    {
        // Retour à l'ancien ENUM
        DB::statement("ALTER TABLE foods MODIFY COLUMN type ENUM('recommended', 'avoid', 'neutral') DEFAULT 'neutral'");
    }
};
