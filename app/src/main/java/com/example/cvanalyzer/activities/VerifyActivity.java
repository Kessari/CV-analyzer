package com.example.cvanalyzer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.databinding.ActivityVerifyBinding;
import com.example.cvanalyzer.models.CVProfile;
import com.example.cvanalyzer.models.Education;
import com.example.cvanalyzer.models.Experience;
import com.example.cvanalyzer.models.PersonalInfo;
import com.example.cvanalyzer.viewmodel.CVViewModel;
import com.google.android.flexbox.FlexboxLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

public class VerifyActivity extends AppCompatActivity {

    private ActivityVerifyBinding binding;
    private CVViewModel cvViewModel;
    private int cvId = -1;
    private final Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVerifyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cvViewModel = new ViewModelProvider(this).get(CVViewModel.class);

        // Get CV ID from Intent
        cvId = getIntent().getIntExtra("cv_id", -1);
        if (cvId == -1) {
            Toast.makeText(this, "Error: Invalid CV ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupUI();
        observeData();
    }

    private void setupUI() {
        binding.btnBack.setOnClickListener(v -> onBackPressed());

        binding.btnContinue.setOnClickListener(v -> {
            // In a real app, we might want to save edits here before proceeding.
            // For now, we just proceed to the results.
            // Navigate to MainActivity and show ResultFragment, or finish this activity
            // and let the caller handle it?
            // The requirement is "Automatically open VerifyActivity -> All extracted
            // information displayed".
            // Then presumably user checks and continues.
            // If we want to show ResultFragment, we should navigate to MainActivity
            // with a specific flag or fragment transaction.

            // We can finish this activity and start MainActivity with extras to open
            // ResultFragment.

            com.example.cvanalyzer.models.Job selectedJob = (com.example.cvanalyzer.models.Job) binding.spinnerJobPosition
                    .getSelectedItem();
            int selectedJobId = -1;
            if (selectedJob != null) {
                selectedJobId = selectedJob.getId();
            }

            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("open_fragment", "result");
            intent.putExtra("cv_id", cvId);
            intent.putExtra("job_id", selectedJobId);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            // Persist last analyzed CV and job for bottom nav tabs
            com.example.cvanalyzer.utils.AppPreferences prefs = new com.example.cvanalyzer.utils.AppPreferences(this);
            prefs.setLastCvId(cvId);
            if (selectedJobId != -1) {
                prefs.setLastJobId(selectedJobId);
            }

            startActivity(intent);
            finish();
        });

        // "Add Skill" button mock
        binding.btnAddSkill.setOnClickListener(v -> {
            Toast.makeText(this, "Edit functionality coming soon", Toast.LENGTH_SHORT).show();
        });
        // Job Selection Logic
        setupJobSelection();
    }

    private void setupJobSelection() {
        // Observer for Jobs
        cvViewModel.getAllJobs().observe(this, jobs -> {
            if (jobs != null && !jobs.isEmpty()) {
                android.widget.ArrayAdapter<com.example.cvanalyzer.models.Job> adapter = new android.widget.ArrayAdapter<>(
                        this, android.R.layout.simple_spinner_item, jobs);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerJobPosition.setAdapter(adapter);

                // Set listener
                binding.spinnerJobPosition
                        .setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position,
                                    long id) {
                                com.example.cvanalyzer.models.Job selectedJob = (com.example.cvanalyzer.models.Job) parent
                                        .getItemAtPosition(position);
                                loadRequirements(selectedJob.getId());
                            }

                            @Override
                            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                                // Do nothing
                                if (binding.requirementsContainer != null) {
                                    binding.requirementsContainer.removeAllViews();
                                }
                            }
                        });
            }
        });
    }

    private void loadRequirements(int jobId) {
        cvViewModel.getRequirementsForJob(jobId).observe(this, requirements -> {
            if (binding.requirementsContainer != null) {
                binding.requirementsContainer.removeAllViews();

                if (requirements != null) {
                    for (com.example.cvanalyzer.models.JobRequirement req : requirements) {
                        addRequirementItem(req.getRequirementText());
                    }
                }
            }
        });
    }

    private void addRequirementItem(String text) {
        android.widget.LinearLayout itemLayout = new android.widget.LinearLayout(this);
        itemLayout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        itemLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dpToPx(8);
        itemLayout.setLayoutParams(params);

        // Check Icon
        android.widget.ImageView icon = new android.widget.ImageView(this);
        icon.setImageResource(R.drawable.ic_check_green); // Assuming this exists as used in XML
        android.widget.LinearLayout.LayoutParams iconParams = new android.widget.LinearLayout.LayoutParams(
                dpToPx(16), dpToPx(16));
        icon.setLayoutParams(iconParams);
        itemLayout.addView(icon);

        // Text
        TextView tvText = new TextView(this);
        tvText.setText(text);
        tvText.setTextColor(getResources().getColor(R.color.text_secondary, null));
        tvText.setTextSize(14);
        android.widget.LinearLayout.LayoutParams textParams = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        textParams.setMargins(dpToPx(8), 0, 0, 0);
        tvText.setLayoutParams(textParams);
        itemLayout.addView(tvText);

        binding.requirementsContainer.addView(itemLayout);
    }

    private void observeData() {
        cvViewModel.getProfileByCvId(cvId).observe(this, profile -> {
            if (profile != null) {
                populateUI(profile);
            }
        });
    }

    private void populateUI(CVProfile profile) {
        // ... (Existing populateUI code) ...
        // 1. Personal Info
        if (profile.getJsonPersonalInfo() != null) {
            try {
                PersonalInfo info = gson.fromJson(profile.getJsonPersonalInfo(), PersonalInfo.class);
                if (info != null) {
                    binding.etFullName.setText(info.getFullName());
                    binding.etEmail.setText(info.getEmail());
                    binding.etPhone.setText(info.getPhone());
                    binding.etLocation.setText(info.getLocation());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 2. Skills
        if (profile.getJsonSkills() != null) {
            try {
                Type listType = new TypeToken<List<String>>() {
                }.getType();
                List<String> skills = gson.fromJson(profile.getJsonSkills(), listType);

                binding.skillsContainer.removeAllViews();

                if (skills != null) {
                    for (String skill : skills) {
                        addSkillChip(skill);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 3. Experience
        if (binding.experienceContainer != null && profile.getJsonExperience() != null) {
            try {
                Type listType = new TypeToken<List<Experience>>() {
                }.getType();
                List<Experience> experiences = gson.fromJson(profile.getJsonExperience(), listType);

                int childCount = binding.experienceContainer.getChildCount();
                if (childCount > 1) {
                    binding.experienceContainer.removeViews(1, childCount - 1);
                }

                if (experiences != null) {
                    for (Experience exp : experiences) {
                        addExperienceItem(exp);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 4. Education
        if (binding.educationContainer != null && profile.getJsonEducation() != null) {
            try {
                Type listType = new TypeToken<List<Education>>() {
                }.getType();
                List<Education> educations = gson.fromJson(profile.getJsonEducation(), listType);

                int childCount = binding.educationContainer.getChildCount();
                if (childCount > 1) {
                    binding.educationContainer.removeViews(1, childCount - 1);
                }

                if (educations != null) {
                    for (Education edu : educations) {
                        addEducationItem(edu);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void addSkillChip(String skillName) {
        TextView chip = new TextView(this);
        chip.setBackgroundResource(R.drawable.bg_chip_skill);
        chip.setTextColor(getResources().getColor(R.color.accent, null));
        chip.setText(skillName);
        chip.setTextSize(14);

        int padH = dpToPx(12);
        int padV = dpToPx(6);
        chip.setPadding(padH, padV, padH, padV);

        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                FlexboxLayout.LayoutParams.WRAP_CONTENT,
                FlexboxLayout.LayoutParams.WRAP_CONTENT);
        int margin = dpToPx(8);
        params.setMargins(0, 0, margin, margin);
        chip.setLayoutParams(params);

        binding.skillsContainer.addView(chip);
    }

    private void addExperienceItem(Experience exp) {
        android.widget.LinearLayout itemLayout = new android.widget.LinearLayout(this);
        itemLayout.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dpToPx(16);
        itemLayout.setLayoutParams(params);

        // Job Title
        TextView tvTitle = new TextView(this);
        tvTitle.setText(exp.getJobTitle() != null ? exp.getJobTitle() : "Unknown Title");
        tvTitle.setTextColor(getResources().getColor(R.color.text_primary, null));
        tvTitle.setTextSize(16);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(tvTitle);

        // Company
        TextView tvCompany = new TextView(this);
        tvCompany.setText(exp.getCompany() != null ? exp.getCompany() : "Unknown Company");
        tvCompany.setTextColor(getResources().getColor(R.color.text_secondary, null));
        tvCompany.setTextSize(14);
        tvCompany.setPadding(0, dpToPx(4), 0, 0);
        itemLayout.addView(tvCompany);

        // Dates
        TextView tvDate = new TextView(this);
        String dateRange = (exp.getStartDate() != null ? exp.getStartDate() : "") +
                " - " +
                (exp.getEndDate() != null ? exp.getEndDate() : "Present");
        tvDate.setText(dateRange);
        tvDate.setTextColor(getResources().getColor(R.color.text_muted, null));
        tvDate.setTextSize(12);
        tvDate.setPadding(0, dpToPx(4), 0, 0);
        itemLayout.addView(tvDate);

        binding.experienceContainer.addView(itemLayout);
    }

    private void addEducationItem(Education edu) {
        android.widget.LinearLayout itemLayout = new android.widget.LinearLayout(this);
        itemLayout.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dpToPx(16);
        itemLayout.setLayoutParams(params);

        // Degree
        TextView tvDegree = new TextView(this);
        tvDegree.setText(edu.getDegree() != null ? edu.getDegree() : "Unknown Degree");
        tvDegree.setTextColor(getResources().getColor(R.color.text_primary, null));
        tvDegree.setTextSize(16);
        tvDegree.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(tvDegree);

        // Institution
        TextView tvInst = new TextView(this);
        tvInst.setText(edu.getInstitution() != null ? edu.getInstitution() : "Unknown Institution");
        tvInst.setTextColor(getResources().getColor(R.color.text_secondary, null));
        tvInst.setTextSize(14);
        tvInst.setPadding(0, dpToPx(4), 0, 0);
        itemLayout.addView(tvInst);

        // Dates
        TextView tvDate = new TextView(this);
        String dateRange = (edu.getStartDate() != null ? edu.getStartDate() : "") +
                " - " +
                (edu.getEndDate() != null ? edu.getEndDate() : "");
        tvDate.setText(dateRange);
        tvDate.setTextColor(getResources().getColor(R.color.text_muted, null));
        tvDate.setTextSize(12);
        tvDate.setPadding(0, dpToPx(4), 0, 0);
        itemLayout.addView(tvDate);

        binding.educationContainer.addView(itemLayout);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
