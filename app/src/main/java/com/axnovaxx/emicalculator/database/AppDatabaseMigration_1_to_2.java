package com.axnovaxx.emicalculator.database;

import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

public class AppDatabaseMigration_1_to_2 extends Migration {
    public AppDatabaseMigration_1_to_2() {
        super(1, 2);
    }

    @Override
    public void migrate(SupportSQLiteDatabase database) {
        // Add created_at column to emi_calculations table if it doesn't exist
        try {
            database.execSQL("ALTER TABLE emi_calculations ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0");
        } catch (Exception e) {
            // Column might already exist, ignore error
        }
        
        // Add created_at column to amount_calculations table if it doesn't exist
        try {
            database.execSQL("ALTER TABLE amount_calculations ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0");
        } catch (Exception e) {
            // Column might already exist, ignore error
        }
    }
}
