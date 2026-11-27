package com.example.nutriscan;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class Product {
    @PrimaryKey
    @NonNull
    public String barcode;

    public String productName;
    public String ingredients;
    public float sugar;
    public float sodium;
    public long lastScanDate;

    public Product(@NonNull String barcode, String productName, String ingredients, float sugar, float sodium, long lastScanDate) {
        this.barcode = barcode;
        this.productName = productName;
        this.ingredients = ingredients;
        this.sugar = sugar;
        this.sodium = sodium;
        this.lastScanDate = lastScanDate;
    }
}
