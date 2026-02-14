package com.example.cvanalyzer.models;

import com.google.gson.annotations.SerializedName;

public class OllamaResponse {
    @SerializedName("response")
    private String response;

    @SerializedName("done")
    private boolean done;

    public String getResponse() {
        return response;
    }

    public boolean isDone() {
        return done;
    }
}
