package com.example.cvanalyzer.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OllamaRequest {
    @SerializedName("model")
    private String model;

    @SerializedName("prompt")
    private String prompt;

    @SerializedName("stream")
    private boolean stream;

    public OllamaRequest(String model, String prompt, boolean stream) {
        this.model = model;
        this.prompt = prompt;
        this.stream = stream;
    }

    // Getters and Setters
}
