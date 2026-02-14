package com.example.cvanalyzer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.databinding.FragmentResultBinding;
import com.example.cvanalyzer.models.CVProfile;
import com.example.cvanalyzer.viewmodel.CVViewModel;
import com.example.cvanalyzer.utils.AppPreferences;
import com.google.gson.Gson;
import java.util.List;

/**
 * ResultFragment - updated to match Source UI (activity_results.xml)
 */
public class ResultFragment extends Fragment {

    private static final String ARG_CV_ID = "cv_id";
    private static final String ARG_JOB_ID = "job_id";

    private FragmentResultBinding binding;
    private CVViewModel cvViewModel;
    private int cvId = -1;
    private int jobId = -1;

    public static ResultFragment newInstance(int cvId, int jobId) {
        ResultFragment fragment = new ResultFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CV_ID, cvId);
        args.putInt(ARG_JOB_ID, jobId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            cvId = getArguments().getInt(ARG_CV_ID, -1);
            jobId = getArguments().getInt(ARG_JOB_ID, -1);
        }

        // If no args provided (opened from bottom nav), try persisted values
        if (cvId == -1 || jobId == -1) {
            AppPreferences prefs = new AppPreferences(requireContext());
            if (cvId == -1)
                cvId = prefs.getLastCvId();
            if (jobId == -1)
                jobId = prefs.getLastJobId();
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
        setupActions();

        if (cvId != -1 && jobId != -1) {
            observeData();
        } else {
            // No CV analyzed yet — show friendly message
            binding.tvResultsSubtitle.setText("Please analyze a CV first.");
        }
    }

