package com.example.cvanalyzer.network;

import java.util.concurrent.TimeUnit;
import com.example.cvanalyzer.utils.Constants;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "http://10.0.2.2:11434/";
    private static Retrofit retrofit = null;

    public static OllamaApiService getApiService() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            // Avoid logging sensitive content from CVs in production
            logging.setLevel(HttpLoggingInterceptor.Level.NONE);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(Constants.API_TIMEOUT, TimeUnit.SECONDS)
                    .readTimeout(Constants.API_TIMEOUT, TimeUnit.SECONDS)
                    .writeTimeout(Constants.API_TIMEOUT, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(OllamaApiService.class);
    }
}
