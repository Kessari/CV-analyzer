package com.example.cvanalyzer.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.cvanalyzer.R;
import com.example.cvanalyzer.activities.InterviewActivity;
import com.example.cvanalyzer.models.Job;
import com.example.cvanalyzer.utils.AppPreferences;
import com.example.cvanalyzer.viewmodel.CVViewModel;

import java.util.List;

public class InterviewSelectFragment extends Fragment {

    private Spinner spinnerJob;
    private CVViewModel cvViewModel;
    private AppPreferences prefs;
    private List<Job> jobList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_interview_select, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = new AppPreferences(requireContext());
        cvViewModel = new ViewModelProvider(this).get(CVViewModel.class);

        spinnerJob = view.findViewById(R.id.spinnerJob);
        Button btnStart = view.findViewById(R.id.btnStartInterview);

        // Load jobs from database
        cvViewModel.getAllJobs().observe(getViewLifecycleOwner(), jobs -> {
            if (jobs != null && !jobs.isEmpty()) {
                jobList = jobs;

                ArrayAdapter<Job> adapter = new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        jobs);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerJob.setAdapter(adapter);

                // Pre-select last used job
                int lastJobId = prefs.getLastJobId();
                if (lastJobId != -1) {
                    for (int i = 0; i < jobs.size(); i++) {
                        if (jobs.get(i).getId() == lastJobId) {
                            spinnerJob.setSelection(i);
                            break;
                        }
                    }
                }
            }
        });

        btnStart.setOnClickListener(v -> {
            Job selectedJob = (Job) spinnerJob.getSelectedItem();
            if (selectedJob != null) {
                // Save selected job for next time
                prefs.setLastJobId(selectedJob.getId());

                // Launch InterviewActivity
                Intent intent = new Intent(requireContext(), InterviewActivity.class);
                intent.putExtra(InterviewActivity.EXTRA_JOB_ID, selectedJob.getId());
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "Please select a job first", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
