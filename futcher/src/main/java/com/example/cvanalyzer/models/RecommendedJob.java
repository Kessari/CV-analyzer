package com.example.cvanalyzer.models;

/**
 * RecommendedJob - Model for job recommendations based on CV analysis
 */
public class RecommendedJob {
    
    private String jobTitle;
    private String company;
    private String location;
    private String jobType;
    private int matchPercent;
    private String salaryRange;
    private String jobDescription;
    private String applyUrl;
    
    public RecommendedJob() {
    }
    
    public RecommendedJob(String jobTitle, String company, int matchPercent) {
        this.jobTitle = jobTitle;
        this.company = company;
        this.matchPercent = matchPercent;
    }
    
    public String getJobTitle() {
        return jobTitle;
    }
    
    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }
    
    public String getCompany() {
        return company;
    }
    
    public void setCompany(String company) {
        this.company = company;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getJobType() {
        return jobType;
    }
    
    public void setJobType(String jobType) {
        this.jobType = jobType;
    }
    
    public int getMatchPercent() {
        return matchPercent;
    }
    
    public void setMatchPercent(int matchPercent) {
        this.matchPercent = Math.max(0, Math.min(100, matchPercent));
    }
    
    public String getSalaryRange() {
        return salaryRange;
    }
    
    public void setSalaryRange(String salaryRange) {
        this.salaryRange = salaryRange;
    }
    
    public String getJobDescription() {
        return jobDescription;
    }
    
    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }
    
    public String getApplyUrl() {
        return applyUrl;
    }
    
    public void setApplyUrl(String applyUrl) {
        this.applyUrl = applyUrl;
    }
    
    /**
     * Get match category for color coding
     */
    public MatchCategory getMatchCategory() {
        if (matchPercent >= 90) return MatchCategory.EXCELLENT;
        if (matchPercent >= 75) return MatchCategory.GOOD;
        if (matchPercent >= 50) return MatchCategory.AVERAGE;
        return MatchCategory.POOR;
    }
    
    public enum MatchCategory {
        EXCELLENT, GOOD, AVERAGE, POOR
    }
}
