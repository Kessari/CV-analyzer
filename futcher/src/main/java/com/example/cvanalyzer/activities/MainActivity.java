package com.example.cvanalyzer.activities;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.databinding.ActivityMainBinding;
import com.example.cvanalyzer.fragments.HomeFragment;
import com.example.cvanalyzer.fragments.ProfileFragment;
import com.example.cvanalyzer.fragments.ResultFragment;
import com.example.cvanalyzer.fragments.UploadCVFragment;
import com.google.android.material.navigation.NavigationBarView;

/**
 * MainActivity - Main container activity with Bottom Navigation
 * 
 * Tabs:
 * 1. Home - Dashboard with CV overview
 * 2. Upload - Upload and analyze CV
 * 3. Results - Analysis results
 * 4. Profile - User profile
 */
public class MainActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {

    public ActivityMainBinding binding;
    private static final String TAG_HOME = "home";
    private static final String TAG_UPLOAD = "upload";
    private static final String TAG_RESULT = "result";
    private static final String TAG_PROFILE = "profile";
    
    private Fragment homeFragment;
    private Fragment uploadFragment;
    private Fragment resultFragment;
    private Fragment profileFragment;
    
    private String currentTag = TAG_HOME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize fragments
        initFragments();
        
        // Setup Bottom Navigation
        binding.bottomNavigation.setOnItemSelectedListener(this);
        
        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(homeFragment, TAG_HOME);
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        } else {
            currentTag = savedInstanceState.getString("current_tag", TAG_HOME);
            restoreFragments();
        }
    }
    
    private void initFragments() {
        homeFragment = new HomeFragment();
        uploadFragment = new UploadCVFragment();
        resultFragment = new ResultFragment();
        profileFragment = new ProfileFragment();
    }
    
    private void restoreFragments() {
        homeFragment = getSupportFragmentManager().findFragmentByTag(TAG_HOME);
        uploadFragment = getSupportFragmentManager().findFragmentByTag(TAG_UPLOAD);
        resultFragment = getSupportFragmentManager().findFragmentByTag(TAG_RESULT);
        profileFragment = getSupportFragmentManager().findFragmentByTag(TAG_PROFILE);
        
        if (homeFragment == null) homeFragment = new HomeFragment();
        if (uploadFragment == null) uploadFragment = new UploadCVFragment();
        if (resultFragment == null) resultFragment = new ResultFragment();
        if (profileFragment == null) profileFragment = new ProfileFragment();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment selectedFragment = null;
        String tag = null;
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            selectedFragment = homeFragment;
            tag = TAG_HOME;
        } else if (itemId == R.id.nav_upload) {
            selectedFragment = uploadFragment;
            tag = TAG_UPLOAD;
        } else if (itemId == R.id.nav_result) {
            selectedFragment = resultFragment;
            tag = TAG_RESULT;
        } else if (itemId == R.id.nav_profile) {
            selectedFragment = profileFragment;
            tag = TAG_PROFILE;
        }

        if (selectedFragment != null && !tag.equals(currentTag)) {
            loadFragmentWithAnimation(selectedFragment, tag);
            currentTag = tag;
            return true;
        }
        
        return false;
    }

    private void loadFragment(Fragment fragment, String tag) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment, tag)
                .commit();
    }
    
    private void loadFragmentWithAnimation(Fragment fragment, String tag) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        
        // Apply animations based on navigation direction
        int currentIndex = getTabIndex(currentTag);
        int newIndex = getTabIndex(tag);
        
        if (newIndex > currentIndex) {
            // Moving right
            transaction.setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.fade_out,
                R.anim.fade_in,
                R.anim.slide_out_left
            );
        } else {
            // Moving left
            transaction.setCustomAnimations(
                R.anim.slide_in_left,
                R.anim.fade_out,
                R.anim.fade_in,
                R.anim.slide_out_right
            );
        }
        
        transaction.replace(R.id.fragment_container, fragment, tag);
        transaction.commit();
    }
    
    private int getTabIndex(String tag) {
        switch (tag) {
            case TAG_HOME: return 0;
            case TAG_UPLOAD: return 1;
            case TAG_RESULT: return 2;
            case TAG_PROFILE: return 3;
            default: return 0;
        }
    }

    /**
     * Navigate to a specific fragment programmatically
     */
    public void navigateToFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                    R.anim.slide_in_bottom,
                    R.anim.fade_out,
                    R.anim.fade_in,
                    R.anim.slide_out_bottom
                )
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
    
    /**
     * Navigate to ResultFragment with CV ID
     */
    public void navigateToResult(int cvId) {
        resultFragment = ResultFragment.newInstance(cvId);
        loadFragmentWithAnimation(resultFragment, TAG_RESULT);
        binding.bottomNavigation.setSelectedItemId(R.id.nav_result);
        currentTag = TAG_RESULT;
    }
    
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("current_tag", currentTag);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
