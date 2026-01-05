package com.mamanourish.ui.food;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.mamanourish.R;
import com.mamanourish.data.model.Food;
import com.mamanourish.data.network.RetrofitClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodDetailFragment extends Fragment {

    private static final String ARG_FOOD_ID = "food_id";
    private static final int PICK_IMAGE_REQUEST = 1;
    private int foodId;
    
    private TextView tvName, tvType, tvReason, tvAlternatives;
    private ImageView ivImage;
    private Button btnUploadImage;
    private Food currentFood;

    public static FoodDetailFragment newInstance(int foodId) {
        FoodDetailFragment fragment = new FoodDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_FOOD_ID, foodId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            foodId = getArguments().getInt(ARG_FOOD_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_food_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        tvName = view.findViewById(R.id.tvName);
        tvType = view.findViewById(R.id.tvType);
        tvReason = view.findViewById(R.id.tvReason);
        tvAlternatives = view.findViewById(R.id.tvAlternatives);
        ivImage = view.findViewById(R.id.ivImage);
        btnUploadImage = view.findViewById(R.id.btnUploadImage);
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        btnUploadImage.setOnClickListener(v -> openImagePicker());

        loadFoodDetail();
    }

    private void loadFoodDetail() {
        RetrofitClient.getApiService(requireContext())
                .getFoodDetail(foodId)
                .enqueue(new Callback<Food>() {
                    @Override
                    public void onResponse(Call<Food> call, Response<Food> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            currentFood = response.body();
                            bindData(currentFood);
                        } else {
                            Toast.makeText(getContext(), "Error loading details", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Food> call, Throwable t) {
                        Toast.makeText(getContext(), "Network error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void bindData(Food food) {
        tvName.setText(food.getName());
        
        // Afficher la catégorie
        if (food.getCategory() != null && !food.getCategory().isEmpty()) {
            String category = food.getCategory();
            // Traduire la catégorie si nécessaire
            switch (category) {
                case "fish": category = "Poisson"; break;
                case "vegetables": category = "Légumes"; break;
                case "fruits": category = "Fruits"; break;
                case "meat": category = "Viande"; break;
                case "dairy": category = "Produits Laitiers"; break;
                case "eggs": category = "Œufs"; break;
                case "nuts": category = "Fruits à coque"; break;
                case "legumes": category = "Légumineuses"; break;
                case "beverage": category = "Boissons"; break;
                case "sweets": category = "Sucreries"; break;
            }
            // Capitalize first letter
            category = category.substring(0, 1).toUpperCase() + category.substring(1);
            ((TextView) getView().findViewById(R.id.tvCategory)).setText(category);
        } else {
            ((TextView) getView().findViewById(R.id.tvCategory)).setText("Aliment");
        }

        tvReason.setText(food.getReason());
        
        // Gérer les 3 types d'aliments
        if ("recommended".equals(food.getType())) {
            tvType.setText("Recommandé");
            tvType.setBackgroundResource(R.drawable.bg_badge_rounded);
            tvType.getBackground().setTint(getResources().getColor(R.color.sage_green));
        } else if ("moderation".equals(food.getType())) {
            tvType.setText("Avec Modération");
            tvType.setBackgroundResource(R.drawable.bg_badge_rounded);
            tvType.getBackground().setTint(getResources().getColor(android.R.color.holo_orange_dark));
        } else if ("avoid".equals(food.getType())) {
            tvType.setText("À éviter");
            tvType.setBackgroundResource(R.drawable.bg_badge_rounded);
            tvType.getBackground().setTint(getResources().getColor(R.color.error_red));
        } else {
            tvType.setText("Neutre");
            tvType.setBackgroundResource(R.drawable.bg_badge_rounded);
            tvType.getBackground().setTint(getResources().getColor(R.color.text_dark_grey));
        }

        // Afficher les valeurs nutritionnelles dans la grille
        android.widget.GridLayout gridLayout = getView().findViewById(R.id.gridNutritional);
        gridLayout.removeAllViews();

        if (food.getNutritionalValues() != null) {
            try {
                // Gson convertit le JSON object en LinkedTreeMap
                java.util.Map<String, Object> values = (java.util.Map<String, Object>) food.getNutritionalValues();
                
                for (java.util.Map.Entry<String, Object> entry : values.entrySet()) {
                    addNutritionalCard(gridLayout, entry.getKey(), entry.getValue().toString());
                }
            } catch (Exception e) {
                Log.e("FoodDetail", "Error parsing nutritional values", e);
                // Fallback text
                TextView tv = new TextView(getContext());
                tv.setText(food.getNutritionalValues().toString());
                gridLayout.addView(tv);
            }
        } else {
            TextView tv = new TextView(getContext());
            tv.setText("Non spécifié");
            gridLayout.addView(tv);
        }

        // Afficher les alternatives (si disponibles)
        if (food.getAlternatives() != null && !food.getAlternatives().isEmpty()) {
            tvAlternatives.setText(food.getAlternatives());
        } else {
            tvAlternatives.setText("Aucune alternative suggérée");
        }

        // Afficher l'image ou le bouton d'upload
        if (food.getImageData() != null && !food.getImageData().isEmpty()) {
            // Décoder et afficher l'image base64
            displayBase64Image(food.getImageData());
            btnUploadImage.setVisibility(View.GONE);
        } else {
            // Pas d'image, afficher le bouton
            ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
            btnUploadImage.setVisibility(View.VISIBLE);
        }
    }

    private void addNutritionalCard(android.widget.GridLayout grid, String key, String value) {
        // Traduire les clés
        String label = key;
        switch (key) {
            case "calories": label = "Calories"; break;
            case "protein": label = "Protéines"; break;
            case "carbs": label = "Glucides"; break;
            case "fat": label = "Lipides"; break;
            case "sugar": label = "Sucre"; break;
            case "fiber": label = "Fibres"; break;
            case "iron": label = "Fer"; break;
            case "calcium": label = "Calcium"; break;
            case "folate": label = "Folate"; break;
            case "omega3": label = "Oméga-3"; break;
            case "caffeine": label = "Caféine"; break;
            case "vitamin_c": label = "Vitamine C"; break;
            case "vitamin_a": label = "Vitamine A"; break;
            case "salt": label = "Sel"; break;
            case "mercury": label = "Mercure"; break;
            case "choline": label = "Choline"; break;
            case "healthy_fats": label = "Bonnes Graisses"; break;
            case "potassium": label = "Potassium"; break;
        }

        // Créer la carte
        androidx.cardview.widget.CardView card = new androidx.cardview.widget.CardView(requireContext());
        android.widget.GridLayout.LayoutParams params = new android.widget.GridLayout.LayoutParams();
        params.width = 0;
        params.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
        params.columnSpec = android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f);
        params.setMargins(8, 8, 8, 8);
        card.setLayoutParams(params);
        card.setCardBackgroundColor(getResources().getColor(R.color.input_background));
        card.setRadius(24f);
        card.setCardElevation(0f);

        android.widget.LinearLayout layout = new android.widget.LinearLayout(requireContext());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(24, 24, 24, 24);

        TextView tvLabel = new TextView(requireContext());
        tvLabel.setText(label);
        tvLabel.setTextSize(12f);
        tvLabel.setTextColor(getResources().getColor(R.color.text_secondary));

        TextView tvValue = new TextView(requireContext());
        tvValue.setText(value);
        tvValue.setTextSize(16f);
        tvValue.setTypeface(null, android.graphics.Typeface.BOLD);
        tvValue.setTextColor(getResources().getColor(R.color.text_primary));

        layout.addView(tvLabel);
        layout.addView(tvValue);
        card.addView(layout);

        grid.addView(card);
    }

    private void displayBase64Image(String base64Image) {
        try {
            // Extraire les données base64 (enlever le préfixe data:image/...)
            String base64Data = base64Image;
            if (base64Image.contains(",")) {
                base64Data = base64Image.split(",")[1];
            }
            
            byte[] decodedBytes = Base64.decode(base64Data, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            ivImage.setImageBitmap(bitmap);
        } catch (Exception e) {
            Log.e("FoodDetail", "Error decoding base64 image", e);
            ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                uploadImage(imageUri);
            }
        }
    }

    private void uploadImage(Uri imageUri) {
        try {
            // Convertir l'image en base64
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            
            // Redimensionner l'image pour réduire la taille
            bitmap = resizeBitmap(bitmap, 800);
            
            // Convertir en base64
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String base64Image = Base64.encodeToString(byteArray, Base64.DEFAULT);
            
            // Ajouter le préfixe data:image/jpeg;base64,
            String imageData = "data:image/jpeg;base64," + base64Image;
            
            // Créer le JSON body
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("image_data", imageData);
            
            RequestBody body = RequestBody.create(
                MediaType.parse("application/json"),
                jsonObject.toString()
            );
            
            // Envoyer au backend
            RetrofitClient.getApiService(requireContext())
                    .uploadFoodImage(foodId, body)
                    .enqueue(new Callback<Food>() {
                        @Override
                        public void onResponse(Call<Food> call, Response<Food> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Toast.makeText(getContext(), "Image ajoutée avec succès!", Toast.LENGTH_SHORT).show();
                                currentFood = response.body();
                                bindData(currentFood);
                            } else {
                                Toast.makeText(getContext(), "Erreur lors de l'upload", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Food> call, Throwable t) {
                            Toast.makeText(getContext(), "Erreur réseau", Toast.LENGTH_SHORT).show();
                        }
                    });
            
        } catch (IOException | JSONException e) {
            Log.e("FoodDetail", "Error uploading image", e);
            Toast.makeText(getContext(), "Erreur lors de la conversion de l'image", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap resizeBitmap(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        float ratio = Math.min((float) maxSize / width, (float) maxSize / height);
        
        int newWidth = Math.round(width * ratio);
        int newHeight = Math.round(height * ratio);
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }
}
