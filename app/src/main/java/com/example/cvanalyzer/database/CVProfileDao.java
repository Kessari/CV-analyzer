package com.example.cvanalyzer.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.cvanalyzer.models.CVProfile;

@Dao
public interface CVProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CVProfile profile);

    @Query("SELECT * FROM cv_profiles WHERE cv_id = :cvId ORDER BY extraction_date DESC LIMIT 1")
    LiveData<CVProfile> getProfileByCvId(int cvId);

    @Query("SELECT * FROM cv_profiles WHERE cv_id = :cvId ORDER BY extraction_date DESC LIMIT 1")
    CVProfile getProfileByCvIdSync(int cvId);

    @Query("UPDATE cv_profiles SET full_name = :name, professional_title = :title, summary = :summary, json_personal_info = :personalInfo, json_skills = :skills, json_experience = :experience WHERE id = :id")
    void updateProfileData(int id, String name, String title, String summary, String personalInfo, String skills,
            String experience);

    @Query("DELETE FROM cv_profiles WHERE cv_id = :cvId")
    void deleteByCvId(int cvId);
}
