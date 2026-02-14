package com.example.cvanalyzer.repository;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.example.cvanalyzer.database.CVDao;
import com.example.cvanalyzer.database.CVProfileDao;
import com.example.cvanalyzer.models.CV;
import com.example.cvanalyzer.models.CVData;
import com.example.cvanalyzer.models.CVProfile;
import com.example.cvanalyzer.models.OllamaRequest;
import com.example.cvanalyzer.models.OllamaResponse;
import com.example.cvanalyzer.network.RetrofitClient;
import com.example.cvanalyzer.utils.Result;
import com.google.gson.Gson;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.Future;
import retrofit2.Response;

/**
 * CVRepository - Repository for CVs and Extraction
 */
public class CVRepository {

    private static final String TAG = "AI_DEBUG";

    private final CVDao cvDao;
    private final CVProfileDao cvProfileDao;
    private final Gson gson = new Gson();

    public CVRepository(CVDao cvDao, CVProfileDao cvProfileDao) {
        this.cvDao = cvDao;
        this.cvProfileDao = cvProfileDao;
    }

    /**
     * Insert new CV
     */
    public Result<Integer> insert(CV cv) {
        try {
            long id = cvDao.insert(cv);
            if (id > 0) {
                return Result.success((int) id);
            }
            return Result.error("Failed to save CV");
        } catch (Exception e) {
            return Result.error("Failed to save CV");
        }
    }

    /**
     * Update CV
     */
    public Result<Boolean> update(CV cv) {
        try {
            cvDao.update(cv);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("Failed to update CV");
        }
    }

    /**
     * Delete CV
     */
    public Result<Boolean> delete(CV cv) {
        try {
            cvDao.delete(cv);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("Failed to delete CV");
        }
    }

    /**
     * Get CV by ID
     */
    public LiveData<Result<CV>> getCVById(int cvId) {
        MediatorLiveData<Result<CV>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<CV> source = cvDao.getCVById(cvId);
        result.addSource(source, cv -> {
            if (cv != null) {
                result.setValue(Result.success(cv));
            } else {
                result.setValue(Result.error("CV not found"));
            }
        });
        return result;
    }

    /**
     * Get CVs by User ID
     */
    public LiveData<Result<List<CV>>> getCVsByUserId(int userId) {
        MediatorLiveData<Result<List<CV>>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<List<CV>> source = cvDao.getCVsByUserId(userId);
        result.addSource(source, cvs -> {
            if (cvs != null) {
                result.setValue(Result.success(cvs));
            } else {
                result.setValue(Result.error("No CVs available"));
            }
        });
        return result;
    }

    /**
     * Get Latest CV by User ID
     */
    public LiveData<Result<CV>> getLatestCVByUserId(int userId) {
        MediatorLiveData<Result<CV>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<CV> source = cvDao.getLatestCVByUserId(userId);
        result.addSource(source, cv -> {
            if (cv != null) {
                result.setValue(Result.success(cv));
            } else {
                result.setValue(Result.error("No CV available"));
            }
        });
        return result;
    }

