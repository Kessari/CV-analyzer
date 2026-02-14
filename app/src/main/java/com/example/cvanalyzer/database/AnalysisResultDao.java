package com.example.cvanalyzer.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.cvanalyzer.models.AnalysisResult;
import java.util.List;

/**
 * AnalysisResultDao - Data Access Object لنتائج التحليل
 * 
 * Operations:
 * - Insert, Update, Delete
 * - Get result by ID
 * - Get results by CV ID
 * - Get all results
 */
@Dao
public interface AnalysisResultDao {

    @Insert
    long insert(AnalysisResult analysisResult);

    @Update
    void update(AnalysisResult analysisResult);

    @Delete
    void delete(AnalysisResult analysisResult);

    @Query("SELECT * FROM analysis_results WHERE id = :resultId")
    LiveData<AnalysisResult> getResultById(int resultId);

    @Query("SELECT * FROM analysis_results WHERE cv_id = :cvId LIMIT 1")
    LiveData<AnalysisResult> getResultByCVId(int cvId);

    @Query("SELECT * FROM analysis_results WHERE cv_id = :cvId ORDER BY analysis_date DESC LIMIT 1")
    AnalysisResult getLatestResultByCVIdSync(int cvId);

    @Query("SELECT * FROM analysis_results ORDER BY analysis_date DESC")
    LiveData<List<AnalysisResult>> getAllResults();

    @Query("DELETE FROM analysis_results WHERE cv_id = :cvId")
    void deleteResultsByCVId(int cvId);

    @Query("SELECT COUNT(*) FROM analysis_results")
    int getResultCount();
}
