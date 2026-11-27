package com.example.nutriscan;

import com.google.gson.annotations.SerializedName;

public class ProductApiData {
    @SerializedName("product")
    public ProductDetails product;

    @SerializedName("status")
    public int status;

    public class ProductDetails {
        @SerializedName("code")
        public String barcode;
        
        @SerializedName("product_name")
        public String name;

        @SerializedName("product_name_en")
        public String nameEn;

        @SerializedName("generic_name")
        public String genericName;
        
        @SerializedName("ingredients_text")
        public String ingredients;
        
        @SerializedName("nutriments")
        public Nutriments nutriments;
    }

    public class Nutriments {
        @SerializedName("sugars_100g")
        public String sugars;

        @SerializedName("sodium_100g")
        public String sodium;
    }
}