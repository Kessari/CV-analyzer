package com.example.cvanalyzer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cvanalyzer.R;
import java.util.ArrayList;
import java.util.List;

/**
 * ResultAdapter - محول لعرض أسئلة المقابلة
 * 
 * يستخدم في ResultFragment لعرض قائمة أسئلة المقابلة المتوقعة
 */
public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ResultViewHolder> {

    private List<String> questions = new ArrayList<>();

    public ResultAdapter() {
    }

    /**
     * تعيين قائمة الأسئلة
     */
    public void setQuestions(String[] questions) {
        this.questions.clear();
        if (questions != null) {
            for (String question : questions) {
                if (!question.trim().isEmpty()) {
                    this.questions.add(question);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_interview_question, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        String question = questions.get(position);
        holder.bind(question, position + 1);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    /**
     * ViewHolder لعنصر السؤال
     */
    static class ResultViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvQuestionNumber;
        private final TextView tvQuestion;

        public ResultViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
        }

        /**
         ربط البيانات بالواجهة
         */
        public void bind(String question, int number) {
            tvQuestionNumber.setText(String.valueOf(number));
            tvQuestion.setText(question);
        }
    }
}
