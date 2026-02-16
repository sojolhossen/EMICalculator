package com.axnovaxx.emicalculator.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface CalculationHistoryDao {
    
    @Query("SELECT * FROM calculation_history ORDER BY created_at DESC")
    List<CalculationHistory> getAllHistory();
    
    @Insert
    void insert(CalculationHistory history);
    
    @Delete
    void delete(CalculationHistory history);
    
    @Query("DELETE FROM calculation_history")
    void deleteAll();
    
    @Query("DELETE FROM calculation_history WHERE id = :id")
    void deleteById(int id);
    
    @Query("SELECT COUNT(*) FROM calculation_history")
    int getCount();
}
