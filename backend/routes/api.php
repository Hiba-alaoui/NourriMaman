<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\V1\AuthController;
use App\Http\Controllers\Api\V1\FoodController;
use App\Http\Controllers\Api\V1\MealController;
use App\Http\Controllers\Api\V1\UserController;

/*
|--------------------------------------------------------------------------
| API Routes
|--------------------------------------------------------------------------
*/

Route::prefix('v1')->group(function () {
    // Auth
    Route::post('/auth/register', [AuthController::class, 'register']);
    Route::post('/auth/login', [AuthController::class, 'login']);

    // Protected Routes
    Route::middleware('auth:sanctum')->group(function () {
        // User
        Route::get('/user/profile', [UserController::class, 'show']);
        Route::put('/user/profile', [UserController::class, 'update']);
        Route::post('/auth/logout', [AuthController::class, 'logout']);

        // Foods
        Route::get('/foods/list', [FoodController::class, 'index']);
        Route::get('/foods/{id}', [FoodController::class, 'show']);
        Route::post('/foods/{id}/upload-image', [FoodController::class, 'uploadImage']);

        // Meals
        Route::post('/meals/add', [MealController::class, 'store']);
        Route::get('/meals/history', [MealController::class, 'history']);
        
        // Notifications (Mock)
        Route::get('/notifications/list', function() {
            return response()->json([
                'data' => [
                    ['id' => 1, 'title' => 'Hydratation', 'message' => 'N\'oubliez pas de boire de l\'eau !', 'created_at' => now()],
                    ['id' => 2, 'title' => 'Nouveau repas', 'message' => 'Avez-vous enregistré votre déjeuner ?', 'created_at' => now()->subHours(2)],
                ]
            ]);
        });
    });
});
