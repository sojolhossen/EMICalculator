package com.axnovaxx.emicalculator.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface EmiCalculationDao {
    
    @Insert
    long insert(EmiCalculation calculation);
    
    @Update
    void update(EmiCalculation calculation);
    
    @Delete
    void delete(EmiCalculation calculation);
    
    @Query("DELETE FROM emi_calculations WHERE id = :id")
    void deleteById(int id);
    
    @Query("SELECT * FROM emi_calculations ORDER BY created_at DESC")
    LiveData<List<EmiCalculation>> getAllCalculations();
    
    @Query("SELECT * FROM emi_calculations WHERE id = :id")
    EmiCalculation getCalculationById(int id);
    
    @Query("SELECT * FROM emi_calculations WHERE custom_name LIKE '%' || :searchQuery || '%' ORDER BY created_at DESC")
    LiveData<List<EmiCalculation>> searchCalculations(String searchQuery);
    
    @Query("DELETE FROM emi_calculations")
    void deleteAllCalculations();
    
    @Query("SELECT COUNT(*) FROM emi_calculations")
    int getCalculationCount();
    
    @Query("SELECT * FROM emi_calculations ORDER BY created_at DESC LIMIT :limit")
    List<EmiCalculation> getRecentCalculations(int limit);
}
