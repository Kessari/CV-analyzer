package com.example.cvanalyzer.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.cvanalyzer.R;
import com.example.cvanalyzer.databinding.ActivityMainBinding;
import com.example.cvanalyzer.fragments.HomeFragment;
import com.example.cvanalyzer.fragments.InterviewSelectFragment;
import com.example.cvanalyzer.fragments.ProfileFragment;
import com.example.cvanalyzer.fragments.ResultFragment;
import com.example.cvanalyzer.utils.AppPreferences;

public class MainActivity extends AppCompatActivity {

    public ActivityMainBinding binding;
    private AppPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new AppPreferences(this);

        setupBottomNavigation();

        // Check if we should open a specific fragment (e.g. from VerifyActivity)
        if (savedInstanceState == null) {
            handleIntent(getIntent());
        }
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && "result".equals(intent.getStringExtra("open_fragment"))) {
            int cvId = intent.getIntExtra("cv_id", -1);
            int jobId = intent.getIntExtra("job_id", -1);
            openResultFragment(cvId, jobId);
            binding.bottomNavigation.setSelectedItemId(R.id.nav_results);
        } else {
            // Default: show Home fragment
            loadFragment(new HomeFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (itemId == R.id.nav_results) {
                // Load results with persisted CV/Job IDs
                int cvId = prefs.getLastCvId();
                int jobId = prefs.getLastJobId();
                if (cvId != -1 && jobId != -1) {
                    fragment = ResultFragment.newInstance(cvId, jobId);
                } else {
                    // No CV analyzed yet — show empty ResultFragment
                    fragment = new ResultFragment();
                }
            } else if (itemId == R.id.nav_interview) {
                fragment = new InterviewSelectFragment();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void openResultFragment(int cvId, int jobId) {
        ResultFragment fragment = ResultFragment.newInstance(cvId, jobId);
        loadFragment(fragment);
    }

    public void openUploadFragment() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new com.example.cvanalyzer.fragments.UploadCVFragment())
                .addToBackStack(null)
                .commit();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    /**
     * Public method to allow fragments to switch tabs programmatically.
     */
    public void navigateToTab(int menuItemId) {
        binding.bottomNavigation.setSelectedItemId(menuItemId);
    }
}
