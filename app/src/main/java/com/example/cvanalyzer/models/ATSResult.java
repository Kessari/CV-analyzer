package com.example.cvanalyzer.models;

import java.util.ArrayList;
import java.util.List;

public class ATSResult {
    private int totalScore;
    private int skillsScore;
    private int experienceScore;
    private int industryScore;
    private int seniorityScore;
    private List<String> missingKeywords;
    private List<String> suggestions;

    public ATSResult() {
        this.missingKeywords = new ArrayList<>();
        this.suggestions = new ArrayList<>();
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public int getSkillsScore() {
        return skillsScore;
    }

    public void setSkillsScore(int skillsScore) {
        this.skillsScore = skillsScore;
    }

    public int getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(int experienceScore) {
        this.experienceScore = experienceScore;
    }

    public int getIndustryScore() {
        return industryScore;
    }

    public void setIndustryScore(int industryScore) {
        this.industryScore = industryScore;
    }

    public int getSeniorityScore() {
        return seniorityScore;
    }

    public void setSeniorityScore(int seniorityScore) {
        this.seniorityScore = seniorityScore;
    }

    public List<String> getMissingKeywords() {
        return missingKeywords;
    }

    public void setMissingKeywords(List<String> missingKeywords) {
        this.missingKeywords = missingKeywords;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }
}
