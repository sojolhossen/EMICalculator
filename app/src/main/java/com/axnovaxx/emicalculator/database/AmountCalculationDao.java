package com.axnovaxx.emicalculator.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface AmountCalculationDao {
    
    @Insert
    long insert(AmountCalculation calculation);
    
    @Update
    void update(AmountCalculation calculation);
    
    @Delete
    void delete(AmountCalculation calculation);
    
    @Query("DELETE FROM amount_calculations WHERE id = :id")
    void deleteById(int id);
    
    @Query("SELECT * FROM amount_calculations ORDER BY created_at DESC")
    LiveData<List<AmountCalculation>> getAllCalculations();
    
    @Query("SELECT * FROM amount_calculations WHERE id = :id")
    AmountCalculation getCalculationById(int id);
    
    @Query("SELECT * FROM amount_calculations WHERE custom_name LIKE '%' || :searchQuery || '%' ORDER BY created_at DESC")
    LiveData<List<AmountCalculation>> searchCalculations(String searchQuery);
    
    @Query("DELETE FROM amount_calculations")
    void deleteAllCalculations();
    
    @Query("SELECT COUNT(*) FROM amount_calculations")
    int getCalculationCount();
    
    @Query("SELECT * FROM amount_calculations ORDER BY created_at DESC LIMIT :limit")
    List<AmountCalculation> getRecentCalculations(int limit);
}
