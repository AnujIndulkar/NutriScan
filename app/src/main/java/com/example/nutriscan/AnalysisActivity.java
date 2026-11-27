package com.example.nutriscan;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AnalysisActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "NutriScanPrefs";
    private static final String KEY_NAME = "name";
    private static final String KEY_AGE = "age";
    private static final String KEY_SYMPTOMS = "symptoms";
    private static final String KEY_ALLERGIES = "allergies";

    private String scannedBarcode;
    private EditText etName, etAge, etSymptoms, etAllergies;
    private ProgressBar pbLoading;
    private SharedPreferences sharedPreferences;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        db = AppDatabase.getDatabase(this);

        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        etSymptoms = findViewById(R.id.et_symptoms);
        etAllergies = findViewById(R.id.et_allergies);
        Button btnAnalyze = findViewById(R.id.btn_analyze_product);
        Button btnClearData = findViewById(R.id.btn_clear_data);
        pbLoading = findViewById(R.id.pb_loading);

        loadUserData();

        Intent intent = getIntent();
        scannedBarcode = intent.getStringExtra("BARCODE_KEY");

        if (scannedBarcode == null || scannedBarcode.isEmpty()) {
            Toast.makeText(this, "Error: No product barcode received.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnAnalyze.setOnClickListener(v -> {
            if(etAge.getText().toString().trim().isEmpty()){
                etAge.setError("Age is required.");
                Toast.makeText(this, "Please enter your age.", Toast.LENGTH_SHORT).show();
                return;
            }
            saveUserData();
            analyzeDataFromForm();
        });

        btnClearData.setOnClickListener(v -> clearUserData());
    }

    private void loadUserData() {
        etName.setText(sharedPreferences.getString(KEY_NAME, ""));
        etAge.setText(sharedPreferences.getString(KEY_AGE, ""));
        etSymptoms.setText(sharedPreferences.getString(KEY_SYMPTOMS, ""));
        etAllergies.setText(sharedPreferences.getString(KEY_ALLERGIES, ""));
    }

    private void saveUserData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_NAME, etName.getText().toString().trim());
        editor.putString(KEY_AGE, etAge.getText().toString().trim());
        editor.putString(KEY_SYMPTOMS, etSymptoms.getText().toString().trim());
        editor.putString(KEY_ALLERGIES, etAllergies.getText().toString().trim());
        editor.apply();
    }

    private void clearUserData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        loadUserData();
        Toast.makeText(this, "Saved data cleared.", Toast.LENGTH_SHORT).show();
    }

    private void analyzeDataFromForm() {
        String ageStr = etAge.getText().toString().trim();
        try {
            int age = Integer.parseInt(ageStr);
            String symptoms = etSymptoms.getText().toString().toLowerCase().trim();
            String allergies = etAllergies.getText().toString().toLowerCase().trim();
            String name = etName.getText().toString().trim();
            performAnalysis(age, name, symptoms, allergies);
        } catch (NumberFormatException e) {
            etAge.setError("Please enter a valid age.");
            Toast.makeText(this, "Please enter a valid age.", Toast.LENGTH_SHORT).show();
        }
    }

    private void performAnalysis(int age, String name, String symptoms, String allergies) {
        pbLoading.setVisibility(View.VISIBLE);
        new Thread(() -> {
            Product localProduct = db.productDao().findByBarcode(scannedBarcode);
            if (localProduct != null) {
                ProductInfo productInfo = new ProductInfo(localProduct.productName, localProduct.ingredients, localProduct.sugar, localProduct.sodium);
                AnalysisResult result = performHealthAnalysis(productInfo, age, name, symptoms, allergies);
                runOnUiThread(() -> {
                    pbLoading.setVisibility(View.GONE);
                    launchResultsActivity(productInfo, result);
                });
            } else {
                runOnUiThread(() -> performApiCall(age, name, symptoms, allergies));
            }
        }).start();
    }

    private void performApiCall(int age, String name, String symptoms, String allergies) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://world.openfoodfacts.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        OpenFoodFactsService apiService = retrofit.create(OpenFoodFactsService.class);

        Toast.makeText(this, "Searching online for " + scannedBarcode + "...", Toast.LENGTH_SHORT).show();

        apiService.getProductByBarcode(scannedBarcode).enqueue(new Callback<ProductApiData>() {
            @Override
            public void onResponse(@NonNull Call<ProductApiData> call, @NonNull Response<ProductApiData> response) {
                pbLoading.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().status == 1 && response.body().product != null) {
                    ProductApiData.ProductDetails productDetails = response.body().product;
                    String bestName = determineBestName(productDetails);
                    String ingredients = sanitizeIngredients(productDetails.ingredients);
                    float sugar = parseNutrient(productDetails.nutriments != null ? productDetails.nutriments.sugars : "0");
                    float sodium = parseNutrient(productDetails.nutriments != null ? productDetails.nutriments.sodium : "0") * 1000;

                    ProductInfo product = new ProductInfo(bestName, ingredients, sugar, sodium);
                    saveProductToDb(product);

                    AnalysisResult result = performHealthAnalysis(product, age, name, symptoms, allergies);
                    launchResultsActivity(product, result);
                } else {
                     Toast.makeText(AnalysisActivity.this, "Product not found in online database.", Toast.LENGTH_LONG).show();
                     finish();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProductApiData> call, @NonNull Throwable t) {
                pbLoading.setVisibility(View.GONE);
                Toast.makeText(AnalysisActivity.this, "Network error. Please check your connection.", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private String determineBestName(ProductApiData.ProductDetails details) {
        if (details.name != null && !details.name.isEmpty()) return details.name;
        if (details.nameEn != null && !details.nameEn.isEmpty()) return details.nameEn;
        if (details.genericName != null && !details.genericName.isEmpty()) return details.genericName;
        return "Unnamed Product";
    }

    private String sanitizeIngredients(String ingredients) {
        if (ingredients == null || ingredients.isEmpty()) return "No ingredients listed.";
        return ingredients.replaceAll("\\s*\\(en:[^)]*\\)", "").replace("_", "").trim();
    }

    private float parseNutrient(String value) {
        if (value == null || value.isEmpty()) return 0;
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void saveProductToDb(ProductInfo product) {
        new Thread(() -> {
            Product newProduct = new Product(scannedBarcode, product.name, product.ingredients, product.sugarPerServing, product.sodiumPerServing, System.currentTimeMillis());
            db.productDao().insert(newProduct);
            db.scanHistoryDao().insert(new ScanHistory(scannedBarcode, product.name, System.currentTimeMillis()));
        }).start();
    }

    private void launchResultsActivity(ProductInfo product, AnalysisResult result) {
        Intent resultsIntent = new Intent(this, ResultsActivity.class);
        resultsIntent.putExtra("PRODUCT_NAME", product.name);
        resultsIntent.putExtra("HEALTH_RATING", result.rating);
        resultsIntent.putExtra("RATING_SUMMARY", result.summary);
        resultsIntent.putExtra("PERSONALIZED_ADVICE", result.personalizedAdvice);
        resultsIntent.putExtra("HARMFUL_INGREDIENTS", result.harmfulIngredientsAdvice);
        resultsIntent.putExtra("HEALTHIER_ALTERNATIVE", result.alternativeAdvice);
        resultsIntent.putExtra("INGREDIENTS_EN", result.ingredientsEn);
        resultsIntent.putExtra("INGREDIENTS_HI", result.ingredientsHi);
        resultsIntent.putExtra("INGREDIENTS_MR", result.ingredientsMr);
        startActivity(resultsIntent);
    }

    static class ProductInfo {
        String name, ingredients;
        float sugarPerServing, sodiumPerServing;

        ProductInfo(String name, String ingredients, float sugar, float sodium) {
            this.name = name;
            this.ingredients = ingredients;
            this.sugarPerServing = sugar;
            this.sodiumPerServing = sodium;
        }
    }

    static class AnalysisResult {
        String rating, summary, personalizedAdvice, harmfulIngredientsAdvice, alternativeAdvice;
        String ingredientsEn, ingredientsHi, ingredientsMr;

        AnalysisResult(String rating, String summary, String personalizedAdvice, String harmfulIngredientsAdvice, String alternativeAdvice, String ingredientsEn, String ingredientsHi, String ingredientsMr) {
            this.rating = rating;
            this.summary = summary;
            this.personalizedAdvice = personalizedAdvice;
            this.harmfulIngredientsAdvice = harmfulIngredientsAdvice;
            this.alternativeAdvice = alternativeAdvice;
            this.ingredientsEn = ingredientsEn;
            this.ingredientsHi = ingredientsHi;
            this.ingredientsMr = ingredientsMr;
        }
    }

    private Map<String, Map<String, String>> getIngredientTranslations() {
        Map<String, Map<String, String>> translations = new HashMap<>();

        // Sugars & Sweeteners
        translations.put("sugar", createTranslationMap("Sugar", "चीनी", "साखर"));
        translations.put("high fructose corn syrup", createTranslationMap("High Fructose Corn Syrup", "उच्च फ्रुक्टोज कॉर्न सिरप", "उच्च फ्रुक्टोज कॉर्न सिरप"));
        translations.put("aspartame", createTranslationMap("Aspartame", "एस्पार्टेम", "एस्पार्टेम"));
        translations.put("sucralose", createTranslationMap("Sucralose", "सुक्रालोज", "सुक्रालोज"));
        translations.put("glucose", createTranslationMap("Glucose", "ग्लूकोज", "ग्लूकोज"));
        translations.put("maltodextrin", createTranslationMap("Maltodextrin", "माल्टोडेक्सट्रिन", "माल्टोडेक्सट्रिन"));

        // Fats & Oils
        translations.put("palm oil", createTranslationMap("Palm Oil", "ताड़ का तेल", "पाम तेल"));
        translations.put("vegetable oil", createTranslationMap("Vegetable Oil", "तेल", "तेल"));
        translations.put("palmolein", createTranslationMap("Palmolein", "पामोलिन", "पामोलिन"));
        translations.put("rice bran", createTranslationMap("Rice Bran", "राइस ब्रान", "तांदळाच्या कोंडा"));
        translations.put("hydrogenated vegetable oil", createTranslationMap("Hydrogenated Vegetable Oil", "हाइड्रोजनीकृत वनस्पति तेल", "हायड्रोजनेटेड वनस्पती तेल"));

        // Grains & Flours
        translations.put("refined wheat flour", createTranslationMap("Refined Wheat Flour (Maida)", "मैदा", "मैदा"));
        translations.put("wheat flour", createTranslationMap("Wheat Flour", "गेहूं का आटा", "गव्हाचे पीठ"));
        translations.put("rice flour", createTranslationMap("Rice Flour", "चावल का आटा", "तांदळाचे पीठ"));
        translations.put("chickpea flour", createTranslationMap("Chickpea Flour", "बेसन", "हरभरा पीठ"));
        translations.put("moth bean flour", createTranslationMap("Moth Bean Flour", "मोठ दाल", "मटकी डाळ"));
        translations.put("bean flour", createTranslationMap("Bean Flour", "दाल", "डाळ"));
        translations.put("corn", createTranslationMap("Corn", "मक्का", "मका"));

        // Vegetables & Powders
        translations.put("potato flakes", createTranslationMap("Potato Flakes", "आलू", "बटाटा"));
        translations.put("potato", createTranslationMap("Potato", "आलू", "बटाटा"));
        translations.put("onion", createTranslationMap("Onion", "प्याज", "कांदा"));
        translations.put("garlic", createTranslationMap("Garlic", "लहसुन", "लसूण"));
        translations.put("lemon", createTranslationMap("Lemon", "नींबू", "लिंबू"));

        // Additives
        translations.put("monosodium glutamate", createTranslationMap("Monosodium Glutamate (MSG)", "मोनोसोडियम ग्लूटामेट (एमएसजी)", "मोनोसोडियम ग्लूटामेट (एमएसजी)"));
        translations.put("msg", createTranslationMap("MSG", "एमएसजी", "एमएसजी"));
        translations.put("red 40", createTranslationMap("Red Dye #40", "लाल रंग #40", "लाल रंग #40"));
        translations.put("sodium benzoate", createTranslationMap("Sodium Benzoate", "सोडियम बेंजोएट", "सोडियम बेंझोएट"));
        translations.put("caffeine", createTranslationMap("Caffeine", "कैफीन", "कॅफीन"));

        // Common Allergens
        translations.put("milk solids", createTranslationMap("Milk Solids", "दूध का ठोस", "दुधाची पावडर"));
        translations.put("soya", createTranslationMap("Soya (Hydrolyzed Vegetable Protein)", "सोया (हाइड्रोलाइज्ड वेजिटेबल प्रोटीन)", "सोया"));
        translations.put("peanuts", createTranslationMap("Peanuts", "मूंगफली", "शेंगदाणे"));
        translations.put("tree nuts", createTranslationMap("Tree Nuts", "ट्री नट्स", "ट्री नट्स"));

        // General & Spices
        translations.put("salt", createTranslationMap("Salt", "नमक", "मीठ"));
        translations.put("black salt", createTranslationMap("Black Salt", "काला नमक", "काळे मीठ"));
        translations.put("edible common salt", createTranslationMap("Edible Common Salt", "नमक", "मीठ"));
        translations.put("spices", createTranslationMap("Spices & Condiments", "मसाले", "मसाले"));
        translations.put("condiments", createTranslationMap("Spices & Condiments", "मसाले", "मसाले"));
        translations.put("chilli", createTranslationMap("Chilli", "मिर्च", "मिरची"));
        translations.put("chilli powder", createTranslationMap("Chilli Powder", "मिर्च पाउडर", "मिरची पावडर"));
        translations.put("starch", createTranslationMap("Starch", "स्टार्च", "स्टार्च"));

        return translations;
    }

    private Map<String, String> createTranslationMap(String en, String hi, String mr) {
        Map<String, String> map = new HashMap<>();
        map.put("en", en);
        map.put("hi", hi);
        map.put("mr", mr);
        return map;
    }

    private AnalysisResult performHealthAnalysis(ProductInfo product, int age, String name, String symptoms, String allergies) {
        List<String> analysisIssues = new ArrayList<>();
        String finalRating = "GREEN";
        List<String> harmfulIngredientsList = new ArrayList<>();

        String lowercasedIngredients = product.ingredients.toLowerCase();
        boolean noSymptoms = symptoms == null || symptoms.trim().isEmpty() || symptoms.equalsIgnoreCase("no");
        boolean noAllergies = allergies == null || allergies.trim().isEmpty() || allergies.equalsIgnoreCase("no");

        // 1. Allergy Check (Highest Priority - always makes it RED)
        if (!noAllergies) {
            for (String allergy : allergies.split(",")) {
                if (!allergy.trim().isEmpty() && lowercasedIngredients.contains(allergy.trim())) {
                    analysisIssues.add(String.format(Locale.US, "**IMMEDIATE HEALTH ALERT**: Contains an ingredient you are allergic to: **%s**.", allergy.trim().toUpperCase()));
                    finalRating = "RED";
                    break;
                }
            }
        }

        // 2. Symptom Check (only if no allergy match)
        if (finalRating.equals("GREEN") && !noSymptoms) {
            for (String symptomWord : symptoms.split(",")) {
                String trimmedSymptom = symptomWord.trim();
                if (!trimmedSymptom.isEmpty() && !trimmedSymptom.equals("diabetes") && !trimmedSymptom.equals("high blood pressure") && lowercasedIngredients.contains(trimmedSymptom)) {
                    analysisIssues.add(String.format(Locale.US, "**Conflict Detected**: Product contains **%s**, which may conflict with your stated symptoms.", trimmedSymptom.substring(0, 1).toUpperCase() + trimmedSymptom.substring(1)));
                    finalRating = "RED";
                    break;
                }
            }

            if (finalRating.equals("GREEN")) {
                if (symptoms.contains("diabetes")) {
                    if (product.sugarPerServing > 20) {
                        analysisIssues.add(String.format(Locale.US, "**High Risk for Diabetes**: Very high sugar content (%.0fg per 100g).", product.sugarPerServing));
                        finalRating = "RED";
                    } else if (product.sugarPerServing > 10) {
                        analysisIssues.add(String.format(Locale.US, "**Moderate Risk for Diabetes**: Contains a significant amount of sugar (%.0fg per 100g).", product.sugarPerServing));
                        finalRating = "ORANGE";
                    }
                }

                if (symptoms.contains("high blood pressure") && !finalRating.equals("RED")) {
                    if (product.sodiumPerServing > 750) {
                        analysisIssues.add(String.format(Locale.US, "**High Risk for High Blood Pressure**: Very high sodium (%.0fmg per 100g).", product.sodiumPerServing));
                        finalRating = "RED";
                    } else if (product.sodiumPerServing > 500) {
                        analysisIssues.add(String.format(Locale.US, "**Moderate Risk for High Blood Pressure**: High sodium content (%.0fmg per 100g).", product.sodiumPerServing));
                        finalRating = "ORANGE";
                    }
                }

                 if ((symptoms.contains("sugar") || symptoms.contains("suger")) && !finalRating.equals("RED")) {
                     if (product.sugarPerServing > 15) {
                        analysisIssues.add(String.format(Locale.US, "**High Sugar Content**: This product is high in sugar (%.0fg per 100g).", product.sugarPerServing));
                        if (!finalRating.equals("RED")) finalRating = "ORANGE";
                     }
                }
            }
        }

        // 3. General Harmful Ingredients & Nutrition Check (if rating is still GREEN)
        if (finalRating.equals("GREEN")) {
            if (lowercasedIngredients.contains("high fructose corn syrup")) harmfulIngredientsList.add("High Fructose Corn Syrup");
            if (lowercasedIngredients.contains("aspartame")) harmfulIngredientsList.add("Aspartame");
            if (lowercasedIngredients.contains("red 40")) harmfulIngredientsList.add("Red Dye #40");
            if (lowercasedIngredients.contains("monosodium glutamate") || lowercasedIngredients.contains("msg")) harmfulIngredientsList.add("MSG");
            if (lowercasedIngredients.contains("hydrogenated")) harmfulIngredientsList.add("Hydrogenated Oils (Trans Fats)");

            if (!harmfulIngredientsList.isEmpty()) {
                finalRating = "ORANGE";
                for(String harmful : harmfulIngredientsList) {
                    analysisIssues.add("Contains potentially harmful ingredient: " + harmful);
                }
            } else if (product.sugarPerServing > 20) {
                finalRating = "ORANGE";
                analysisIssues.add(String.format(Locale.US, "This product is generally high in sugar (%.0fg per 100g).", product.sugarPerServing));
            } else if (product.sodiumPerServing > 750) {
                 finalRating = "ORANGE";
                 analysisIssues.add(String.format(Locale.US, "This product is generally high in sodium (%.0fmg per 100g).", product.sodiumPerServing));
            }
        }

        // 4. Construct Final Output
        StringBuilder personalizedAdvice = new StringBuilder();
        String summary;
        StringBuilder alternativeAdvice = new StringBuilder();
        StringBuilder harmfulIngredientsAdvice = new StringBuilder();

        if (!name.isEmpty()) {
            personalizedAdvice.append("Hi ").append(name).append(", here is your personalized analysis:\n");
        }

        if (finalRating.equals("GREEN")) {
            summary = "Healthy (GO): A good choice for your diet.";
            personalizedAdvice.append("\nThis product appears to be a healthy choice for you. It does not contain ingredients that conflict with your stated allergies or symptoms and has safe levels of sugar and sodium.");
        } else {
            if(finalRating.equals("RED")){
                summary = "Unhealthy (STOP): Major health concerns detected.";
                alternativeAdvice.append("We strongly advise against consuming this product. A much better choice would be fresh fruit, nuts, or a low-sugar yogurt.");
            } else { // ORANGE
                summary = "Moderate (CAUTION): Best to consume in moderation.";
                alternativeAdvice.append("You may want to limit your intake of this product. Healthier alternatives could include fruit smoothies or whole-grain crackers.");
            }
            personalizedAdvice.append("\nBased on your profile, here are the key points:");
            for (String issue : analysisIssues) {
                personalizedAdvice.append("\n\u2022 ").append(issue);
            }

            if(!harmfulIngredientsList.isEmpty()){
                harmfulIngredientsAdvice.append("Detected Potentially Unhealthy Ingredients:\n");
                for (String item : harmfulIngredientsList) {
                    harmfulIngredientsAdvice.append("\u2022 ").append(item).append("\n");
                }
            }
        }

        // --- Translation Logic ---
        Map<String, Map<String, String>> translations = getIngredientTranslations();
        StringBuilder ingredientsEn = new StringBuilder("Ingredients (English):\n");
        StringBuilder ingredientsHi = new StringBuilder("घटक (हिंदी):\n");
        StringBuilder ingredientsMr = new StringBuilder("घटक (मराठी):\n");

        List<String> ingredientList = new ArrayList<>(Arrays.asList(product.ingredients.split("\\s*,\\s*")));

        for (String ingredient : ingredientList) {
            String cleanIngredient = ingredient.trim().toLowerCase();
            if(cleanIngredient.isEmpty()) continue;

            String translatedEn = null, translatedHi = null, translatedMr = null;
            String originalIngredient = null;

            for (Map.Entry<String, Map<String, String>> entry : translations.entrySet()) {
                if (cleanIngredient.contains(entry.getKey())) {
                    Map<String, String> translationMap = entry.getValue();
                    translatedEn = translationMap.get("en");
                    translatedHi = translationMap.get("hi");
                    translatedMr = translationMap.get("mr");
                    originalIngredient = cleanIngredient.substring(0, 1).toUpperCase() + cleanIngredient.substring(1);
                    break;
                }
            }

            if (translatedEn != null) {
                ingredientsEn.append("\u2022 ").append(translatedEn).append(" (").append(originalIngredient).append(")\n");
                ingredientsHi.append("\u2022 ").append(translatedHi).append(" (").append(originalIngredient).append(")\n");
                ingredientsMr.append("\u2022 ").append(translatedMr).append(" (").append(originalIngredient).append(")\n");
            } else {
                String formattedIngredient = cleanIngredient.substring(0, 1).toUpperCase() + cleanIngredient.substring(1);
                ingredientsEn.append("\u2022 ").append(formattedIngredient).append("\n");
                ingredientsHi.append("\u2022 ").append(formattedIngredient).append("\n");
                ingredientsMr.append("\u2022 ").append(formattedIngredient).append("\n");
            }
        }

        return new AnalysisResult(finalRating, summary, personalizedAdvice.toString(), harmfulIngredientsAdvice.toString(), alternativeAdvice.toString(), ingredientsEn.toString(), ingredientsHi.toString(), ingredientsMr.toString());
    }
}