    private void setupActions() {
        // Back Button
        binding.btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        // Back to Analysis Button
        binding.btnBackToAnalysis.setOnClickListener(v -> requireActivity().onBackPressed());

        // Analyze Another Button
        binding.btnAnalyzeAnother.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new UploadCVFragment())
                    .addToBackStack(null)
                    .commit();
        });

        // Generate Questions Button - Navigate to InterviewActivity
        binding.btnGenerateQuestions.setOnClickListener(v -> {
            if (jobId != -1) {
                android.content.Intent intent = new android.content.Intent(
                        requireContext(),
                        com.example.cvanalyzer.activities.InterviewActivity.class);
                intent.putExtra(com.example.cvanalyzer.activities.InterviewActivity.EXTRA_JOB_ID, jobId);
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "Please select a job first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void observeData() {
        // We need CV Profile and Job Details to calculate score
        cvViewModel.getProfileByCvId(cvId).observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                // If we interpret the "Target Job" as the one selected in VerifyActivity:
                if (jobId != -1) {
                    cvViewModel.getJobWithDetails(jobId).observe(getViewLifecycleOwner(), jobDetails -> {
                        if (jobDetails != null) {
                            com.example.cvanalyzer.models.ATSResult result = com.example.cvanalyzer.services.ATSScoringService
                                    .calculateScore(profile, jobDetails);
                            updateUI(profile, result, jobDetails.job.getTitle());

                            // Also fetch all jobs for recommendations
                            calculateRecommendations(profile);
                        }
                    });
                } else {
                    // No specific job selected? Just show profile or default to first job?
                    // VerifyActivity forces selection, but for safety:
                    binding.tvResultsSubtitle.setText("No job selected for analysis.");
                }
            }
        });
    }

    private void calculateRecommendations(CVProfile profile) {
        cvViewModel.getAllJobsWithDetails().observe(getViewLifecycleOwner(), allJobs -> {
            if (allJobs != null && !allJobs.isEmpty()) {
                // List to hold results
                List<JobScore> scores = new java.util.ArrayList<>();

                for (com.example.cvanalyzer.models.JobWithDetails job : allJobs) {
                    com.example.cvanalyzer.models.ATSResult result = com.example.cvanalyzer.services.ATSScoringService
                            .calculateScore(profile, job);
                    scores.add(new JobScore(job, result.getTotalScore()));
                }

                // Sort descending
                java.util.Collections.sort(scores, (o1, o2) -> Integer.compare(o2.score, o1.score));

                // Take top 3
                List<JobScore> top3 = scores.subList(0, Math.min(scores.size(), 3));

                // Update UI
                populateRecommendations(top3);
            }
        });
    }

    private void populateRecommendations(List<JobScore> topJobs) {
        if (binding.layoutRecommendedJobs == null)
            return;
        binding.layoutRecommendedJobs.removeAllViews();

        for (JobScore item : topJobs) {
            // Create item view dynamically
            // Reuse logic or inflate if possible.
            // Manual creation for safety without layout inflater XML (unless I use a
            // separate layout file)
            // Structure: LinearLayout (Horizontal) -> { Linear (Vertical) -> {Title,
            // Company}, Badge }

            android.widget.LinearLayout itemLayout = new android.widget.LinearLayout(getContext());
            itemLayout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 16);
            itemLayout.setLayoutParams(params);

            // Left Side: Title + Company
            android.widget.LinearLayout leftLayout = new android.widget.LinearLayout(getContext());
            leftLayout.setOrientation(android.widget.LinearLayout.VERTICAL);
            leftLayout.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

            android.widget.TextView tvTitle = new android.widget.TextView(getContext());
            tvTitle.setText(item.job.job.getTitle());
            tvTitle.setTextSize(16f);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvTitle.setTextColor(getResources().getColor(R.color.text_primary));

            android.widget.TextView tvCompany = new android.widget.TextView(getContext());
            tvCompany.setText("Tech Co."); // Placeholder company
            tvCompany.setTextSize(14f);
            tvCompany.setTextColor(getResources().getColor(R.color.text_secondary));

            leftLayout.addView(tvTitle);
            leftLayout.addView(tvCompany);

            // Right Side: Badge
            android.widget.TextView badge = new android.widget.TextView(getContext());
            badge.setText(item.score + "% Match");
            badge.setTextSize(12f);
            badge.setTypeface(null, android.graphics.Typeface.BOLD);
            badge.setPadding(24, 12, 24, 12);

            if (item.score >= 70) {
                badge.setTextColor(getResources().getColor(R.color.success));
                badge.setBackgroundResource(R.drawable.bg_badge_success);
            } else {
                badge.setTextColor(getResources().getColor(R.color.text_secondary));
                // badge.setBackgroundResource(R.drawable.bg_badge_gray); // fallback
            }

            itemLayout.addView(leftLayout);
            itemLayout.addView(badge);

            binding.layoutRecommendedJobs.addView(itemLayout);
        }
    }

    // Inner class helper
    private static class JobScore {
        com.example.cvanalyzer.models.JobWithDetails job;
        int score;

        JobScore(com.example.cvanalyzer.models.JobWithDetails j, int s) {
            job = j;
            score = s;
        }
    }

    private void updateUI(CVProfile profile, com.example.cvanalyzer.models.ATSResult result, String jobTitle) {
        if (binding == null)
            return;

        // Header
        binding.tvResultsSubtitle.setText("Here's how your CV matches the " + jobTitle + " position.");

        // Main Score
        binding.tvScore.setText(String.valueOf(result.getTotalScore()));

        // Match Status
        String status;
        int badgeColor;
        if (result.getTotalScore() >= 80) {
            status = "Excellent Match";
            badgeColor = R.drawable.bg_badge_success; // Assuming exists
        } else if (result.getTotalScore() >= 60) {
            status = "Good Match";
            badgeColor = R.drawable.bg_badge_success; // Reusing success or primary
        } else {
            status = "Low Match";
            badgeColor = R.drawable.bg_badge_missing; // Assuming exists or similar
        }
        binding.tvMatchStatus.setText(status);
        // binding.tvMatchStatus.setBackgroundResource(badgeColor); // If resources
        // exist

        // Breakdown
        binding.tvSkillsScore.setText(result.getSkillsScore() + "%");
        binding.progressSkills.setProgress(result.getSkillsScore());

        binding.tvExperienceScore.setText(result.getExperienceScore() + "%");
        binding.progressExperience.setProgress(result.getExperienceScore());

        binding.tvIndustryScore.setText(result.getIndustryScore() + "%");
        binding.progressIndustry.setProgress(result.getIndustryScore());

        binding.tvSeniorityScore.setText(result.getSeniorityScore() + "%");
        binding.progressSeniority.setProgress(result.getSeniorityScore());

        // Missing Keywords
        populateMissingKeywords(result.getMissingKeywords());

        // Suggestions
        populateSuggestions(result.getSuggestions());
    }

    private void populateMissingKeywords(List<String> keywords) {
        if (binding.flexboxMissingKeywords == null)
            return;
        binding.flexboxMissingKeywords.removeAllViews();

        if (keywords.isEmpty()) {
            // Show "None! Good job."
            // For now, nothing.
        } else {
            for (String keyword : keywords) {
                android.widget.TextView chip = new android.widget.TextView(getContext());
                chip.setText(keyword);
                chip.setTextColor(getResources().getColor(R.color.error)); // Ensure R.color.error exists or use generic
                chip.setBackgroundResource(R.drawable.bg_chip_missing);

                android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 16, 16); // right, bottom margin
                chip.setLayoutParams(params);

                chip.setPadding(24, 12, 24, 12); // px
                binding.flexboxMissingKeywords.addView(chip);
            }
        }
    }

    private void populateSuggestions(List<String> suggestions) {
        if (binding.layoutImprovements == null)
            return;
        // Keep the Title TextView (child 0), remove others?
        // Or just clear and rebuild.
        // The layout has a Title then 4 linear layouts.
        // I'll try to find the container and add views dynamically to be safe.
        // BUT I must preserve the Title "Suggested Improvements".
        // Strategy: Remove all views from index 1 onwards.

        int childCount = binding.layoutImprovements.getChildCount();
        if (childCount > 1) {
            binding.layoutImprovements.removeViews(1, childCount - 1);
        }

        for (String suggestion : suggestions) {
            // Inflate or create view similar to XML
            // Simple TextView for now involves less context switching/layout inflation
            // errors
            android.widget.TextView tv = new android.widget.TextView(getContext());
            tv.setText("• " + suggestion);
            tv.setTextSize(14f);
            tv.setTextColor(getResources().getColor(R.color.text_secondary)); // Check colors
            tv.setPadding(0, 8, 0, 8);
            binding.layoutImprovements.addView(tv);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
