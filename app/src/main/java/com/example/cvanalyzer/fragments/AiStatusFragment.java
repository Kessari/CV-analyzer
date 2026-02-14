package com.example.cvanalyzer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.cvanalyzer.databinding.FragmentAiStatusBinding;
import com.example.cvanalyzer.models.OllamaRequest;
import com.example.cvanalyzer.models.OllamaResponse;
import com.example.cvanalyzer.network.OllamaApiService;
import com.example.cvanalyzer.network.RetrofitClient;
import org.json.JSONException;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiStatusFragment extends Fragment {

    private FragmentAiStatusBinding binding;
    private Call<OllamaResponse> currentCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentAiStatusBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnTestConnection.setOnClickListener(v -> testConnection());
    }

    private void testConnection() {
        try {
            // UI Updates
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.tvStatus.setText("Testing...");
            binding.btnTestConnection.setEnabled(false);

            // Prepare Request
            OllamaApiService apiService = RetrofitClient.getApiService();

            // STRICT prompt as requested
            String prompt = "Respond ONLY with this exact JSON:\n{ \"status\": \"ok\" }";

            // Correct model: qwen2.5-coder:3b
            OllamaRequest request = new OllamaRequest("qwen2.5-coder:3b", prompt, false);

            // Send Request
            currentCall = apiService.generate(request);
            currentCall.enqueue(new Callback<OllamaResponse>() {
                @Override
                public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                    // Safe UI update check
                    if (binding == null)
                        return;

                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnTestConnection.setEnabled(true);

                    try {
                        if (response.isSuccessful() && response.body() != null) {
                            String rawResponse = response.body().getResponse();
                            validateResponse(rawResponse);
                        } else {
                            binding.tvStatus.setText("AI Connection Failed");
                        }
                    } catch (Exception e) {
                        // Catch any unexpected parsing errors or null pointers
                        binding.tvStatus.setText("AI Connection Failed");
                    }
                }

                @Override
                public void onFailure(Call<OllamaResponse> call, Throwable t) {
                    if (binding == null)
                        return;

                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnTestConnection.setEnabled(true);

                    // Simple failure message as requested
                    binding.tvStatus.setText("AI Connection Failed");
                }
            });

        } catch (Exception e) {
            // Failsafe for any setup errors
            if (binding != null) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnTestConnection.setEnabled(true);
                binding.tvStatus.setText("AI Connection Failed");
            }
        }
    }

    private void validateResponse(String aiResponse) {
        if (aiResponse == null) {
            binding.tvStatus.setText("AI Responded but invalid contract");
            return;
        }

        try {
            String cleaned = aiResponse.trim();
            // Strict JSON parsing
            JSONObject json = new JSONObject(cleaned);

            // Strict contract: ONLY "status" key, value "ok"
            boolean hasStatus = json.has("status");
            String statusValue = json.optString("status");
            boolean isOk = "ok".equals(statusValue);
            boolean onlyOneKey = json.length() == 1;

            if (hasStatus && isOk && onlyOneKey) {
                binding.tvStatus.setText("AI Connected");
            } else {
                binding.tvStatus.setText("AI Responded but invalid contract");
            }
        } catch (JSONException e) {
            // Not valid JSON
            binding.tvStatus.setText("AI Responded but invalid contract");
        } catch (Exception e) {
            // Any other error
            binding.tvStatus.setText("AI Responded but invalid contract");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Cancel call if view is destroyed to prevent crashes
        if (currentCall != null && !currentCall.isCanceled()) {
            currentCall.cancel();
        }
        binding = null;
    }
}
