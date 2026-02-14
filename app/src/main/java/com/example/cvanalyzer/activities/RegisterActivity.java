package com.example.cvanalyzer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.databinding.ActivityRegisterBinding;
import com.example.cvanalyzer.models.User;
import com.example.cvanalyzer.utils.Validator;
import com.example.cvanalyzer.viewmodel.AuthViewModel;

/**
 * RegisterActivity - handles user registration.
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel authViewModel;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        progressBar = binding.progressBar;

        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.tvLoginLink.setOnClickListener(v -> finish());

        observeRegisterResult();
    }

    private void attemptRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        if (!validateInput(name, email, password, confirmPassword)) {
            return;
        }

        showLoading(true);

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);

        authViewModel.register(user);
    }

    private boolean validateInput(String name, String email, String password, String confirmPassword) {
        if (!Validator.isValidName(name)) {
            binding.etName.setError(getString(R.string.error_invalid_name));
            binding.etName.requestFocus();
            return false;
        }

        if (!Validator.isValidEmail(email)) {
            binding.etEmail.setError(getString(R.string.error_invalid_email));
            binding.etEmail.requestFocus();
            return false;
        }

        if (!Validator.isValidPassword(password)) {
            binding.etPassword.setError(getString(R.string.error_invalid_password));
            binding.etPassword.requestFocus();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            binding.etConfirmPassword.setError(getString(R.string.error_password_mismatch));
            binding.etConfirmPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void observeRegisterResult() {
        authViewModel.getRegisterResult().observe(this, result -> {
            if (result == null) {
                showLoading(false);
                Toast.makeText(this, R.string.feature_unavailable, Toast.LENGTH_LONG).show();
                return;
            }

            if (result.isLoading()) {
                showLoading(true);
                return;
            }

            showLoading(false);

            if (result.isSuccess()) {
                Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
                navigateToLogin();
            } else {
                String message = result.getErrorMessage();
                if (message == null || message.trim().isEmpty()) {
                    message = getString(R.string.feature_unavailable);
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!show);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
