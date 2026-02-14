package com.example.cvanalyzer.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.databinding.FragmentUploadCvBinding;
import com.example.cvanalyzer.models.CV;
import com.example.cvanalyzer.utils.PdfUtils;
import com.example.cvanalyzer.viewmodel.CVViewModel;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * UploadCVFragment - handles PDF selection and saving.
 */
public class UploadCVFragment extends Fragment {

    private static final String TAG = "AI_DEBUG";

    private FragmentUploadCvBinding binding;
    private CVViewModel cvViewModel;
    private Uri selectedPdfUri;
    private String extractedText = "";
    private String currentFileName = "";
    private final ExecutorService pdfExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<Intent> pdfPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedPdfUri = result.getData().getData();
                    if (selectedPdfUri != null) {
                        try {
                            int flags = result.getData().getFlags()
                                    & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            requireContext().getContentResolver()
                                    .takePersistableUriPermission(selectedPdfUri, flags);
                        } catch (SecurityException | IllegalArgumentException e) {
                            Log.d(TAG, "Could not take persistable URI permission: " + e.getMessage());
                            // Best effort; continue without persistable permission.
                        }
                    }
                    handleSelectedPdf();
                }
            });

    public UploadCVFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        binding = FragmentUploadCvBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cvViewModel = new ViewModelProvider(this).get(CVViewModel.class);

        // Bind to new UI elements
        binding.uploadZone.setOnClickListener(v -> pickPdfFile());
        binding.btnBack.setOnClickListener(v -> navigateToHome());

        observeSaveResult();
        observeExtractionResult();
    }

    private void pickPdfFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        pdfPickerLauncher.launch(intent);
    }

    private void handleSelectedPdf() {
        if (selectedPdfUri == null || binding == null) {
            Log.d(TAG, "[STEP 0] USER ACTION — Early exit: selectedPdfUri or binding is null");
            return;
        }

        android.content.Context context = getContext();
        if (context == null) {
            Log.d(TAG, "[STEP 0] USER ACTION — Early exit: context is null");
            showLoading(false);
            return;
        }

        Log.d(TAG, "[STEP 0] USER ACTION — CV upload started");

        extractedText = "";
        showLoading(true);

        // Read and parse PDF off the main thread to avoid ANR.
        pdfExecutor.execute(() -> {
            try {
                com.example.cvanalyzer.utils.DebugLogger.logStep0_Start(context);

                String fileName = PdfUtils.getFileName(context, selectedPdfUri);
                currentFileName = fileName; // Store for later
                Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — Started for file: " + fileName);

                String text = PdfUtils.extractTextFromPdf(context, selectedPdfUri);

                if (text == null || text.trim().isEmpty()) {
                    Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — FAILED: Text is null or empty");
                    com.example.cvanalyzer.utils.DebugLogger.logStep0_PDF(context, fileName, "[EMPTY/NULL]");
                    extractedText = "";
                    mainHandler.post(() -> {
                        if (binding != null && getContext() != null) {
                            showLoading(false);
                            Toast.makeText(requireContext(), R.string.error_reading_pdf, Toast.LENGTH_LONG).show();
                        }
                    });
                    return;
                }

                int textLength = text.length();
                int lines = text.split("\\r\\n|\\r|\\n").length;
                String first500Chars = text.length() > 500 ? text.substring(0, 500) : text;

                Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — SUCCESS");
                Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — Length: " + textLength + " chars");
                Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — Lines: " + lines);
                Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — First 500 chars:\n" + first500Chars);

                com.example.cvanalyzer.utils.DebugLogger.logStep0_PDF(context, fileName, text);

                // Strict Validation
                if (text.length() < 200) {
                    Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — FAILED: Text too short (<200 chars)");
                    extractedText = "";
                    mainHandler.post(() -> {
                        if (binding != null && getContext() != null) {
                            showLoading(false);
                            Toast.makeText(requireContext(), "PDF too short (<200 chars). Analysis Aborted.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                    return;
                }

                final String finalText = text;
                mainHandler.post(() -> {
                    if (binding != null) {
                        extractedText = finalText;
                        // Auto-start analysis
                        analyzeCV();
                    }
                });
            } catch (IOException e) {
                Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — FAILED: " + e.getMessage());
                extractedText = "";
                mainHandler.post(() -> {
                    if (binding != null && getContext() != null) {
                        showLoading(false);
                        Toast.makeText(requireContext(), R.string.error_reading_pdf, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                Log.d(TAG, "[STEP 1] PDF TO TEXT EXTRACTION — UNEXPECTED ERROR: " + e.getMessage());
                extractedText = "";
                mainHandler.post(() -> {
                    if (binding != null && getContext() != null) {
                        showLoading(false);
                        Toast.makeText(requireContext(), R.string.error_reading_pdf, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void analyzeCV() {
        if (selectedPdfUri == null || extractedText.isEmpty()) {
            Log.d(TAG, "[STEP 0] USER ACTION — FAILED: No PDF selected or text extracted");
            if (getContext() != null) {
                Toast.makeText(requireContext(), R.string.error_no_pdf_selected, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        Log.d(TAG, "[STEP 0] USER ACTION — Analyze CV button pressed (Auto)");
        showLoading(true);

        CV cv = new CV();
        cv.setFilePath(selectedPdfUri.toString());
        cv.setFileName(currentFileName);
        cv.setExtractedText(extractedText);
        cv.setUploadDate(System.currentTimeMillis());

        Log.d(TAG, "[STEP 0] USER ACTION — Saving CV to database");
        cvViewModel.saveCV(cv);
    }

    private void observeSaveResult() {
        cvViewModel.getSaveResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) {
                Log.d(TAG, "[STEP 0] USER ACTION — Save result is null");
                showLoading(false);
                if (getContext() != null) {
                    Toast.makeText(requireContext(), R.string.feature_unavailable, Toast.LENGTH_LONG).show();
                }
                return;
            }

            if (result.isLoading()) {
                Log.d(TAG, "[STEP 0] USER ACTION — Saving CV in progress...");
                showLoading(true);
                return;
            }

            Log.d(TAG, "[STEP 0] USER ACTION — CV saved to database");
            // Don't hide loading yet, waiting for extraction

            if (result.isSuccess()) {
                if (getContext() != null) {
                    Toast.makeText(requireContext(), R.string.cv_saved_success, Toast.LENGTH_SHORT).show();
                }
                int cvId = result.getCvId();
                Log.d(TAG, "[STEP 0] USER ACTION — CV saved with ID: " + cvId);

                if (cvId > 0) {
                    // Trigger AI Extraction
                    Log.d(TAG, "[STEP 0] USER ACTION — Starting AI extraction for CV ID: " + cvId);
                    cvViewModel.extractCVProfile(cvId, extractedText);
                } else {
                    Log.d(TAG, "[STEP 0] USER ACTION — ERROR: Invalid CV ID");
                    if (getContext() != null) {
                        Toast.makeText(requireContext(), R.string.feature_unavailable, Toast.LENGTH_LONG).show();
                    }
                    showLoading(false);
                }
            } else {
                String message = result.getErrorMessage();
                if (message == null || message.trim().isEmpty()) {
                    message = getString(R.string.feature_unavailable);
                }
                Log.d(TAG, "[STEP 0] USER ACTION — ERROR: " + message);
                if (getContext() != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                }
                showLoading(false);
            }
        });
    }

    private void observeExtractionResult() {
        cvViewModel.getExtractionResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) {
                Log.d(TAG, "[STEP 6] FINALIZATION — Extraction result is null");
                showLoading(false);
                return;
            }

            if (result.isLoading()) {
                Log.d(TAG, "[STEP 6] FINALIZATION — Extraction in progress...");
                showLoading(true);
                return;
            }

            showLoading(false);

            if (result.isSuccess()) {
                Log.d(TAG, "[STEP 6] FINALIZATION — SUCCESS: Extraction completed");
                Log.d(TAG, "[STEP 6] FINALIZATION — Loading indicator STOPPED");
                Log.d(TAG, "[STEP 6] FINALIZATION — UI updated with success state");

                int cvId = result.getCvId();
                if (cvId > 0) {
                    navigateToResult(cvId);
                }
            } else {
                String message = result.getErrorMessage();
                Log.d(TAG, "[STEP 6] FINALIZATION — FAILURE: " + message);
                Log.d(TAG, "[STEP 6] FINALIZATION — Loading indicator STOPPED");
                Log.d(TAG, "[STEP 6] FINALIZATION — UI updated with error state");

                if (getContext() != null && message != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void navigateToHome() {
        if (getActivity() instanceof com.example.cvanalyzer.activities.MainActivity) {
            ((com.example.cvanalyzer.activities.MainActivity) getActivity()).binding.bottomNavigation
                    .setSelectedItemId(R.id.nav_home);
        }
    }

    private void navigateToResult(int cvId) {
        Log.d(TAG, "[STEP 6] FINALIZATION — Navigating to VerifyActivity for CV ID: " + cvId);
        Intent intent = new Intent(requireContext(), com.example.cvanalyzer.activities.VerifyActivity.class);
        intent.putExtra("cv_id", cvId);
        startActivity(intent);
    }

    private void showLoading(boolean show) {
        if (binding == null)
            return;
        // Use the new loading Overlay
        binding.loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.uploadZone.setEnabled(!show);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        pdfExecutor.shutdownNow();
    }
}
