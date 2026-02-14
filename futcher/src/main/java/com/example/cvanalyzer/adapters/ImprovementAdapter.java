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
 * ImprovementAdapter - Adapter for displaying suggested improvements
 */
public class ImprovementAdapter extends RecyclerView.Adapter<ImprovementAdapter.ImprovementViewHolder> {
    
    private List<String> improvements = new ArrayList<>();
    
    public ImprovementAdapter() {
    }
    
    public void setImprovements(List<String> improvements) {
        this.improvements.clear();
        if (improvements != null) {
            this.improvements.addAll(improvements);
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ImprovementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_improvement, parent, false);
        return new ImprovementViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ImprovementViewHolder holder, int position) {
        String improvement = improvements.get(position);
        holder.bind(improvement);
    }
    
    @Override
    public int getItemCount() {
        return improvements.size();
    }
    
    static class ImprovementViewHolder extends RecyclerView.ViewHolder {
        
        private final TextView tvImprovement;
        
        public ImprovementViewHolder(@NonNull View itemView) {
            super(itemView);
            tvImprovement = itemView.findViewById(R.id.tvImprovement);
        }
        
        public void bind(String improvement) {
            tvImprovement.setText(improvement);
        }
    }
}
