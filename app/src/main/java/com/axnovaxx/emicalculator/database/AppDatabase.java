package com.axnovaxx.emicalculator.database;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import android.content.Context;

@Database(entities = {EmiCalculation.class, AmountCalculation.class, CalculationHistory.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    
    private static AppDatabase INSTANCE;
    
    // Migration from version 1 to 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(androidx.sqlite.db.SupportSQLiteDatabase database) {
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
    };
    
    // Migration from version 2 to 3 - Add calculation_history table
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(androidx.sqlite.db.SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS calculation_history (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "principal_amount REAL NOT NULL, " +
                    "interest_rate REAL NOT NULL, " +
                    "tenure_months INTEGER NOT NULL, " +
                    "monthly_emi REAL NOT NULL, " +
                    "total_interest REAL NOT NULL, " +
                    "total_payment REAL NOT NULL, " +
                    "created_at INTEGER NOT NULL, " +
                    "tenure_type TEXT, " +
                    "currency_symbol TEXT)");
        }
    };
    
    public abstract EmiCalculationDao emiCalculationDao();
    public abstract AmountCalculationDao amountCalculationDao();
    public abstract CalculationHistoryDao calculationHistoryDao();
    
    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "emi_calculator_database")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // For simplicity, but avoid in production
                    .build();
        }
        return INSTANCE;
    }
    
    public static void destroyInstance() {
        INSTANCE = null;
    }
}
