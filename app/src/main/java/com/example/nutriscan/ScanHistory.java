package com.example.nutriscan;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "scan_history")
public class ScanHistory {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String barcode;
    public String productName;
    public long scanDate;

    public ScanHistory(String barcode, String productName, long scanDate) {
        this.barcode = barcode;
        this.productName = productName;
        this.scanDate = scanDate;
    }
}
