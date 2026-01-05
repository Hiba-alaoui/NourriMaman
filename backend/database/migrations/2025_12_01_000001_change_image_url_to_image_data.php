<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('foods', function (Blueprint $table) {
            // Ajouter la nouvelle colonne image_data
            $table->longText('image_data')->nullable()->after('allergens');
        });
        
        // Supprimer l'ancienne colonne image_url
        Schema::table('foods', function (Blueprint $table) {
            $table->dropColumn('image_url');
        });
    }

    public function down(): void
    {
        Schema::table('foods', function (Blueprint $table) {
            // Recréer image_url
            $table->string('image_url')->nullable()->after('allergens');
        });
        
        Schema::table('foods', function (Blueprint $table) {
            // Supprimer image_data
            $table->dropColumn('image_data');
        });
    }
};
