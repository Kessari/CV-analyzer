package com.example.cvanalyzer.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.cvanalyzer.models.Job;
import com.example.cvanalyzer.models.JobRequirement;
import java.util.List;

@Dao
public interface JobDao {
    @Insert
    long insertJob(Job job);

    @Insert
    long insertRequirement(JobRequirement requirement);

    @Query("SELECT * FROM jobs")
    LiveData<List<Job>> getAllJobs();

    @Query("SELECT * FROM jobs")
    List<Job> getAllJobsSync();

    @Query("SELECT * FROM job_requirements WHERE job_id = :jobId")
    LiveData<List<JobRequirement>> getRequirementsForJob(int jobId);

    @Query("DELETE FROM jobs")
    void deleteAllJobs();

    @Query("DELETE FROM job_requirements")
    void deleteAllRequirements();

    // ATS Scoring Methods
    @Insert
    void insertJobSkill(com.example.cvanalyzer.models.JobSkillRequirement skill);

    @Insert
    void insertExperienceRule(com.example.cvanalyzer.models.ExperienceRule rule);

    @Insert
    void insertKeyword(com.example.cvanalyzer.models.KeywordRequirement keyword);

    @Query("DELETE FROM job_skill_requirements")
    void deleteAllJobSkills();

    @Query("DELETE FROM experience_rules")
    void deleteAllExperienceRules();

    @Query("DELETE FROM keyword_requirements")
    void deleteAllKeywords();

    @Query("SELECT * FROM job_skill_requirements WHERE job_id = :jobId")
    List<com.example.cvanalyzer.models.JobSkillRequirement> getJobSkills(int jobId);

    @Query("SELECT * FROM experience_rules WHERE job_id = :jobId")
    List<com.example.cvanalyzer.models.ExperienceRule> getExperienceRules(int jobId);

    @Query("SELECT * FROM keyword_requirements WHERE job_id = :jobId")
    List<com.example.cvanalyzer.models.KeywordRequirement> getKeywords(int jobId);

    // For Recommendation Engine (Get all data for all jobs)
    @androidx.room.Transaction
    @Query("SELECT * FROM jobs WHERE id = :jobId")
    LiveData<com.example.cvanalyzer.models.JobWithDetails> getJobWithDetails(int jobId);

    @androidx.room.Transaction
    @Query("SELECT * FROM jobs")
    LiveData<List<com.example.cvanalyzer.models.JobWithDetails>> getAllJobsWithDetails();
}
