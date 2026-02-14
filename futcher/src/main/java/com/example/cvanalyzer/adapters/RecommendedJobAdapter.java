package com.example.cvanalyzer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.models.RecommendedJob;
import com.google.android.material.chip.Chip;
import java.util.ArrayList;
import java.util.List;

/**
 * RecommendedJobAdapter - Adapter for displaying recommended jobs
 */
public class RecommendedJobAdapter extends RecyclerView.Adapter<RecommendedJobAdapter.JobViewHolder> {
    
    private List<RecommendedJob> jobs = new ArrayList<>();
    private OnJobClickListener listener;
    
    public interface OnJobClickListener {
        void onJobClick(RecommendedJob job);
    }
    
    public RecommendedJobAdapter() {
    }
    
    public void setOnJobClickListener(OnJobClickListener listener) {
        this.listener = listener;
    }
    
    public void setJobs(List<RecommendedJob> jobs) {
        this.jobs.clear();
        if (jobs != null) {
            this.jobs.addAll(jobs);
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recommended_job, parent, false);
        return new JobViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        RecommendedJob job = jobs.get(position);
        holder.bind(job);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onJobClick(job);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return jobs.size();
    }
    
    static class JobViewHolder extends RecyclerView.ViewHolder {
        
        private final TextView tvJobTitle;
        private final TextView tvJobCompany;
        private final Chip chipMatchPercent;
        
        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJobTitle = itemView.findViewById(R.id.tvJobTitle);
            tvJobCompany = itemView.findViewById(R.id.tvJobCompany);
            chipMatchPercent = itemView.findViewById(R.id.chipMatchPercent);
        }
        
        public void bind(RecommendedJob job) {
            tvJobTitle.setText(job.getJobTitle());
            tvJobCompany.setText(job.getCompany());
            chipMatchPercent.setText(job.getMatchPercent() + "%");
            
            // Set chip color based on match percentage
            int chipColor;
            int textColor;
            
            switch (job.getMatchCategory()) {
                case EXCELLENT:
                    chipColor = R.color.success_light;
                    textColor = R.color.success_color;
                    break;
                case GOOD:
                    chipColor = R.color.info_light;
                    textColor = R.color.info_color;
                    break;
                case AVERAGE:
                    chipColor = R.color.warning_light;
                    textColor = R.color.warning_color;
                    break;
                default:
                    chipColor = R.color.error_light;
                    textColor = R.color.error_color;
                    break;
            }
            
            chipMatchPercent.setChipBackgroundColorResource(chipColor);
            chipMatchPercent.setTextColor(ContextCompat.getColor(itemView.getContext(), textColor));
        }
    }
}
