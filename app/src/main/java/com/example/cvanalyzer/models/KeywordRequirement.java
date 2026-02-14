package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "keyword_requirements", foreignKeys = @ForeignKey(entity = Job.class, parentColumns = "id", childColumns = "job_id", onDelete = ForeignKey.CASCADE), indices = {
        @Index("job_id") })
public class KeywordRequirement {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "job_id")
    private int jobId;

    @ColumnInfo(name = "keyword")
    private String keyword;

    @ColumnInfo(name = "weight_points")
    private int weightPoints;

    public KeywordRequirement(int jobId, String keyword, int weightPoints) {
        this.jobId = jobId;
        this.keyword = keyword;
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

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public int getWeightPoints() {
        return weightPoints;
    }

    public void setWeightPoints(int weightPoints) {
        this.weightPoints = weightPoints;
    }
}
