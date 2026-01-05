<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

class UserController extends Controller
{
    public function show(Request $request)
    {
        return response()->json($request->user());
    }

    public function update(Request $request)
    {
        $user = $request->user();
        
        $validated = $request->validate([
            'name' => 'sometimes|string|max:255',
            'phone' => 'sometimes|nullable|string|max:20',
            'allergies' => 'sometimes|nullable|array',
            'preferences' => 'sometimes|nullable|array',
            'pregnancy_month' => 'sometimes|nullable|integer|min:1|max:9',
        ]);

        // Eloquent casts will handle JSON encoding/decoding automatically
        // No need to manually json_encode here

        $user->update($validated);

        return response()->json(['message' => 'Profile updated', 'data' => $user]);
    }
}
