package com.example.cvanalyzer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cvanalyzer.R;
import com.example.cvanalyzer.adapters.InterviewQuestionAdapter;
import com.example.cvanalyzer.database.AppDatabase;
import com.example.cvanalyzer.database.InterviewQuestionDao;
import com.example.cvanalyzer.models.InterviewQuestion;
import com.example.cvanalyzer.models.OllamaRequest;
import com.example.cvanalyzer.models.OllamaResponse;
import com.example.cvanalyzer.network.OllamaApiService;
import com.example.cvanalyzer.network.RetrofitClient;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InterviewActivity extends AppCompatActivity {

    private static final String TAG = "AI_DEBUG";
    public static final String EXTRA_JOB_ID = "extra_job_id";

    private RecyclerView rvInterviewQuestions;
    private TextView tvInterviewSubtitle;
    private EditText etAiQuestion;
    private ImageButton btnAskAi;
    private LinearLayout aiResponseContainer;
    private TextView tvAiResponse;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interview);

        // Get intent data
        int jobId = getIntent().getIntExtra(EXTRA_JOB_ID, -1);

        Log.d(TAG, "InterviewActivity started for jobId: " + jobId);

        // Bind views
        rvInterviewQuestions = findViewById(R.id.rvInterviewQuestions);
        tvInterviewSubtitle = findViewById(R.id.tvInterviewSubtitle);
        etAiQuestion = findViewById(R.id.etAiQuestion);
        btnAskAi = findViewById(R.id.btnAskAi);
        aiResponseContainer = findViewById(R.id.aiResponseContainer);
        tvAiResponse = findViewById(R.id.tvAiResponse);
        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnBackToResults = findViewById(R.id.btnBackToResults);
        Button btnGoHome = findViewById(R.id.btnGoHome);

        // Set up RecyclerView
        rvInterviewQuestions.setLayoutManager(new LinearLayoutManager(this));

        // Set up Top AI button action
        btnAskAi.setOnClickListener(v -> handleGeneralAskAi());

        // Load questions from database
        if (jobId != -1) {
            loadQuestions(jobId);
        } else {
            Log.e(TAG, "No job_id provided to InterviewActivity");
            Toast.makeText(this, "Error: No job selected", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Button listeners
        btnBack.setOnClickListener(v -> finish());
        btnBackToResults.setOnClickListener(v -> finish());
        btnGoHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadQuestions(int jobId) {
        Log.d(TAG, "Loading interview questions for jobId: " + jobId);

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            InterviewQuestionDao dao = db.interviewQuestionDao();
            List<InterviewQuestion> questions = dao.getQuestionsForJob(jobId);

            // Look up job title
            String jobTitle = null;
            List<com.example.cvanalyzer.models.Job> allJobs = db.jobDao().getAllJobsSync();
            for (com.example.cvanalyzer.models.Job j : allJobs) {
                if (j.getId() == jobId) {
                    jobTitle = j.getTitle();
                    break;
                }
            }

            Log.d(TAG, "Loaded " + questions.size() + " questions from database");

            final String finalJobTitle = jobTitle;
            runOnUiThread(() -> {
                // Update subtitle with job title
                if (finalJobTitle != null) {
                    tvInterviewSubtitle.setText(
                            getString(R.string.interview_questions_subtitle, finalJobTitle));
                }

                if (questions.isEmpty()) {
                    Toast.makeText(this, "No questions found for this job.", Toast.LENGTH_SHORT).show();
                    Log.w(TAG, "No questions found for jobId: " + jobId);
                } else {
                    InterviewQuestionAdapter adapter = new InterviewQuestionAdapter(questions);
                    rvInterviewQuestions.setAdapter(adapter);
                    Log.d(TAG, "Questions loaded and displayed successfully");
                }
            });
        });
    }

    private void handleGeneralAskAi() {
        String question = etAiQuestion.getText().toString().trim();
        if (question.isEmpty()) {
            Toast.makeText(this, "Please enter a question", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Sending general interview question to AI: " + question);

        // Show thinking state
        aiResponseContainer.setVisibility(View.VISIBLE);
        tvAiResponse.setText(R.string.ai_thinking);
        btnAskAi.setEnabled(false);

        OllamaApiService apiService = RetrofitClient.getApiService();
        OllamaRequest request = new OllamaRequest("qwen2.5-coder:3b", question, false);
        Call<OllamaResponse> call = apiService.generate(request);

        call.enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                btnAskAi.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    String aiText = response.body().getResponse();
                    Log.d(TAG, "AI response received: " + aiText);
                    tvAiResponse.setText(aiText);
                } else {
                    Log.e(TAG, "AI response error: " + response.code());
                    tvAiResponse.setText("Failed to get AI response. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<OllamaResponse> call, Throwable t) {
                btnAskAi.setEnabled(true);
                Log.e(TAG, "AI request failed: " + t.getMessage(), t);
                tvAiResponse.setText("AI is currently unavailable. Please check your connection.");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
