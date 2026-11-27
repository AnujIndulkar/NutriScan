package com.example.nutriscan;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ScanHistoryDao {
    @Insert
    void insert(ScanHistory scanHistory);

    @Query("SELECT * FROM scan_history ORDER BY scanDate DESC")
    List<ScanHistory> getAll();
}
