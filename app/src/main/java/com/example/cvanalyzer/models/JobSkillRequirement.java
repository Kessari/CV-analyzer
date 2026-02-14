package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "job_skill_requirements", foreignKeys = @ForeignKey(entity = Job.class, parentColumns = "id", childColumns = "job_id", onDelete = ForeignKey.CASCADE), indices = {
        @Index("job_id") })
public class JobSkillRequirement {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "job_id")
    private int jobId;

    @ColumnInfo(name = "skill_name")
    private String skillName;

    @ColumnInfo(name = "weight_points")
    private int weightPoints;

    public JobSkillRequirement(int jobId, String skillName, int weightPoints) {
        this.jobId = jobId;
        this.skillName = skillName;
        this.weightPoints = weightPoints;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public int getWeightPoints() {
        return weightPoints;
    }

    public void setWeightPoints(int weightPoints) {
        this.weightPoints = weightPoints;
    }
}
