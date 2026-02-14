package com.example.cvanalyzer.viewmodel;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.cvanalyzer.database.AppDatabase;
import com.example.cvanalyzer.models.CV;
import com.example.cvanalyzer.models.CVProfile;
import com.example.cvanalyzer.repository.CVRepository;
import com.example.cvanalyzer.utils.Result;
import com.example.cvanalyzer.utils.SessionManager;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CVViewModel - ViewModel for CV operations.
 */
public class CVViewModel extends AndroidViewModel {

    private static final String TAG = "AI_DEBUG";

    private final CVRepository cvRepository;
    private final SessionManager sessionManager;
    private final ExecutorService executorService;

    private final MutableLiveData<Result<Integer>> saveResult = new MutableLiveData<>();
    private final MutableLiveData<Result<Boolean>> deleteResult = new MutableLiveData<>();
    private final MutableLiveData<Result<Boolean>> updateResult = new MutableLiveData<>();
    private final MutableLiveData<Result<Integer>> extractionResult = new MutableLiveData<>();

    public CVViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        cvRepository = new CVRepository(database.cvDao(), database.cvProfileDao());
        sessionManager = new SessionManager(application);
        executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Save CV.
     */
    public void saveCV(CV cv) {
        Log.d(TAG, "[STEP 0] USER ACTION — saveCV() called");
        saveResult.postValue(Result.loading());
        executorService.execute(() -> {
            int userId = sessionManager.getUserId();
            if (userId <= 0) {
                Log.d(TAG, "[STEP 0] USER ACTION — ERROR: No user session");
                // No session means save is unavailable; fail with a visible message.
                saveResult.postValue(Result.error("This feature is currently unavailable"));
                return;
            }

            cv.setUserId(userId);
            Log.d(TAG, "[STEP 0] USER ACTION — Saving CV for user ID: " + userId);
            Result<Integer> result = cvRepository.insert(cv);
            Log.d(TAG, "[STEP 0] USER ACTION — CV save result: " + (result.isSuccess() ? "SUCCESS" : "FAILURE"));
            saveResult.postValue(result);
        });
    }

    /**
     * Update CV.
     */
    public void updateCV(CV cv) {
        updateResult.postValue(Result.loading());
        executorService.execute(() -> {
            Result<Boolean> result = cvRepository.update(cv);
            updateResult.postValue(result);
        });
    }

    /**
     * Delete CV.
     */
    public void deleteCV(CV cv) {
        deleteResult.postValue(Result.loading());
        executorService.execute(() -> {
            Result<Boolean> result = cvRepository.delete(cv);
            deleteResult.postValue(result);
        });
    }

    /**
     * Extract CV profile with AI and return result for observation.
     */
    public void extractCVProfile(int cvId, String text) {
        Log.d(TAG, "[STEP 2] PROMPT PREPARATION — extractCVProfile() called for CV ID: " + cvId);
        extractionResult.postValue(Result.loading());

        executorService.execute(() -> {
            try {
                Log.d(TAG, "[STEP 2] PROMPT PREPARATION — Starting extraction in background thread");
                Result<CVProfile> result = cvRepository.extractAndSaveProfile(getApplication(), cvId, text);

                if (result.isSuccess()) {
                    Log.d(TAG, "[STEP 5] AI RESPONSE — Extraction SUCCESS");
                    Log.d(TAG, "[STEP 6] FINALIZATION — Profile extracted and saved to database");
                    extractionResult.postValue(Result.success(cvId));
                } else {
                    String errorMsg = result.getErrorMessage();
                    Log.d(TAG, "[STEP 5] AI RESPONSE — Extraction FAILURE: " + errorMsg);
                    extractionResult.postValue(Result.error(errorMsg));
                }
            } catch (Exception e) {
                Log.d(TAG, "[STEP 5] AI RESPONSE — UNEXPECTED ERROR: " + e.getMessage());
                extractionResult.postValue(Result.error("Extraction failed: " + e.getMessage()));
            }
        });
    }

    public LiveData<com.example.cvanalyzer.models.CVProfile> getProfileByCvId(int cvId) {
        return cvRepository.getProfileByCvId(cvId);
    }

    public LiveData<Result<CV>> getCVById(int cvId) {
        return cvRepository.getCVById(cvId);
    }

    public LiveData<Result<List<CV>>> getCVsByUserId() {
        int userId = sessionManager.getUserId();
        return cvRepository.getCVsByUserId(userId);
    }

    public LiveData<Result<CV>> getLatestCV() {
        int userId = sessionManager.getUserId();
        return cvRepository.getLatestCVByUserId(userId);
    }

    public LiveData<Result<Integer>> getSaveResult() {
        return saveResult;
    }

    public LiveData<Result<Boolean>> getDeleteResult() {
        return deleteResult;
    }

    public LiveData<Result<Boolean>> getUpdateResult() {
        return updateResult;
    }

    public LiveData<Result<Integer>> getExtractionResult() {
        return extractionResult;
    }

    public LiveData<List<com.example.cvanalyzer.models.Job>> getAllJobs() {
        return AppDatabase.getInstance(getApplication()).jobDao().getAllJobs();
    }

    public LiveData<List<com.example.cvanalyzer.models.JobRequirement>> getRequirementsForJob(int jobId) {
        return AppDatabase.getInstance(getApplication()).jobDao().getRequirementsForJob(jobId);
    }

    public LiveData<com.example.cvanalyzer.models.JobWithDetails> getJobWithDetails(int jobId) {
        return AppDatabase.getInstance(getApplication()).jobDao().getJobWithDetails(jobId);
    }

    public LiveData<List<com.example.cvanalyzer.models.JobWithDetails>> getAllJobsWithDetails() {
        return AppDatabase.getInstance(getApplication()).jobDao().getAllJobsWithDetails();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
