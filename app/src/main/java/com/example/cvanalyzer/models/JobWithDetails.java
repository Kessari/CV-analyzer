package com.example.cvanalyzer.models;

import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.List;

public class JobWithDetails {
    @Embedded
    public Job job;

    @Relation(parentColumn = "id", entityColumn = "job_id")
    public List<JobRequirement> requirements;

    @Relation(parentColumn = "id", entityColumn = "job_id")
    public List<JobSkillRequirement> skillRequirements;

    @Relation(parentColumn = "id", entityColumn = "job_id")
    public List<ExperienceRule> experienceRules;

    @Relation(parentColumn = "id", entityColumn = "job_id")
    public List<KeywordRequirement> keywordRequirements;
}
