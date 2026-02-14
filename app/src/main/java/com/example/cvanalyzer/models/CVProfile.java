package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.example.cvanalyzer.models.CV;

@Entity(tableName = "cv_profiles", indices = {
        @Index(value = "cv_id") }, foreignKeys = @ForeignKey(entity = CV.class, parentColumns = "id", childColumns = "cv_id", onDelete = ForeignKey.CASCADE))
public class CVProfile {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "cv_id")
    private int cvId;

    @ColumnInfo(name = "full_name")
    private String fullName;

    @ColumnInfo(name = "professional_title")
    private String professionalTitle;

    @ColumnInfo(name = "summary")
    private String summary;

    @ColumnInfo(name = "json_personal_info")
    private String jsonPersonalInfo;

    @ColumnInfo(name = "json_skills")
    private String jsonSkills;

    @ColumnInfo(name = "json_experience")
    private String jsonExperience;

    @ColumnInfo(name = "json_education")
    private String jsonEducation;

    @ColumnInfo(name = "json_languages")
    private String jsonLanguages;

    @ColumnInfo(name = "json_certifications")
    private String jsonCertifications;

    @ColumnInfo(name = "raw_json")
    private String rawJson;

    @ColumnInfo(name = "raw_pdf_text")
    private String rawPdfText;

    @ColumnInfo(name = "extraction_date")
    private long extractionDate;

    public CVProfile() {
        this.extractionDate = System.currentTimeMillis();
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getProfessionalTitle() {
        return professionalTitle;
    }

    public void setProfessionalTitle(String professionalTitle) {
        this.professionalTitle = professionalTitle;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getJsonPersonalInfo() {
        return jsonPersonalInfo;
    }

    public void setJsonPersonalInfo(String jsonPersonalInfo) {
        this.jsonPersonalInfo = jsonPersonalInfo;
    }

    public String getJsonSkills() {
        return jsonSkills;
    }

    public void setJsonSkills(String jsonSkills) {
        this.jsonSkills = jsonSkills;
    }

    public String getJsonExperience() {
        return jsonExperience;
    }

    public void setJsonExperience(String jsonExperience) {
        this.jsonExperience = jsonExperience;
    }

    public String getJsonEducation() {
        return jsonEducation;
    }

    public void setJsonEducation(String jsonEducation) {
        this.jsonEducation = jsonEducation;
    }

    public String getJsonLanguages() {
        return jsonLanguages;
    }

    public void setJsonLanguages(String jsonLanguages) {
        this.jsonLanguages = jsonLanguages;
    }

    public String getJsonCertifications() {
        return jsonCertifications;
    }

    public void setJsonCertifications(String jsonCertifications) {
        this.jsonCertifications = jsonCertifications;
    }

    public String getRawJson() {
        return rawJson;
    }

    public void setRawJson(String rawJson) {
        this.rawJson = rawJson;
    }

    public String getRawPdfText() {
        return rawPdfText;
    }

    public void setRawPdfText(String rawPdfText) {
        this.rawPdfText = rawPdfText;
    }

    public long getExtractionDate() {
        return extractionDate;
    }

    public void setExtractionDate(long extractionDate) {
        this.extractionDate = extractionDate;
    }
}
