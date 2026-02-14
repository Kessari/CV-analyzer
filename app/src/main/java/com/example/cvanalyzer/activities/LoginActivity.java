package com.example.cvanalyzer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cvanalyzer.R;
import com.example.cvanalyzer.databinding.ActivityLoginBinding;
import com.example.cvanalyzer.models.User;
import com.example.cvanalyzer.utils.SessionManager;
import com.example.cvanalyzer.utils.Validator;
import com.example.cvanalyzer.viewmodel.AuthViewModel;

/**
 * LoginActivity - handles user login.
 */
public class LoginActivity extends AppCompatActivity {

    private com.example.cvanalyzer.databinding.ActivityLoginBinding binding;
    private AuthViewModel authViewModel;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = com.example.cvanalyzer.databinding.ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        sessionManager = new SessionManager(this);
        progressBar = binding.progressBar;

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        observeLoginResult();
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (!validateInput(email, password)) {
            return;
        }

        showLoading(true);
        authViewModel.login(email, password);
    }

    private boolean validateInput(String email, String password) {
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

        return true;
    }

    private void observeLoginResult() {
        authViewModel.getLoginResult().observe(this, result -> {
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

            if (result.isSuccess() && result.getData() != null) {
                User user = result.getData();
                // Persist session so Splash can route correctly on next launch.
                sessionManager.saveUserSession(user.getId(), user.getEmail(), user.getName());
                Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();
                navigateToMain();
            } else {
                String message = result.getErrorMessage();
                if (message == null || message.trim().isEmpty()) {
                    message = getString(R.string.feature_unavailable);
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!show);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
