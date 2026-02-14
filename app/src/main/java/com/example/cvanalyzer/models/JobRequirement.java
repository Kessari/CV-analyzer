package com.example.cvanalyzer.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "job_requirements", foreignKeys = @ForeignKey(entity = Job.class, parentColumns = "id", childColumns = "job_id", onDelete = ForeignKey.CASCADE), indices = {
        @Index(value = "job_id") })
public class JobRequirement {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "job_id")
    private int jobId;

    @ColumnInfo(name = "requirement_text")
    private String requirementText;

    public JobRequirement(int jobId, String requirementText) {
        this.jobId = jobId;
        this.requirementText = requirementText;
    }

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

    public String getRequirementText() {
        return requirementText;
    }

    public void setRequirementText(String requirementText) {
        this.requirementText = requirementText;
    }
}
