package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * AnalysisResult Entity - جدول نتائج التحليل
 * 
 * Fields:
 * - id: معرف فريد
 * - cvId: معرف السيرة الذاتية (Foreign Key)
 * - skillsFound: المهارات الموجودة
 * - skillsMissing: المهارات المفقودة
 * - score: الدرجة
 * - feedback: تغذية راجعة عامة
 * - weaknesses: النقاط الضعيفة
 * - improvements: اقتراحات التحسين
 * - interviewQuestions: أسئلة المقابلة المتوقعة
 * - analysisDate: تاريخ التحليل
 */
@Entity(tableName = "analysis_results",
        indices = {@Index(value = "cv_id")},
        foreignKeys = @ForeignKey(
                entity = CV.class,
                parentColumns = "id",
                childColumns = "cv_id",
                onDelete = ForeignKey.CASCADE
        ))
public class AnalysisResult {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "cv_id")
    private int cvId;

    @ColumnInfo(name = "skills_found")
    private String skillsFound;

    @ColumnInfo(name = "skills_missing")
    private String skillsMissing;

    @ColumnInfo(name = "score")
    private int score;

    @ColumnInfo(name = "feedback")
    private String feedback;

    @ColumnInfo(name = "weaknesses")
    private String weaknesses;

    @ColumnInfo(name = "improvements")
    private String improvements;

    @ColumnInfo(name = "interview_questions")
    private String interviewQuestions;

    @ColumnInfo(name = "analysis_date")
    private long analysisDate;

    // Constructors
    public AnalysisResult() {
        this.analysisDate = System.currentTimeMillis();
        this.score = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCvId() {
        return cvId;
    }

    public void setCvId(int cvId) {
        this.cvId = cvId;
    }

    public String getSkillsFound() {
        return skillsFound;
    }

    public void setSkillsFound(String skillsFound) {
        this.skillsFound = skillsFound;
    }

    public String getSkillsMissing() {
        return skillsMissing;
    }

    public void setSkillsMissing(String skillsMissing) {
        this.skillsMissing = skillsMissing;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getWeaknesses() {
        return weaknesses;
    }

    public void setWeaknesses(String weaknesses) {
        this.weaknesses = weaknesses;
    }

    public String getImprovements() {
        return improvements;
    }

    public void setImprovements(String improvements) {
        this.improvements = improvements;
    }

    public String getInterviewQuestions() {
        return interviewQuestions;
    }

    public void setInterviewQuestions(String interviewQuestions) {
        this.interviewQuestions = interviewQuestions;
    }

    public long getAnalysisDate() {
        return analysisDate;
    }

    public void setAnalysisDate(long analysisDate) {
        this.analysisDate = analysisDate;
    }

    @Override
    public String toString() {
        return "AnalysisResult{" +
                "id=" + id +
                ", cvId=" + cvId +
                ", score=" + score +
                ", analysisDate=" + analysisDate +
                '}';
    }
}
