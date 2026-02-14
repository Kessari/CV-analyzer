package com.example.cvanalyzer.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.activities.LoginActivity;
import com.example.cvanalyzer.databinding.FragmentProfileBinding;
import com.example.cvanalyzer.models.CVProfile;
import com.example.cvanalyzer.models.PersonalInfo;
import com.example.cvanalyzer.models.User;
import com.example.cvanalyzer.utils.Result;
import com.example.cvanalyzer.utils.SessionManager;
import com.example.cvanalyzer.viewmodel.AuthViewModel;
import com.example.cvanalyzer.viewmodel.CVViewModel;
import com.google.gson.Gson;

/**
 * ProfileFragment - user profile screen.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private AuthViewModel authViewModel;
    private CVViewModel cvViewModel;
    private SessionManager sessionManager;
    private final Gson gson = new Gson();

    public ProfileFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        cvViewModel = new ViewModelProvider(this).get(CVViewModel.class);
        sessionManager = new SessionManager(requireContext());

        loadUserData();

        binding.btnLogout.setOnClickListener(v -> showLogoutDialog());
        binding.btnEditProfile.setOnClickListener(v -> showFeatureUnavailable());
        binding.btnChangePassword.setOnClickListener(v -> showFeatureUnavailable());
        binding.btnNotifications.setOnClickListener(v -> showFeatureUnavailable());
    }

    private void loadUserData() {
        int userId = sessionManager.getUserId();
        if (userId <= 0) {
            showUserUnavailable();
            return;
        }

        // Load Basic User Data
        authViewModel.getUserById(userId).observe(getViewLifecycleOwner(), result -> {
            if (result != null && result.isSuccess() && result.getData() != null) {
                displayUserData(result.getData());
            } else if (result != null && result.getStatus() == Result.Status.ERROR) {
                showUserUnavailable();
            }
        });

        // Load Enhanced Profile Data from Latest CV
        cvViewModel.getLatestCV().observe(getViewLifecycleOwner(), result -> {
            if (result != null && result.isSuccess() && result.getData() != null) {
                cvViewModel.getProfileByCvId(result.getData().getId()).observe(getViewLifecycleOwner(),
                        this::displayCvProfileData);

                // Also update CV count
                cvViewModel.getCVsByUserId().observe(getViewLifecycleOwner(), cvsResult -> {
                    if (cvsResult != null && cvsResult.isSuccess() && cvsResult.getData() != null) {
                        binding.tvCvCount.setText(String.valueOf(cvsResult.getData().size()));
                    }
                });
            }
        });
    }

    private void displayUserData(User user) {
        binding.tvUserName.setText(user.getName());
        binding.tvUserEmail.setText(user.getEmail());
        binding.tvMemberSince.setText("Member since: " + formatDate(user.getCreatedAt()));
    }

    private void displayCvProfileData(CVProfile profile) {
        if (profile == null)
            return;

        // If Name from CV is better, use it (optional, but sticking to User name is
        // safer for Profile)
        // However, we MUST populate Phone and Location
        if (profile.getJsonPersonalInfo() != null) {
            try {
                PersonalInfo info = gson.fromJson(profile.getJsonPersonalInfo(), PersonalInfo.class);
                if (info != null) {
                    if (info.getPhone() != null && !info.getPhone().isEmpty()) {
                        binding.tvUserPhone.setText(info.getPhone());
                        binding.tvUserPhone.setVisibility(View.VISIBLE);
                    }
                    if (info.getLocation() != null && !info.getLocation().isEmpty()) {
                        binding.tvUserLocation.setText(info.getLocation());
                        binding.tvUserLocation.setVisibility(View.VISIBLE);
                    }
                }
            } catch (Exception e) {
                // Ignore
            }
        }
    }

    private void showUserUnavailable() {
        String message = getString(R.string.feature_unavailable);
        binding.tvUserName.setText(message);
        binding.tvUserEmail.setText("");
        binding.tvMemberSince.setText("");
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }

    private String formatDate(long timestamp) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date(timestamp));
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("No", null)
                .show();
    }

    private void logout() {
        sessionManager.clearSession();
        Toast.makeText(requireContext(), R.string.logout_success, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void showFeatureUnavailable() {
        Toast.makeText(requireContext(), R.string.feature_unavailable, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
