<?php

namespace App\Http\Controllers;

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class UserController extends Controller
{
    public function getProfile()
    {
        $user = Auth::user();
        return response()->json($user);
    }

    public function updateProfile(Request $request)
    {
        $user = Auth::user();

        $validated = $request->validate([
            'allergies' => 'nullable|array',
            'preferences' => 'nullable|array',
            'pregnancy_month' => 'nullable|integer|min:1|max:9',
        ]);

        if (isset($validated['allergies'])) {
            $user->allergies = json_encode($validated['allergies']);
        }

        if (isset($validated['preferences'])) {
            $user->preferences = json_encode($validated['preferences']);
        }

        if (isset($validated['pregnancy_month'])) {
            $user->pregnancy_month = $validated['pregnancy_month'];
        }

        $user->save();

        return response()->json(['message' => 'Profile updated successfully']);
    }
}
