package com.example.cvanalyzer.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.cvanalyzer.database.AppDatabase;
import com.example.cvanalyzer.models.AnalysisResult;
import com.example.cvanalyzer.repository.AnalysisRepository;
import com.example.cvanalyzer.utils.Result;

/**
 * AnalysisViewModel - ViewModel for CV analysis state.
 */
public class AnalysisViewModel extends AndroidViewModel {

    private final AnalysisRepository analysisRepository;

    private final MutableLiveData<AnalysisResult> analysisResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // LiveData for UI State
    private final MediatorLiveData<Result<AnalysisResult>> analysisState = new MediatorLiveData<>();
    private LiveData<Result<AnalysisResult>> analysisSource;

    public AnalysisViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        analysisRepository = new AnalysisRepository(database.analysisResultDao(), database.cvDao());
    }

    /**
     * Analyze CV by ID.
     */
    public void analyzeCV(int cvId) {
        analysisState.setValue(Result.loading());

        if (analysisSource != null) {
            analysisState.removeSource(analysisSource);
        }

        analysisSource = analysisRepository.analyzeCV(cvId);
        analysisState.addSource(analysisSource, result -> {
            analysisState.setValue(result);
            if (result != null && result.isSuccess() && result.getData() != null) {
                analysisResult.setValue(result.getData());
            } else if (result != null && result.getStatus() == Result.Status.ERROR) {
                errorMessage.setValue(result.getErrorMessage());
            }
        });
    }

    /**
     * UI state for analysis (Loading / Success / Error).
     */
    public LiveData<Result<AnalysisResult>> getAnalysisState() {
        return analysisState;
    }

    /**
     * Latest analysis result.
     */
    public LiveData<AnalysisResult> getAnalysisResult() {
        return analysisResult;
    }

    /**
     * Error messages for UI.
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Load cached analysis by CV ID.
     */
    public LiveData<Result<AnalysisResult>> getAnalysisResultByCVId(int cvId) {
        return analysisRepository.getResultByCVId(cvId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        analysisRepository.shutdown();
    }
}
