<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('foods', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->enum('type', ['recommended', 'avoid', 'neutral'])->default('neutral');
            $table->text('nutritional_values')->nullable(); // JSON: { "calories": 100, "protein": "10g" }
            $table->text('reason')->nullable(); // Why is it recommended or avoided?
            $table->text('alternatives')->nullable(); // JSON or text
            $table->boolean('is_halal')->default(true);
            $table->boolean('is_kosher')->default(true);
            $table->string('allergens')->nullable(); // e.g., "nuts,dairy"
            $table->string('image_url')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('foods');
    }
};
