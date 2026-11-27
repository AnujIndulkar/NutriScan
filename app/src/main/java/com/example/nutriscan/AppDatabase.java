package com.example.nutriscan;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {ScanHistory.class, Product.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ScanHistoryDao scanHistoryDao();
    public abstract ProductDao productDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "nutriscan_database")
                            .fallbackToDestructiveMigration() // Simple migration strategy
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
