<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Models\Food;
use Illuminate\Http\Request;

class FoodController extends Controller
{
    public function index(Request $request)
    {
        $query = Food::query();
        $user = $request->user();

        // 1. Basic Filters (from query params)
        if ($request->has('type')) {
            $query->where('type', $request->type);
        }

        // 2. Smart Filtering based on User Profile
        if ($user) {
            $preferences = $user->preferences ?? [];
            $allergies = $user->allergies ?? [];

            // Filter by Preferences
            if (in_array('Végétarien', $preferences)) {
                $query->whereNotIn('category', ['meat', 'fish']);
            }
            if (in_array('Végétalien', $preferences)) {
                $query->whereNotIn('category', ['meat', 'fish', 'dairy', 'eggs']);
            }
            if (in_array('Halal', $preferences)) {
                $query->where('is_halal', true);
            }
            // Bio preference is usually a sorting preference or specific flag, 
            // but for now we don't filter out non-bio unless we have a is_organic flag.
            // We'll leave Bio as a "soft" preference for now.

            // Filter by Allergies
            if (!empty($allergies)) {
                // Map French allergy names to database values/categories
                $allergyMap = [
                    'Gluten' => 'gluten', // Assuming 'gluten' is in allergens column
                    'Produits laitiers' => 'dairy',
                    'Fruits à coque' => 'nuts',
                    'Poisson' => 'fish',
                    'Œufs' => 'eggs',
                    'Soja' => 'soy',
                    'Sans gluten' => 'gluten', // From preferences
                    'Sans lactose' => 'dairy', // From preferences
                ];

                foreach ($allergies as $allergy) {
                    if (isset($allergyMap[$allergy])) {
                        $allergenKey = $allergyMap[$allergy];
                        // Exclude foods that have this allergen listed in 'allergens' column
                        // OR if the category matches the allergy (e.g. category 'dairy' for dairy allergy)
                        $query->where(function($q) use ($allergenKey) {
                            $q->where('allergens', 'not like', "%{$allergenKey}%")
                              ->where('category', '!=', $allergenKey);
                        });
                    }
                }
            }
            
            // Handle "Sans gluten" and "Sans lactose" from preferences as allergies
            if (in_array('Sans gluten', $preferences)) {
                 $query->where('allergens', 'not like', '%gluten%');
            }
            if (in_array('Sans lactose', $preferences)) {
                 $query->where('allergens', 'not like', '%dairy%')
                       ->where('category', '!=', 'dairy');
            }
        }

        // Keep existing manual filters for backward compatibility or specific overrides
        if ($request->has('is_halal') && $request->is_halal) {
            $query->where('is_halal', true);
        }
        
        if ($request->has('is_kosher') && $request->is_kosher) {
            $query->where('is_kosher', true);
        }

        $foods = $query->get();

        return response()->json(['data' => $foods]);
    }

    public function show($id)
    {
        $food = Food::find($id);

        if (!$food) {
            return response()->json(['message' => 'Food not found'], 404);
        }

        return response()->json($food);
    }

    public function uploadImage(Request $request, $id)
    {
        $food = Food::find($id);

        if (!$food) {
            return response()->json(['message' => 'Food not found'], 404);
        }

        // Vérifier si l'aliment a déjà une image
        if ($food->image_data) {
            return response()->json(['message' => 'This food already has an image'], 400);
        }

        // Valider la requête
        $request->validate([
            'image_data' => 'required|string',
        ]);

        $imageData = $request->input('image_data');

        // Vérifier que c'est bien du base64
        if (!preg_match('/^data:image\/(png|jpg|jpeg|gif|webp);base64,/', $imageData)) {
            return response()->json(['message' => 'Invalid image format. Must be base64 encoded image.'], 400);
        }

        // Vérifier la taille (max 2MB en base64 ≈ 2.7MB)
        $base64Length = strlen($imageData);
        $sizeInBytes = ($base64Length * 3) / 4;
        $maxSize = 2 * 1024 * 1024; // 2MB

        if ($sizeInBytes > $maxSize) {
            return response()->json(['message' => 'Image too large. Maximum size is 2MB.'], 400);
        }

        // Sauvegarder l'image
        $food->image_data = $imageData;
        $food->save();

        return response()->json($food);
    }
}
