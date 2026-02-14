package com.example.cvanalyzer.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.cvanalyzer.models.CV;
import java.util.List;

/**
 * CVDao - Data Access Object للسير الذاتية
 * 
 * Operations:
 * - Insert, Update, Delete
 * - Get CV by ID
 * - Get CVs by user ID
 * - Get all CVs
 */
@Dao
public interface CVDao {

    @Insert
    long insert(CV cv);

    @Update
    void update(CV cv);

    @Delete
    void delete(CV cv);

    @Query("SELECT * FROM cvs WHERE id = :cvId")
    LiveData<CV> getCVById(int cvId);

    @Query("SELECT * FROM cvs WHERE id = :cvId LIMIT 1")
    CV getCVByIdSync(int cvId);

    @Query("SELECT * FROM cvs WHERE user_id = :userId ORDER BY upload_date DESC")
    LiveData<List<CV>> getCVsByUserId(int userId);

    @Query("SELECT * FROM cvs ORDER BY upload_date DESC")
    LiveData<List<CV>> getAllCVs();

    @Query("SELECT * FROM cvs WHERE user_id = :userId ORDER BY upload_date DESC LIMIT 1")
    LiveData<CV> getLatestCVByUserId(int userId);

    @Query("DELETE FROM cvs WHERE user_id = :userId")
    void deleteAllCVsByUserId(int userId);

    @Query("SELECT COUNT(*) FROM cvs WHERE user_id = :userId")
    int getCVCountByUserId(int userId);
}
