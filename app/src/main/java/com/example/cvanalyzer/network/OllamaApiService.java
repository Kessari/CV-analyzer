package com.example.cvanalyzer.network;

import com.example.cvanalyzer.models.OllamaRequest;
import com.example.cvanalyzer.models.OllamaResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OllamaApiService {
    @POST("api/generate")
    Call<OllamaResponse> generate(@Body OllamaRequest request);
}
