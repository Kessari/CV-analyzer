package com.example.cvanalyzer.models;

import java.util.List;

/**
 * CVAnalysisResult - Comprehensive CV analysis result model
 * 
 * Contains all analysis metrics including:
 * - ATS Score
 * - Skills Match
 * - Experience Match
 * - Industry Alignment
 * - Seniority Fit
 * - Missing Keywords
 * - Suggested Improvements
 * - Recommended Jobs
 */
public class CVAnalysisResult {
    
    private int atsScore;
    private int skillsMatchPercent;
    private int experienceMatchPercent;
    private int industryAlignmentPercent;
    private int seniorityFitPercent;
    
    private List<String> missingKeywords;
    private List<String> suggestedImprovements;
    private List<RecommendedJob> recommendedJobs;
    
    private String scoreMessage;
    private String overallFeedback;
    
    public CVAnalysisResult() {
    }
    
    public int getAtsScore() {
        return atsScore;
    }
    
    public void setAtsScore(int atsScore) {
        this.atsScore = Math.max(0, Math.min(100, atsScore));
    }
    
    public int getSkillsMatchPercent() {
        return skillsMatchPercent;
    }
    
    public void setSkillsMatchPercent(int skillsMatchPercent) {
        this.skillsMatchPercent = Math.max(0, Math.min(100, skillsMatchPercent));
    }
    
    public int getExperienceMatchPercent() {
        return experienceMatchPercent;
    }
    
    public void setExperienceMatchPercent(int experienceMatchPercent) {
        this.experienceMatchPercent = Math.max(0, Math.min(100, experienceMatchPercent));
    }
    
    public int getIndustryAlignmentPercent() {
        return industryAlignmentPercent;
    }
    
    public void setIndustryAlignmentPercent(int industryAlignmentPercent) {
        this.industryAlignmentPercent = Math.max(0, Math.min(100, industryAlignmentPercent));
    }
    
    public int getSeniorityFitPercent() {
        return seniorityFitPercent;
    }
    
    public void setSeniorityFitPercent(int seniorityFitPercent) {
        this.seniorityFitPercent = Math.max(0, Math.min(100, seniorityFitPercent));
    }
    
    public List<String> getMissingKeywords() {
        return missingKeywords;
    }
    
    public void setMissingKeywords(List<String> missingKeywords) {
        this.missingKeywords = missingKeywords;
    }
    
    public List<String> getSuggestedImprovements() {
        return suggestedImprovements;
    }
    
    public void setSuggestedImprovements(List<String> suggestedImprovements) {
        this.suggestedImprovements = suggestedImprovements;
    }
    
    public List<RecommendedJob> getRecommendedJobs() {
        return recommendedJobs;
    }
    
    public void setRecommendedJobs(List<RecommendedJob> recommendedJobs) {
        this.recommendedJobs = recommendedJobs;
    }
    
    public String getScoreMessage() {
        return scoreMessage;
    }
    
    public void setScoreMessage(String scoreMessage) {
        this.scoreMessage = scoreMessage;
    }
    
    public String getOverallFeedback() {
        return overallFeedback;
    }
    
    public void setOverallFeedback(String overallFeedback) {
        this.overallFeedback = overallFeedback;
    }
    
    /**
     * Get the average score across all metrics
     */
    public int getAverageScore() {
        return (atsScore + skillsMatchPercent + experienceMatchPercent + 
                industryAlignmentPercent + seniorityFitPercent) / 5;
    }
    
    /**
     * Get score category for color coding
     */
    public ScoreCategory getScoreCategory() {
        if (atsScore >= 80) return ScoreCategory.EXCELLENT;
        if (atsScore >= 60) return ScoreCategory.GOOD;
        if (atsScore >= 40) return ScoreCategory.AVERAGE;
        return ScoreCategory.POOR;
    }
    
    public enum ScoreCategory {
        EXCELLENT, GOOD, AVERAGE, POOR
    }
}
