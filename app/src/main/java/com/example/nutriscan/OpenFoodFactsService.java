package com.example.nutriscan;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface OpenFoodFactsService {
    // Defines the API endpoint format: 
    // Example URL: https://world.openfoodfacts.org/api/v2/product/{barcode}
    @GET("api/v2/product/{barcode}")
    Call<ProductApiData> getProductByBarcode(@Path("barcode") String barcode);
}