    /**
     * Extract structured data from CV (Synchronous)
     */
    public Result<CVProfile> extractAndSaveProfile(Context context, int cvId, String extractedText) {
        try {
            // Validate input parameters
            if (context == null) {
                Log.d(TAG, "[STEP 2] PROMPT PREPARATION — ERROR: Context is null");
                return Result.error("Context is null");
            }
            if (cvId <= 0) {
                Log.d(TAG, "[STEP 2] PROMPT PREPARATION — ERROR: Invalid CV ID: " + cvId);
                return Result.error("Invalid CV ID");
            }
            if (extractedText == null || extractedText.trim().isEmpty()) {
                Log.d(TAG, "[STEP 2] PROMPT PREPARATION — ERROR: Extracted text is empty");
                return Result.error("Extracted text is empty");
            }

            Log.d(TAG, "[STEP 2] PROMPT PREPARATION — Starting for CV ID: " + cvId);

            // 0. Idempotency Check
            CVProfile existingProfile = cvProfileDao.getProfileByCvIdSync(cvId);
            if (existingProfile != null) {
                Log.d(TAG, "[STEP 0] USER ACTION — Skipping extraction, profile already exists");
                return Result.success(existingProfile);
            }

            // 1. Mandatory Prompt
            String prompt = "You are an information extraction engine.\n" +
                    "Output ONLY valid JSON.\n" +
                    "No explanations. No markdown. No comments.\n" +
                    "\n" +
                    "Return this exact structure.\n" +
                    "If data is missing, use null.\n" +
                    "\n" +
                    "{\n" +
                    "  \"personal_info\": {\n" +
                    "    \"first_name\": null,\n" +
                    "    \"last_name\": null,\n" +
                    "    \"email\": null,\n" +
                    "    \"phone\": null,\n" +
                    "    \"location\": null\n" +
                    "  },\n" +
                    "  \"professional_title\": null,\n" +
                    "  \"summary\": null,\n" +
                    "  \"skills\": [],\n" +
                    "  \"experience\": [\n" +
                    "    {\n" +
                    "      \"job_title\": null,\n" +
                    "      \"company\": null,\n" +
                    "      \"start_date\": null,\n" +
                    "      \"end_date\": null,\n" +
                    "      \"description\": null\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"education\": [],\n" +
                    "  \"languages\": [],\n" +
                    "  \"certifications\": []\n" +
                    "}\n" +
                    "\n" +
                    "CV Content:\n" +
                    extractedText;

            Log.d(TAG, "[STEP 2] PROMPT PREPARATION — Prompt length: " + prompt.length() + " chars");
            Log.d(TAG, "[STEP 2] PROMPT PREPARATION — Full prompt:\n" + prompt);

            // Restore File Logging
            com.example.cvanalyzer.utils.DebugLogger.logStep1_Prompt(context, "qwen2.5-coder:3b", prompt);

            OllamaRequest request = new OllamaRequest("qwen2.5-coder:3b", prompt, false);

            // Step 3: Sending Request to AI
            Log.d(TAG, "[STEP 3] SENDING REQUEST TO AI — Sending request to AI service");
            Log.d(TAG, "[STEP 3] SENDING REQUEST TO AI — Model: qwen2.5-coder:3b");

            com.example.cvanalyzer.utils.DebugLogger.logStep2_RequestSent(context);

            // Step 4: Waiting for AI Response
            Log.d(TAG, "[STEP 4] WAITING FOR AI RESPONSE — Started waiting");

            AtomicBoolean stopTicker = new AtomicBoolean(false);
            Thread tickerThread = new Thread(() -> {
                int seconds = 0;
                while (!stopTicker.get()) {
                    try {
                        Thread.sleep(5000);
                        seconds += 5;
                        if (!stopTicker.get()) {
                            Log.d(TAG, "[STEP 4] WAITING FOR AI RESPONSE — Still waiting (" + seconds + "s)");
                            com.example.cvanalyzer.utils.DebugLogger.logStep3_Waiting(context, seconds);
                        }
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            });
            tickerThread.start();

            long startTime = System.currentTimeMillis();
            Response<OllamaResponse> response = null;
            String jsonResponse = null;

            try {
                // Execute with strict 30 second timeout
                ExecutorService executor = Executors.newSingleThreadExecutor();
                Future<Response<OllamaResponse>> future = executor
                        .submit(() -> RetrofitClient.getApiService().generate(request).execute());

                try {
                    response = future.get(300, TimeUnit.SECONDS);
                    Log.d(TAG, "[STEP 4] WAITING FOR AI RESPONSE — Response received within 5 minutes");
                } catch (java.util.concurrent.TimeoutException te) {
                    future.cancel(true);
                    Log.d(TAG, "[STEP 4] WAITING FOR AI RESPONSE — AI TIMEOUT — Request aborted after 5 minutes");
                    com.example.cvanalyzer.utils.DebugLogger.logStep4_Timeout(context);
                    stopTicker.set(true);
                    executor.shutdownNow();
                    return Result.error("AI TIMEOUT");
                } finally {
                    executor.shutdownNow();
                }

            } catch (Exception e) {
                stopTicker.set(true);
                Log.d(TAG, "[STEP 4] WAITING FOR AI RESPONSE — ERROR: " + e.getMessage());
                com.example.cvanalyzer.utils.DebugLogger.logStep4_Failure(context, e.getMessage());
                return Result.error("AI Execution Failed: " + e.getMessage());
            }

            stopTicker.set(true);
            long duration = System.currentTimeMillis() - startTime;

            if (response == null || !response.isSuccessful() || response.body() == null) {
                Log.d(TAG, "[STEP 4] WAITING FOR AI RESPONSE — ERROR: Service unavailable or empty body");
                com.example.cvanalyzer.utils.DebugLogger.logStep4_Failure(context, "Service Unavailable or Empty Body");
                return Result.error("AI Service Unavailable.");
            }

            jsonResponse = response.body().getResponse();
            Log.d(TAG, "[STEP 5] AI RESPONSE — Response received");
            Log.d(TAG, "[STEP 5] AI RESPONSE — Duration: " + duration + "ms");
            Log.d(TAG, "[STEP 5] AI RESPONSE — Full raw response:\n" + jsonResponse);

            com.example.cvanalyzer.utils.DebugLogger.logStep4_Response(context, duration, jsonResponse);

            if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
                Log.d(TAG, "[STEP 5] AI RESPONSE — ERROR: Empty response from AI");
                com.example.cvanalyzer.utils.DebugLogger.logStep5_Parsing(context, false, "Empty JSON response");
                return Result.error("Empty response from AI.");
            }

            // Parse JSON
            String cleanJson = jsonResponse.trim();
            if (cleanJson.startsWith("```json")) {
                cleanJson = cleanJson.substring(7);
            }
            if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.substring(3);
            }
            if (cleanJson.endsWith("```")) {
                cleanJson = cleanJson.substring(0, cleanJson.length() - 3);
            }

            CVData data = null;
            try {
                data = gson.fromJson(cleanJson.trim(), CVData.class);
                Log.d(TAG, "[STEP 5] AI RESPONSE — JSON parsing SUCCESS");
                com.example.cvanalyzer.utils.DebugLogger.logStep5_Parsing(context, true, "Success");
            } catch (Exception e) {
                Log.d(TAG, "[STEP 5] AI RESPONSE — JSON parsing ERROR: " + e.getMessage());
                com.example.cvanalyzer.utils.DebugLogger.logStep5_Parsing(context, false,
                        "JSON Parse Error: " + e.getMessage());
                // Continue with null data
            }

            // Map to Entity
            CVProfile profile = new CVProfile();
            profile.setCvId(cvId);
            profile.setRawJson(cleanJson);
            profile.setRawPdfText(extractedText);

            if (data != null) {
                if (data.getPersonalInfo() != null) {
                    profile.setFullName(data.getPersonalInfo().getFullName());
                    profile.setJsonPersonalInfo(gson.toJson(data.getPersonalInfo()));
                }
                profile.setProfessionalTitle(data.getProfessionalTitle());
                profile.setSummary(data.getSummary());
                profile.setJsonSkills(gson.toJson(data.getSkills()));
                profile.setJsonExperience(gson.toJson(data.getExperience()));
                profile.setJsonEducation(gson.toJson(data.getEducation()));
                profile.setJsonLanguages(gson.toJson(data.getLanguages()));
                profile.setJsonCertifications(gson.toJson(data.getCertifications()));
            }

            // Save to DB
            cvProfileDao.insert(profile);
            Log.d(TAG, "[STEP 6] FINALIZATION — Profile saved to database for CV ID: " + cvId);

            // Step 6: Final Status
            Log.d(TAG, "[STEP 6] FINALIZATION — SUCCESS");
            Log.d(TAG, "[STEP 6] FINALIZATION — Loading indicator STOPPED");
            Log.d(TAG, "[STEP 6] FINALIZATION — UI updated with success state");

            com.example.cvanalyzer.utils.DebugLogger.logStep6_Final(context, true, true, false);

            return Result.success(profile);
        } catch (Exception e) {
            Log.d(TAG, "[STEP 6] FINALIZATION — UNEXPECTED ERROR: " + e.getMessage());
            Log.d(TAG, "[STEP 6] FINALIZATION — Loading indicator STOPPED");
            Log.d(TAG, "[STEP 6] FINALIZATION — UI updated with error state");
            com.example.cvanalyzer.utils.DebugLogger.logStep6_Final(context, false, false, false);
            return Result.error("Extraction Failed: " + e.getMessage());
        }
    }

    /**
     * Get CV Profile by CV ID
     */
    public LiveData<CVProfile> getProfileByCvId(int cvId) {
        return cvProfileDao.getProfileByCvId(cvId);
    }
}
