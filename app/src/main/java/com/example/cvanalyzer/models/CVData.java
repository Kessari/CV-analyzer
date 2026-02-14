package com.example.cvanalyzer.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CVData {
    @SerializedName("personal_info")
    private PersonalInfo personalInfo;

    @SerializedName("professional_title")
    private String professionalTitle;

    @SerializedName("summary")
    private String summary;

    @SerializedName("skills")
    private List<String> skills;

    @SerializedName("experience")
    private List<Experience> experience;

    @SerializedName("education")
    private List<Education> education;

    @SerializedName("languages")
    private List<String> languages;

    @SerializedName("certifications")
    private List<String> certifications;

    public PersonalInfo getPersonalInfo() {
        return personalInfo;
    }

    public String getProfessionalTitle() {
        return professionalTitle;
    }

    public String getSummary() {
        return summary;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<Experience> getExperience() {
        return experience;
    }

    public List<Education> getEducation() {
        return education;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public List<String> getCertifications() {
        return certifications;
    }
}
