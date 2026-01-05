<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Food extends Model
{
    use HasFactory;

    protected $table = 'foods'; // Explicitly set table name

    protected $fillable = [
        'name',
        'category',
        'type',
        'nutritional_values',
        'reason',
        'alternatives',
        'is_halal',
        'allergens',
        'image_data',
    ];

    protected $casts = [
        'nutritional_values' => 'array',
        'is_halal' => 'boolean',
    ];
}
