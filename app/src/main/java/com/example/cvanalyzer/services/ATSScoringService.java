package com.example.cvanalyzer.services;

import com.example.cvanalyzer.models.ATSResult;
import com.example.cvanalyzer.models.CVProfile;
import com.example.cvanalyzer.models.Experience;
import com.example.cvanalyzer.models.ExperienceRule;
import com.example.cvanalyzer.models.JobSkillRequirement;
import com.example.cvanalyzer.models.JobWithDetails;
import com.example.cvanalyzer.models.KeywordRequirement;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ATSScoringService {

    private static final Gson gson = new Gson();

    public static ATSResult calculateScore(CVProfile profile, JobWithDetails jobDetails) {
        ATSResult result = new ATSResult();

        if (profile == null || jobDetails == null) {
            return result;
        }

        int totalPossible = 0;
        int earnedPoints = 0;

        int skillPossible = 0;
        int skillEarned = 0;

        int expPossible = 0;
        int expEarned = 0;

        int keywordPossible = 0;
        int keywordEarned = 0;

        // 1. Parse CV Data
        List<String> cvSkills = parseSkills(profile.getJsonSkills());
        List<Experience> cvExperience = parseExperience(profile.getJsonExperience());
        String fullPdfText = (profile.getSummary() != null ? profile.getSummary() : "") + " "
                + (profile.getRawJson() != null ? profile.getRawJson() : "");
        // Note: rawPdfText would be better but using summary + rawJson for now logic

        // 2. Skill Scoring
        for (JobSkillRequirement req : jobDetails.skillRequirements) {
            totalPossible += req.getWeightPoints();
            skillPossible += req.getWeightPoints();

            boolean match = false;
            for (String cvSkill : cvSkills) {
                if (cvSkill.toLowerCase().contains(req.getSkillName().toLowerCase()) ||
                        req.getSkillName().toLowerCase().contains(cvSkill.toLowerCase())) {
                    match = true;
                    break;
                }
            }

            if (match) {
                earnedPoints += req.getWeightPoints();
                skillEarned += req.getWeightPoints();
            } else {
                result.getSuggestions().add("Missing skill: " + req.getSkillName());
            }
        }

        // 3. Experience Scoring
        int totalExpYears = calculateTotalYears(cvExperience);
        for (ExperienceRule rule : jobDetails.experienceRules) {
            totalPossible += rule.getPoints();
            expPossible += rule.getPoints();

            if (totalExpYears >= rule.getMinYears()) {
                earnedPoints += rule.getPoints();
                expEarned += rule.getPoints();
            } else {
                result.getSuggestions().add(
                        "Required experience: " + rule.getMinYears() + "+ years (You have ~" + totalExpYears + ")");
            }
        }

        // 4. Keyword Scoring
        for (KeywordRequirement req : jobDetails.keywordRequirements) {
            totalPossible += req.getWeightPoints();
            keywordPossible += req.getWeightPoints();

            if (containsKeyword(fullPdfText, cvSkills, req.getKeyword())) {
                earnedPoints += req.getWeightPoints();
                keywordEarned += req.getWeightPoints();
            } else {
                result.getMissingKeywords().add(req.getKeyword());
            }
        }

        // 5. Calculate Final Scores
        result.setTotalScore(calculatePercentage(earnedPoints, totalPossible));
        result.setSkillsScore(calculatePercentage(skillEarned, skillPossible));
        result.setExperienceScore(calculatePercentage(expEarned, expPossible));

        // Industry & Seniority - Simplified Logic
        // Industry: Keyword match ratio?
        result.setIndustryScore(result.getTotalScore()); // Placeholder match
        // Seniority: Experience match ratio?
        result.setSeniorityScore(result.getExperienceScore()); // Placeholder match

        // Add suggestion if score is low
        if (result.getTotalScore() < 50) {
            result.getSuggestions().add(0, "Consider targeting junior roles or upskilling.");
        }

        return result;
    }

    private static List<String> parseSkills(String json) {
        if (json == null)
            return new ArrayList<>();
        try {
            Type listType = new TypeToken<List<String>>() {
            }.getType();
            return gson.fromJson(json, listType);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private static List<Experience> parseExperience(String json) {
        if (json == null)
            return new ArrayList<>();
        try {
            Type listType = new TypeToken<List<Experience>>() {
            }.getType();
            return gson.fromJson(json, listType);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private static int calculateTotalYears(List<Experience> experiences) {
        if (experiences == null)
            return 0;
        int totalMonths = 0;
        // Simple logic: just count distinct years mentioned or sum them up.
        // Parsing dates "Jan 2020", "2020", "Present" is hard without a library.
        // Simplification: Assume each entry is 1 year if parsing fails?
        // No, let's try to parse Year integers.

        for (Experience exp : experiences) {
            totalMonths += parseDurationMonths(exp.getStartDate(), exp.getEndDate());
        }
        return totalMonths / 12;
    }

    private static int parseDurationMonths(String start, String end) {
        // Mock implementation for demo stability
        // Extracts first 4 digit number as year.
        int startYear = extractYear(start);
        int endYear = extractYear(end);

        if (end == null || end.toLowerCase().contains("present") || end.toLowerCase().contains("current")) {
            endYear = 2026; // Current mocked year
        }

        if (startYear > 0 && endYear > 0 && endYear >= startYear) {
            return (endYear - startYear) * 12; // Approximation
        }
        return 6; // Default 6 months if parsing fails
    }

    private static int extractYear(String dateStr) {
        if (dateStr == null)
            return 0;
        try {
            // Find 4 consecutive digits
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d{4}").matcher(dateStr);
            if (m.find()) {
                return Integer.parseInt(m.group());
            }
        } catch (Exception e) {
        }
        return 0;
    }

    private static boolean containsKeyword(String text, List<String> skills, String keyword) {
        String k = keyword.toLowerCase();
        if (text.toLowerCase().contains(k))
            return true;
        for (String s : skills) {
            if (s.toLowerCase().contains(k))
                return true;
        }
        return false;
    }

    private static int calculatePercentage(int earned, int possible) {
        if (possible == 0)
            return 0; // Avoid division by zero
        return (int) ((earned / (double) possible) * 100);
    }
}
