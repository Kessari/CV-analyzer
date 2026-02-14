package com.example.cvanalyzer.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.cvanalyzer.models.Skill;
import java.util.List;

/**
 * SkillDao - Data Access Object للمهارات
 * 
 * Operations:
 * - Insert, Update, Delete
 * - Get skill by ID, name
 * - Get skills by category
 * - Get required skills
 */
@Dao
public interface SkillDao {

    @Insert
    long insert(Skill skill);

    @Insert
    void insertAll(List<Skill> skills);

    @Update
    void update(Skill skill);

    @Delete
    void delete(Skill skill);

    @Query("SELECT * FROM skills WHERE id = :skillId")
    LiveData<Skill> getSkillById(int skillId);

    @Query("SELECT * FROM skills WHERE name = :name LIMIT 1")
    Skill getSkillByName(String name);

    @Query("SELECT * FROM skills WHERE category = :category")
    LiveData<List<Skill>> getSkillsByCategory(String category);

    @Query("SELECT * FROM skills WHERE is_required = 1")
    LiveData<List<Skill>> getRequiredSkills();

    @Query("SELECT * FROM skills")
    LiveData<List<Skill>> getAllSkills();

    @Query("SELECT EXISTS(SELECT 1 FROM skills WHERE name = :name)")
    boolean isSkillExists(String name);

    @Query("DELETE FROM skills")
    void deleteAllSkills();
}
