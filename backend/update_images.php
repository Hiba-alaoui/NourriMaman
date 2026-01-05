<?php

use App\Models\Food;
use Illuminate\Support\Facades\DB;

require __DIR__.'/vendor/autoload.php';
$app = require_once __DIR__.'/bootstrap/app.php';
$kernel = $app->make(Illuminate\Contracts\Console\Kernel::class);
$kernel->bootstrap();

$baseUrl = 'http://192.168.43.104:8000/images/';

$updates = [
    'fish' => 'fish.png',
    'vegetables' => 'vegetables.png',
    'nuts' => 'nuts.png',
    'dairy' => 'dairy.png',
    'banana' => 'banana.png',
    'chicken' => 'chicken.png',
    'alcohol' => 'alcohol.png',
];

foreach ($updates as $key => $image) {
    // Determine the ID or search criteria. 
    // Based on screenshot:
    // fish -> id 1 (Truite...)
    // vegetables -> id 2 (Chou frisé...)
    // nuts -> id 3 (Noix...)
    // dairy -> id 4 (Kéfir...)
    // banana -> id 5 (Banane)
    // chicken -> id 6 (Poulet)
    // alcohol -> id 8 (Alcool)
    
    $id = 0;
    switch($key) {
        case 'fish': $id = 1; break;
        case 'vegetables': $id = 2; break;
        case 'nuts': $id = 3; break;
        case 'dairy': $id = 4; break;
        case 'banana': $id = 5; break;
        case 'chicken': $id = 6; break;
        case 'alcohol': $id = 8; break;
    }

    if ($id > 0) {
        DB::table('foods')->where('id', $id)->update(['image_url' => $baseUrl . $image]);
        echo "Updated food ID $id with image $image\n";
    }
}

echo "Done.\n";
