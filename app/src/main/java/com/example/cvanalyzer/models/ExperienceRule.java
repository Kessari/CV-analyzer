package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "experience_rules", foreignKeys = @ForeignKey(entity = Job.class, parentColumns = "id", childColumns = "job_id", onDelete = ForeignKey.CASCADE), indices = {
        @Index("job_id") })
public class ExperienceRule {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "job_id")
    private int jobId;

    @ColumnInfo(name = "min_years")
    private int minYears;

    @ColumnInfo(name = "points")
    private int points;

    public ExperienceRule(int jobId, int minYears, int points) {
        this.jobId = jobId;
        this.minYears = minYears;
        this.points = points;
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

    public int getMinYears() {
        return minYears;
    }

    public void setMinYears(int minYears) {
        this.minYears = minYears;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }
}
