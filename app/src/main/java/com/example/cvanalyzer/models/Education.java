package com.example.cvanalyzer.models;

import com.google.gson.annotations.SerializedName;

public class Education {
    @SerializedName("degree")
    private String degree;

    @SerializedName("institution")
    private String institution;

    @SerializedName("start_date")
    private String startDate;

    @SerializedName("end_date")
    private String endDate;

    public String getDegree() {
        return degree;
    }

    public String getInstitution() {
        return institution;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }
}
