package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "interview_questions", foreignKeys = @ForeignKey(entity = Job.class, parentColumns = "id", childColumns = "job_id", onDelete = ForeignKey.CASCADE), indices = @Index(value = "job_id"))
public class InterviewQuestion {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "job_id")
    private int jobId;

    @ColumnInfo(name = "question_text")
    private String questionText;

    @ColumnInfo(name = "answer_text")
    private String answerText;

    @ColumnInfo(name = "tip_text")
    private String tipText;

    public InterviewQuestion(int jobId, String questionText, String answerText, String tipText) {
        this.jobId = jobId;
        this.questionText = questionText;
        this.answerText = answerText;
        this.tipText = tipText;
    }

    // Getters & Setters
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

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }

    public String getTipText() {
        return tipText;
    }

    public void setTipText(String tipText) {
        this.tipText = tipText;
    }
}
