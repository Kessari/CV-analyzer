package com.example.cvanalyzer.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * AIResponse - نموذج استجابة AI
 * 
 * Fields:
 * - weaknesses: النقاط الضعيفة
 * - improvements: اقتراحات التحسين
 * - interviewQuestions: أسئلة المقابلة المتوقعة
 * - overallFeedback: تغذية راجعة عامة
 * - score: الدرجة المحسوبة
 */
public class AIResponse {

    @SerializedName("weaknesses")
    private List<String> weaknesses;

    @SerializedName("improvements")
    private List<String> improvements;

    @SerializedName("interview_questions")
    private List<String> interviewQuestions;

    @SerializedName("overall_feedback")
    private String overallFeedback;

    @SerializedName("score")
    private int score;

    @SerializedName("status")
    private String status;

    @SerializedName("error")
    private String error;

    // Constructors
    public AIResponse() {
    }

    // Getters and Setters
    public List<String> getWeaknesses() {
        return weaknesses;
    }

    public void setWeaknesses(List<String> weaknesses) {
        this.weaknesses = weaknesses;
    }

    public List<String> getImprovements() {
        return improvements;
    }

    public void setImprovements(List<String> improvements) {
        this.improvements = improvements;
    }

    public List<String> getInterviewQuestions() {
        return interviewQuestions;
    }

    public void setInterviewQuestions(List<String> interviewQuestions) {
        this.interviewQuestions = interviewQuestions;
    }

    public String getOverallFeedback() {
        return overallFeedback;
    }

    public void setOverallFeedback(String overallFeedback) {
        this.overallFeedback = overallFeedback;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    /**
     * التحقق من نجاح الاستجابة
     */
    public boolean isSuccess() {
        return "success".equals(status) && error == null;
    }

    @Override
    public String toString() {
        return "AIResponse{" +
                "weaknesses=" + weaknesses +
                ", improvements=" + improvements +
                ", interviewQuestions=" + interviewQuestions +
                ", overallFeedback='" + overallFeedback + '\'' +
                ", score=" + score +
                ", status='" + status + '\'' +
                '}';
    }
}
