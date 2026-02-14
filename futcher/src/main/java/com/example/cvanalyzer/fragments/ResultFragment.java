package com.example.cvanalyzer.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.adapters.ImprovementAdapter;
import com.example.cvanalyzer.adapters.RecommendedJobAdapter;
import com.example.cvanalyzer.databinding.FragmentResultBinding;
import com.example.cvanalyzer.models.CVAnalysisResult;
import com.example.cvanalyzer.models.CVProfile;
import com.example.cvanalyzer.models.RecommendedJob;
import com.example.cvanalyzer.viewmodel.CVViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ResultFragment - Professional CV Analysis Results Screen
 * 
 * Displays:
 * - ATS Performance Score
 * - Skills Match, Experience Match, Industry Alignment, Seniority Fit
 * - Missing Keywords
 * - Suggested Improvements
 * - Recommended Jobs
 */
public class ResultFragment extends Fragment {
    
    private static final String ARG_CV_ID = "cv_id";
    
    private FragmentResultBinding binding;
    private CVViewModel cvViewModel;
    private ImprovementAdapter improvementAdapter;
    private RecommendedJobAdapter jobAdapter;
    private final Gson gson = new Gson();
    
    private int cvId = -1;
    
    public ResultFragment() {
        // Required empty constructor
    }
    
