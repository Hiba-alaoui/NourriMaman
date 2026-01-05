<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Models\Meal;
use Illuminate\Http\Request;

class MealController extends Controller
{
    public function store(Request $request)
    {
        $request->validate([
            'foods' => 'required|array|min:1',
            'foods.*.food_id' => 'required|exists:foods,id',
            'foods.*.quantity_grams' => 'required|integer|min:1',
            'meal_type' => 'nullable|string|in:breakfast,lunch,dinner,snack',
            'notes' => 'nullable|string',
            'eaten_at' => 'required|date',
        ]);

        // Create the meal
        $meal = $request->user()->meals()->create([
            'meal_type' => $request->meal_type ?? 'lunch',
            'notes' => $request->notes,
            'eaten_at' => $request->eaten_at,
        ]);

        // Attach foods with quantities
        foreach ($request->foods as $foodData) {
            $meal->foods()->attach($foodData['food_id'], [
                'quantity_grams' => $foodData['quantity_grams']
            ]);
        }

        $meal->load('foods');

        return response()->json([
            'message' => 'Meal added successfully', 
            'data' => [$meal]
        ], 201);
    }

    public function history(Request $request)
    {
        $meals = $request->user()->meals()
            ->with('foods')
            ->orderBy('created_at', 'desc')
            ->get();

        return response()->json(['data' => $meals]);
    }
}
