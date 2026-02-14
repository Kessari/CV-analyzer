package com.example.cvanalyzer.models;

import com.google.gson.annotations.SerializedName;

public class Experience {
    @SerializedName("job_title")
    private String jobTitle;

    @SerializedName("company")
    private String company;

    @SerializedName("start_date")
    private String startDate;

    @SerializedName("end_date")
    private String endDate;

    @SerializedName("description")
    private String description;

    public String getJobTitle() {
        return jobTitle;
    }

    public String getCompany() {
        return company;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getDescription() {
        return description;
    }
}