    public static ResultFragment newInstance(int cvId) {
        ResultFragment fragment = new ResultFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CV_ID, cvId);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            cvId = getArguments().getInt(ARG_CV_ID, -1);
        }
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentResultBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        cvViewModel = new ViewModelProvider(this).get(CVViewModel.class);
        
        setupAdapters();
        setupClickListeners();
        
        if (cvId != -1) {
            showLoading(true);
            loadAnalysisData();
        } else {
            showError(getString(R.string.error_analysis_failed));
        }
    }
    
    private void setupAdapters() {
        // Setup improvements adapter
        improvementAdapter = new ImprovementAdapter();
        RecyclerView rvImprovements = binding.getRoot().findViewById(R.id.recyclerViewImprovements);
        if (rvImprovements != null) {
            rvImprovements.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvImprovements.setAdapter(improvementAdapter);
        }
        
        // Setup jobs adapter
        jobAdapter = new RecommendedJobAdapter();
        jobAdapter.setOnJobClickListener(this::onJobClicked);
        RecyclerView rvJobs = binding.getRoot().findViewById(R.id.recyclerViewJobs);
        if (rvJobs != null) {
            rvJobs.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvJobs.setAdapter(jobAdapter);
        }
    }
    
    private void setupClickListeners() {
        binding.btnAnalyzeAnother.setOnClickListener(v -> navigateToUpload());
        binding.btnShareResults.setOnClickListener(v -> shareResults());
    }
    
    private void loadAnalysisData() {
        cvViewModel.getProfileByCvId(cvId).observe(getViewLifecycleOwner(), profile -> {
            showLoading(false);
            if (profile != null) {
                displayAnalysisResult(profile);
            } else {
                showError(getString(R.string.empty_no_analysis));
            }
        });
    }
    
    private void displayAnalysisResult(CVProfile profile) {
        // Generate analysis from profile data
        CVAnalysisResult analysis = generateAnalysisFromProfile(profile);
        
        // Display ATS Score
        displayAtsScore(analysis);
        
        // Display Analysis Breakdown
        displayAnalysisBreakdown(analysis);
        
        // Display Missing Keywords
        displayMissingKeywords(analysis.getMissingKeywords());
        
        // Display Suggested Improvements
        improvementAdapter.setImprovements(analysis.getSuggestedImprovements());
        
        // Display Recommended Jobs
        jobAdapter.setJobs(analysis.getRecommendedJobs());
    }
    
    private void displayAtsScore(CVAnalysisResult analysis) {
        TextView tvScore = binding.getRoot().findViewById(R.id.tvScore);
        CircularProgressIndicator progressScore = binding.getRoot().findViewById(R.id.progressScore);
        TextView tvScoreMessage = binding.getRoot().findViewById(R.id.tvScoreMessage);
        
        if (tvScore != null) {
            tvScore.setText(String.valueOf(analysis.getAtsScore()));
        }
        
        if (progressScore != null) {
            progressScore.setProgress(analysis.getAtsScore());
            
            // Set indicator color based on score
            int colorRes;
            switch (analysis.getScoreCategory()) {
                case EXCELLENT:
                    colorRes = R.color.score_excellent;
                    break;
                case GOOD:
                    colorRes = R.color.score_good;
                    break;
                case AVERAGE:
                    colorRes = R.color.score_average;
                    break;
                default:
                    colorRes = R.color.score_poor;
                    break;
            }
            progressScore.setIndicatorColor(ContextCompat.getColor(requireContext(), colorRes));
        }
        
        if (tvScoreMessage != null) {
            tvScoreMessage.setText(analysis.getScoreMessage());
        }
    }
    
    private void displayAnalysisBreakdown(CVAnalysisResult analysis) {
        // Skills Match
        TextView tvSkillsMatch = binding.getRoot().findViewById(R.id.tvSkillsMatchPercent);
        LinearProgressIndicator progressSkills = binding.getRoot().findViewById(R.id.progressSkills);
        if (tvSkillsMatch != null) {
            tvSkillsMatch.setText(analysis.getSkillsMatchPercent() + "%");
        }
        if (progressSkills != null) {
            progressSkills.setProgress(analysis.getSkillsMatchPercent());
        }
        
        // Experience Match
        TextView tvExperienceMatch = binding.getRoot().findViewById(R.id.tvExperienceMatchPercent);
        LinearProgressIndicator progressExperience = binding.getRoot().findViewById(R.id.progressExperience);
        if (tvExperienceMatch != null) {
            tvExperienceMatch.setText(analysis.getExperienceMatchPercent() + "%");
        }
        if (progressExperience != null) {
            progressExperience.setProgress(analysis.getExperienceMatchPercent());
        }
        
        // Industry Alignment
        TextView tvIndustryAlignment = binding.getRoot().findViewById(R.id.tvIndustryAlignmentPercent);
        LinearProgressIndicator progressIndustry = binding.getRoot().findViewById(R.id.progressIndustry);
        if (tvIndustryAlignment != null) {
            tvIndustryAlignment.setText(analysis.getIndustryAlignmentPercent() + "%");
        }
        if (progressIndustry != null) {
            progressIndustry.setProgress(analysis.getIndustryAlignmentPercent());
        }
        
        // Seniority Fit
        TextView tvSeniorityFit = binding.getRoot().findViewById(R.id.tvSeniorityFitPercent);
        LinearProgressIndicator progressSeniority = binding.getRoot().findViewById(R.id.progressSeniority);
        if (tvSeniorityFit != null) {
            tvSeniorityFit.setText(analysis.getSeniorityFitPercent() + "%");
        }
        if (progressSeniority != null) {
            progressSeniority.setProgress(analysis.getSeniorityFitPercent());
        }
    }
    
    private void displayMissingKeywords(List<String> keywords) {
        com.google.android.material.chip.ChipGroup chipGroup = 
            binding.getRoot().findViewById(R.id.chipGroupMissingKeywords);
        
        if (chipGroup != null) {
            chipGroup.removeAllViews();
            
            if (keywords != null && !keywords.isEmpty()) {
                for (String keyword : keywords) {
                    Chip chip = new Chip(requireContext());
                    chip.setText(keyword);
                    chip.setChipBackgroundColorResource(R.color.error_light);
                    chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.error_color));
                    chip.setChipStrokeWidth(0);
                    chipGroup.addView(chip);
                }
            } else {
                Chip chip = new Chip(requireContext());
                chip.setText("No missing keywords - Great job!");
                chip.setChipBackgroundColorResource(R.color.success_light);
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.success_color));
                chip.setChipStrokeWidth(0);
                chipGroup.addView(chip);
            }
        }
    }
    
    private CVAnalysisResult generateAnalysisFromProfile(CVProfile profile) {
        CVAnalysisResult analysis = new CVAnalysisResult();
        
        // Calculate scores based on profile data
        int atsScore = calculateAtsScore(profile);
        analysis.setAtsScore(atsScore);
        analysis.setSkillsMatchPercent(calculateSkillsMatch(profile));
        analysis.setExperienceMatchPercent(calculateExperienceMatch(profile));
        analysis.setIndustryAlignmentPercent(calculateIndustryAlignment(profile));
        analysis.setSeniorityFitPercent(calculateSeniorityFit(profile));
        
        // Set score message
        analysis.setScoreMessage(getScoreMessage(atsScore));
        
        // Generate missing keywords
        analysis.setMissingKeywords(generateMissingKeywords(profile));
        
        // Generate improvements
        analysis.setSuggestedImprovements(generateImprovements(profile));
        
        // Generate recommended jobs
        analysis.setRecommendedJobs(generateRecommendedJobs(profile));
        
        return analysis;
    }
    
    private int calculateAtsScore(CVProfile profile) {
        int score = 70; // Base score
        
        if (profile.getFullName() != null && !profile.getFullName().isEmpty()) score += 5;
        if (profile.getProfessionalTitle() != null && !profile.getProfessionalTitle().isEmpty()) score += 5;
        if (profile.getSummary() != null && !profile.getSummary().isEmpty()) score += 5;
        if (profile.getJsonSkills() != null && !profile.getJsonSkills().isEmpty()) score += 5;
        if (profile.getJsonExperience() != null && !profile.getJsonExperience().isEmpty()) score += 5;
        if (profile.getJsonEducation() != null && !profile.getJsonEducation().isEmpty()) score += 5;
        
        return Math.min(100, score);
    }
    
    private int calculateSkillsMatch(CVProfile profile) {
        // Simulated calculation - in production, this would compare against job requirements
        return 85;
    }
    
    private int calculateExperienceMatch(CVProfile profile) {
        // Simulated calculation
        return 70;
    }
    
    private int calculateIndustryAlignment(CVProfile profile) {
        // Simulated calculation
        return 60;
    }
    
    private int calculateSeniorityFit(CVProfile profile) {
        // Simulated calculation
        return 90;
    }
    
    private String getScoreMessage(int score) {
        if (score >= 80) return getString(R.string.score_excellent);
        if (score >= 60) return getString(R.string.score_good);
        if (score >= 40) return getString(R.string.score_average);
        return getString(R.string.score_poor);
    }
    
    private List<String> generateMissingKeywords(CVProfile profile) {
        List<String> keywords = new ArrayList<>();
        keywords.add("Agile");
        keywords.add("Scrum");
        keywords.add("Team Leadership");
        keywords.add("Project Management");
        keywords.add("Problem Solving");
        return keywords;
    }
    
    private List<String> generateImprovements(CVProfile profile) {
        List<String> improvements = new ArrayList<>();
        improvements.add("Add more quantifiable achievements (e.g., 'Increased sales by 20%')");
        improvements.add("Include relevant certifications and training");
        improvements.add("Use more action verbs in your experience descriptions");
        improvements.add("Add a professional summary at the top of your CV");
        return improvements;
    }
    
    private List<RecommendedJob> generateRecommendedJobs(CVProfile profile) {
        List<RecommendedJob> jobs = new ArrayList<>();
        
        String title = profile.getProfessionalTitle();
        if (title == null) title = "Software Developer";
        
        jobs.add(new RecommendedJob("Senior " + title, "Tech Corp Inc.", 95));
        jobs.add(new RecommendedJob(title, "Innovation Labs", 88));
        jobs.add(new RecommendedJob("Lead " + title, "Digital Solutions Ltd.", 82));
        
        return jobs;
    }
    
    private void onJobClicked(RecommendedJob job) {
        Toast.makeText(requireContext(), 
            "Opening: " + job.getJobTitle() + " at " + job.getCompany(), 
            Toast.LENGTH_SHORT).show();
    }
    
    private void navigateToUpload() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new UploadCVFragment())
                .addToBackStack(null)
                .commit();
    }
    
    private void shareResults() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My CV Analysis Results");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out my CV analysis results from CV Analyzer app!");
        
        Intent chooser = Intent.createChooser(shareIntent, getString(R.string.share_results));
        if (shareIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(chooser);
        } else {
            Toast.makeText(requireContext(), R.string.feature_unavailable, Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showLoading(boolean show) {
        FrameLayout loadingContainer = binding.getRoot().findViewById(R.id.loadingContainer);
        if (loadingContainer != null) {
            loadingContainer.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }
    
    private void showError(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
