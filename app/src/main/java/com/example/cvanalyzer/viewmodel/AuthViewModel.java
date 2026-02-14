package com.example.cvanalyzer.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.cvanalyzer.database.AppDatabase;
import com.example.cvanalyzer.models.User;
import com.example.cvanalyzer.repository.UserRepository;
import com.example.cvanalyzer.utils.Result;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AuthViewModel - ViewModel for authentication.
 */
public class AuthViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final ExecutorService executorService;

    private final MutableLiveData<Result<User>> loginResult = new MutableLiveData<>();
    private final MutableLiveData<Result<User>> registerResult = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        userRepository = new UserRepository(database.userDao());
        executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Login.
     */
    public void login(String email, String password) {
        loginResult.postValue(Result.loading());
        executorService.execute(() -> {
            Result<User> result = userRepository.login(email, password);
            loginResult.postValue(result);
        });
    }

    /**
     * Register new user.
     */
    public void register(User user) {
        registerResult.postValue(Result.loading());
        executorService.execute(() -> {
            Result<Boolean> existsResult = userRepository.isEmailExists(user.getEmail());
            if (existsResult.getStatus() == Result.Status.ERROR) {
                registerResult.postValue(Result.error(existsResult.getErrorMessage()));
                return;
            }
            if (Boolean.TRUE.equals(existsResult.getData())) {
                registerResult.postValue(Result.error("Email already exists"));
                return;
            }

            // Password hashing is handled in the repository for consistency.
            Result<User> result = userRepository.insert(user);
            registerResult.postValue(result);
        });
    }

    /**
     * Get user by ID.
     */
    public LiveData<Result<User>> getUserById(int userId) {
        return userRepository.getUserById(userId);
    }

    public LiveData<Result<User>> getLoginResult() {
        return loginResult;
    }

    public LiveData<Result<User>> getRegisterResult() {
        return registerResult;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
