package com.example.cvanalyzer.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.cvanalyzer.database.AnalysisResultDao;
import com.example.cvanalyzer.database.CVDao;
import com.example.cvanalyzer.models.AnalysisResult;
import com.example.cvanalyzer.models.CV;
import com.example.cvanalyzer.models.OllamaRequest;
import com.example.cvanalyzer.models.OllamaResponse;
import com.example.cvanalyzer.network.OllamaApiService;
import com.example.cvanalyzer.network.RetrofitClient;
import com.example.cvanalyzer.utils.PdfUtils;
import com.example.cvanalyzer.utils.Result;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalysisRepository {

    private final AnalysisResultDao analysisResultDao;
    private final CVDao cvDao;
    private final OllamaApiService apiService;
    private final ExecutorService executorService;

    // Required skills (existing list moved here to keep ViewModel free of business logic)
    private final List<String> requiredSkills = Arrays.asList(
            "Java", "Kotlin", "Android", "SQLite", "Room", "Retrofit",
            "Git", "REST API", "JSON", "XML", "MVVM", "OOP");

    public AnalysisRepository(AnalysisResultDao analysisResultDao, CVDao cvDao) {
        this.analysisResultDao = analysisResultDao;
        this.cvDao = cvDao;
        this.apiService = RetrofitClient.getApiService();
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Analyze CV and return unified Result wrapper.
     */
    public LiveData<Result<AnalysisResult>> analyzeCV(int cvId) {
        MutableLiveData<Result<AnalysisResult>> liveData = new MutableLiveData<>();
        liveData.setValue(Result.loading());

        executorService.execute(() -> {
            if (cvId <= 0) {
                liveData.postValue(Result.error("This feature is currently unavailable"));
                return;
            }

            CV cv = cvDao.getCVByIdSync(cvId);
            if (cv == null || cv.getExtractedText() == null || cv.getExtractedText().trim().isEmpty()) {
                liveData.postValue(Result.error("This feature is currently unavailable"));
                return;
            }

            List<String> foundSkills = PdfUtils.extractSkills(cv.getExtractedText(), requiredSkills);
            List<String> missingSkills = new ArrayList<>(requiredSkills);
            missingSkills.removeAll(foundSkills);
            int score = PdfUtils.calculateMatchScore(foundSkills, requiredSkills);

            String prompt = buildPrompt(cv.getExtractedText(), foundSkills, missingSkills);
            // Local Ollama request (emulator uses 10.0.2.2 via RetrofitClient).
            OllamaRequest request = new OllamaRequest("deepseek-r1", prompt, false);

            apiService.generate(request).enqueue(new Callback<OllamaResponse>() {
                @Override
                public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                    if (!response.isSuccessful() || response.body() == null
                            || response.body().getResponse() == null) {
                        loadCachedResult(cvId, liveData,
                                "AI service returned an invalid response.");
                        return;
                    }

                    String rawResponse = response.body().getResponse();
                    executorService.execute(() -> {
                        try {
                            AnalysisResult parsed = parseAnalysisResult(cvId, foundSkills, missingSkills, score,
                                    rawResponse);
                            if (parsed == null) {
                                loadCachedResult(cvId, liveData,
                                        "AI response could not be parsed.");
                                return;
                            }

                            long id = analysisResultDao.insert(parsed);
                            if (id > 0) {
                                parsed.setId((int) id);
                                liveData.postValue(Result.success(parsed));
                            } else {
                                loadCachedResult(cvId, liveData,
                                        "Failed to save analysis result.");
                            }
                        } catch (Exception e) {
                            loadCachedResult(cvId, liveData,
                                    "AI response could not be processed.");
                        }
                    });
                }

                @Override
                public void onFailure(Call<OllamaResponse> call, Throwable t) {
                    loadCachedResult(cvId, liveData,
                            "AI service is unavailable.");
                }
            });
        });

        return liveData;
    }

    private String buildPrompt(String extractedText, List<String> foundSkills, List<String> missingSkills) {
        String found = foundSkills == null ? "" : String.join(", ", foundSkills);
        String missing = missingSkills == null ? "" : String.join(", ", missingSkills);
        return "Act as a Senior HR. Analyze this CV text:\n" + extractedText +
                "\n\nRequired Skills: " + found +
                "\nMissing Skills: " + missing +
                "\n\nProvide JSON output with fields: score (0-100), overallFeedback, weaknesses (list), improvements (list), interviewQuestions (list).";
    }

    private AnalysisResult parseAnalysisResult(int cvId, List<String> foundSkills, List<String> missingSkills,
            int score, String rawResponse) {
        String jsonString = extractJson(rawResponse);
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return null;
        }

        JsonObject json = new Gson().fromJson(jsonString, JsonObject.class);
        if (json == null) {
            return null;
        }

        AnalysisResult result = new AnalysisResult();
        result.setCvId(cvId);
        result.setSkillsFound(foundSkills == null ? "" : String.join(", ", foundSkills));
        result.setSkillsMissing(missingSkills == null ? "" : String.join(", ", missingSkills));
        result.setScore(readInt(json, "score", score));
        result.setFeedback(readString(json, "overallFeedback", "Analysis completed."));
        result.setWeaknesses(readListAsText(json, "weaknesses"));
        result.setImprovements(readListAsText(json, "improvements"));
        result.setInterviewQuestions(readListAsPipe(json, "interviewQuestions"));
        return result;
    }

    private int readInt(JsonObject json, String key, int fallback) {
        try {
            if (json.has(key) && !json.get(key).isJsonNull()) {
                return json.get(key).getAsInt();
            }
        } catch (Exception ignored) {
            // Use fallback
        }
        return fallback;
    }

    private String readString(JsonObject json, String key, String fallback) {
        try {
            if (json.has(key) && !json.get(key).isJsonNull()) {
                return json.get(key).getAsString();
            }
        } catch (Exception ignored) {
            // Use fallback
        }
        return fallback;
    }

    private String readListAsText(JsonObject json, String key) {
        if (!json.has(key) || json.get(key).isJsonNull()) {
            return "";
        }

        JsonElement element = json.get(key);
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            List<String> parts = new ArrayList<>();
            for (JsonElement item : array) {
                if (item != null && !item.isJsonNull()) {
                    parts.add(item.getAsString());
                }
            }
            return String.join("\n- ", parts);
        }

        return element.getAsString();
    }

    private String readListAsPipe(JsonObject json, String key) {
        if (!json.has(key) || json.get(key).isJsonNull()) {
            return "";
        }

        JsonElement element = json.get(key);
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            List<String> parts = new ArrayList<>();
            for (JsonElement item : array) {
                if (item != null && !item.isJsonNull()) {
                    parts.add(item.getAsString());
                }
            }
            return String.join("|", parts);
        }

        return element.getAsString();
    }

    private void loadCachedResult(int cvId, MutableLiveData<Result<AnalysisResult>> liveData, String reason) {
        executorService.execute(() -> {
            AnalysisResult cached = analysisResultDao.getLatestResultByCVIdSync(cvId);
            if (cached != null) {
                // Offline fallback: show cached data with a clear message.
                liveData.postValue(Result.success(cached,
                        "Showing cached analysis because the AI service is unavailable."));
            } else {
                String message = "This feature is currently unavailable";
                if (reason != null && !reason.trim().isEmpty()) {
                    message = message + ". " + reason;
                }
                liveData.postValue(Result.error(message));
            }
        });
    }

    private String extractJson(String text) {
        if (text == null) {
            return null;
        }
        int start = text.indexOf("{");
        int end = text.lastIndexOf("}");
        if (start != -1 && end != -1 && end > start) {
            return text.substring(start, end + 1);
        }
        return null;
    }

    public Result<Integer> insert(AnalysisResult analysisResult) {
        try {
            long id = analysisResultDao.insert(analysisResult);
            if (id > 0) {
                return Result.success((int) id);
            }
            return Result.error("Failed to save analysis result");
        } catch (Exception e) {
            return Result.error("Failed to save analysis result");
        }
    }

    public Result<Boolean> update(AnalysisResult analysisResult) {
        try {
            analysisResultDao.update(analysisResult);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("Failed to update analysis result");
        }
    }

    public Result<Boolean> delete(AnalysisResult analysisResult) {
        try {
            analysisResultDao.delete(analysisResult);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("Failed to delete analysis result");
        }
    }

    public LiveData<Result<AnalysisResult>> getResultById(int resultId) {
        MediatorLiveData<Result<AnalysisResult>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<AnalysisResult> source = analysisResultDao.getResultById(resultId);
        result.addSource(source, analysisResult -> {
            if (analysisResult != null) {
                result.setValue(Result.success(analysisResult));
            } else {
                result.setValue(Result.error("Analysis result not found"));
            }
        });
        return result;
    }

    public LiveData<Result<AnalysisResult>> getResultByCVId(int cvId) {
        MediatorLiveData<Result<AnalysisResult>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<AnalysisResult> source = analysisResultDao.getResultByCVId(cvId);
        result.addSource(source, analysisResult -> {
            if (analysisResult != null) {
                result.setValue(Result.success(analysisResult));
            } else {
                result.setValue(Result.error("Analysis result not found"));
            }
        });
        return result;
    }

    public LiveData<Result<List<AnalysisResult>>> getAllResults() {
        MediatorLiveData<Result<List<AnalysisResult>>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<List<AnalysisResult>> source = analysisResultDao.getAllResults();
        result.addSource(source, analysisResults -> {
            if (analysisResults != null) {
                result.setValue(Result.success(analysisResults));
            } else {
                result.setValue(Result.error("No analysis results available"));
            }
        });
        return result;
    }

    public Result<Boolean> deleteResultsByCVId(int cvId) {
        try {
            analysisResultDao.deleteResultsByCVId(cvId);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("Failed to delete analysis results");
        }
    }

    public Result<Integer> getResultCount() {
        try {
            return Result.success(analysisResultDao.getResultCount());
        } catch (Exception e) {
            return Result.error("Failed to load analysis count");
        }
    }

    public void shutdown() {
        executorService.shutdown();
    }
}
