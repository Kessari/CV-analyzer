package com.example.cvanalyzer.network;

import com.example.cvanalyzer.models.AIRequest;
import com.example.cvanalyzer.models.AIResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * ApiService - واجهة API للتواصل مع الخادم الخارجي
 * 
 * Endpoints:
 * - analyzeCV: إرسال بيانات السيرة الذاتية للتحليل
 */
public interface ApiService {

    /**
     * إرسال بيانات السيرة الذاتية للتحليل بواسطة AI
     * 
     * @param request بيانات الطلب
     * @return استجابة AI
     */
    @POST("api/analyze")
    Call<AIResponse> analyzeCV(@Body AIRequest request);

    /**
     * endpoint احتياطي للاختبار
     */
    @POST("api/test")
    Call<AIResponse> testConnection();
}
