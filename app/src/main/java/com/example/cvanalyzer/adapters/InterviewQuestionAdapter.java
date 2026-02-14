package com.example.cvanalyzer.adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cvanalyzer.R;
import com.example.cvanalyzer.models.InterviewQuestion;
import com.example.cvanalyzer.models.OllamaRequest;
import com.example.cvanalyzer.models.OllamaResponse;
import com.example.cvanalyzer.network.OllamaApiService;
import com.example.cvanalyzer.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InterviewQuestionAdapter extends RecyclerView.Adapter<InterviewQuestionAdapter.ViewHolder> {

    private static final String TAG = "AI_DEBUG";
    private final List<InterviewQuestion> questions;
    private int expandedPosition = -1;

    public InterviewQuestionAdapter(List<InterviewQuestion> questions) {
        this.questions = questions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_interview_question, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InterviewQuestion question = questions.get(position);

        // Bind data
        holder.tvQuestionNumber.setText(String.valueOf(position + 1));
        holder.tvQuestion.setText(question.getQuestionText());
        holder.tvAnswer.setText(question.getAnswerText());
        holder.tvTip.setText(question.getTipText());

        // Expand/collapse
        boolean isExpanded = position == expandedPosition;
        holder.layoutExpandable.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.ivExpandIcon.setRotation(isExpanded ? 180f : 0f);

        // Toggle expand/collapse on header click
        holder.layoutQuestionHeader.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION)
                return;

            int previousExpanded = expandedPosition;
            if (expandedPosition == adapterPos) {
                expandedPosition = -1; // collapse
            } else {
                expandedPosition = adapterPos; // expand new
            }

            if (previousExpanded != -1) {
                notifyItemChanged(previousExpanded);
            }
            notifyItemChanged(adapterPos);
        });

        // Ask AI button click
        holder.btnAskAi.setOnClickListener(v -> {
            askAi(holder, question);
        });
    }

    private void askAi(ViewHolder holder, InterviewQuestion question) {
        String prompt = "You are an expert interview coach. A candidate is preparing for a job interview. "
                + "They need help with the following interview question:\n\n"
                + "\"" + question.getQuestionText() + "\"\n\n"
                + "The suggested answer is: \"" + question.getAnswerText() + "\"\n\n"
                + "Please provide a more detailed, personalized coaching response that includes:\n"
                + "1. Why this question is asked by interviewers\n"
                + "2. Key points to emphasize in the answer\n"
                + "3. Common mistakes to avoid\n"
                + "4. A brief example of how to structure a strong response\n\n"
                + "Keep your response concise and practical (under 200 words).";

        Log.d(TAG, "Sending interview question to AI: " + question.getQuestionText());

        // Show loading, hide button and old response
        holder.progressAi.setVisibility(View.VISIBLE);
        holder.btnAskAi.setEnabled(false);
        holder.aiResponseContainer.setVisibility(View.GONE);

        OllamaApiService apiService = RetrofitClient.getApiService();
        OllamaRequest request = new OllamaRequest("qwen2.5-coder:3b", prompt, false);
        Call<OllamaResponse> call = apiService.generate(request);

        call.enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                holder.progressAi.setVisibility(View.GONE);
                holder.btnAskAi.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    String aiText = response.body().getResponse();
                    Log.d(TAG, "AI response received: " + aiText);

                    holder.tvAiResponse.setText(aiText);
                    holder.aiResponseContainer.setVisibility(View.VISIBLE);
                } else {
                    Log.e(TAG, "AI response error: " + response.code());
                    holder.tvAiResponse.setText("Failed to get AI response. Please try again.");
                    holder.aiResponseContainer.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<OllamaResponse> call, Throwable t) {
                holder.progressAi.setVisibility(View.GONE);
                holder.btnAskAi.setEnabled(true);

                Log.e(TAG, "AI request failed: " + t.getMessage(), t);
                holder.tvAiResponse.setText("AI is currently unavailable. Please check your connection and try again.");
                holder.aiResponseContainer.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public int getItemCount() {
        return questions != null ? questions.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutQuestionHeader;
        TextView tvQuestionNumber;
        TextView tvQuestion;
        ImageView ivExpandIcon;
        LinearLayout layoutExpandable;
        TextView tvAnswer;
        TextView tvTip;
        Button btnAskAi;
        ProgressBar progressAi;
        LinearLayout aiResponseContainer;
        TextView tvAiResponse;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutQuestionHeader = itemView.findViewById(R.id.layoutQuestionHeader);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            ivExpandIcon = itemView.findViewById(R.id.ivExpandIcon);
            layoutExpandable = itemView.findViewById(R.id.layoutExpandable);
            tvAnswer = itemView.findViewById(R.id.tvAnswer);
            tvTip = itemView.findViewById(R.id.tvTip);
            btnAskAi = itemView.findViewById(R.id.btnAskAi);
            progressAi = itemView.findViewById(R.id.progressAi);
            aiResponseContainer = itemView.findViewById(R.id.aiResponseContainer);
            tvAiResponse = itemView.findViewById(R.id.tvAiResponse);
        }
    }
}
