package com.example.cvanalyzer.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * AIRequest - نموذج طلب AI
 * 
 * Fields:
 * - skillsFound: المهارات الموجودة
 * - skillsMissing: المهارات المفقودة
 * - experienceLevel: مستوى الخبرة
 * - jobRole: الدور الوظيفي
 * - education: التعليم
 * - yearsExperience: سنوات الخبرة
 */
public class AIRequest {

    @SerializedName("skills_found")
    private List<String> skillsFound;

    @SerializedName("skills_missing")
    private List<String> skillsMissing;

    @SerializedName("experience_level")
    private String experienceLevel;

    @SerializedName("job_role")
    private String jobRole;

    @SerializedName("education")
    private String education;

    @SerializedName("years_experience")
    private int yearsExperience;

    @SerializedName("score")
    private int score;

    // Constructors
    public AIRequest() {
    }

    public AIRequest(List<String> skillsFound, List<String> skillsMissing,
            String experienceLevel, String jobRole) {
        this.skillsFound = skillsFound;
        this.skillsMissing = skillsMissing;
        this.experienceLevel = experienceLevel;
        this.jobRole = jobRole;
    }

    // Getters and Setters
    public List<String> getSkillsFound() {
        return skillsFound;
    }

    public void setSkillsFound(List<String> skillsFound) {
        this.skillsFound = skillsFound;
    }

    public List<String> getSkillsMissing() {
        return skillsMissing;
    }

    public void setSkillsMissing(List<String> skillsMissing) {
        this.skillsMissing = skillsMissing;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public int getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(int yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "AIRequest{" +
                "skillsFound=" + skillsFound +
                ", skillsMissing=" + skillsMissing +
                ", experienceLevel='" + experienceLevel + '\'' +
                ", jobRole='" + jobRole + '\'' +
                ", education='" + education + '\'' +
                ", yearsExperience=" + yearsExperience +
                '}';
    }
}
