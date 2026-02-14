package com.example.cvanalyzer.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.example.cvanalyzer.database.UserDao;
import com.example.cvanalyzer.models.User;
import com.example.cvanalyzer.utils.Result;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * UserRepository - مستودع بيانات المستخدمين
 * 
 * Pattern: Repository Pattern
 * يفصل بين مصدر البيانات و ViewModel
 */
public class UserRepository {

    private final UserDao userDao;

    public UserRepository(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * إدراج مستخدم جديد
     */
    public Result<User> insert(User user) {
        try {
            // Hash before storage to avoid plaintext passwords at rest.
            String hashedPassword = hashPassword(user.getPassword());
            if (hashedPassword == null) {
                return Result.error("Registration failed");
            }
            user.setPassword(hashedPassword);
            long id = userDao.insert(user);
            if (id > 0) {
                user.setId((int) id);
                return Result.success(user);
            }
            return Result.error("Registration failed");
        } catch (Exception e) {
            return Result.error("Registration failed");
        }
    }

    /**
     * تحديث مستخدم
     */
    public Result<Boolean> update(User user) {
        try {
            userDao.update(user);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("Failed to update user");
        }
    }

    /**
     * حذف مستخدم
     */
    public Result<Boolean> delete(User user) {
        try {
            userDao.delete(user);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("Failed to delete user");
        }
    }

    /**
     * جلب مستخدم حسب المعرف
     */
    public LiveData<Result<User>> getUserById(int userId) {
        MediatorLiveData<Result<User>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<User> source = userDao.getUserById(userId);
        result.addSource(source, user -> {
            if (user != null) {
                result.setValue(Result.success(user));
            } else {
                result.setValue(Result.error("User not found"));
            }
        });
        return result;
    }

    /**
     * جلب مستخدم حسب البريد الإلكتروني
     */
    public Result<User> getUserByEmail(String email) {
        try {
            User user = userDao.getUserByEmail(email);
            if (user != null) {
                return Result.success(user);
            }
            return Result.error("User not found");
        } catch (Exception e) {
            return Result.error("User not found");
        }
    }

    /**
     * جلب جميع المستخدمين
     */
    public LiveData<Result<List<User>>> getAllUsers() {
        MediatorLiveData<Result<List<User>>> result = new MediatorLiveData<>();
        result.setValue(Result.loading());
        LiveData<List<User>> source = userDao.getAllUsers();
        result.addSource(source, users -> {
            if (users != null) {
                result.setValue(Result.success(users));
            } else {
                result.setValue(Result.error("No users available"));
            }
        });
        return result;
    }

    /**
     * تسجيل الدخول
     */
    public Result<User> login(String email, String password) {
        try {
            String hashedPassword = hashPassword(password);
            User user = hashedPassword == null ? null : userDao.login(email, hashedPassword);
            if (user != null) {
                return Result.success(user);
            }
            // Backward-compatible fallback for legacy plaintext passwords.
            User legacyUser = userDao.login(email, password);
            if (legacyUser != null && hashedPassword != null) {
                legacyUser.setPassword(hashedPassword);
                userDao.update(legacyUser);
                return Result.success(legacyUser);
            }
            return Result.error("Invalid email or password");
        } catch (Exception e) {
            return Result.error("Invalid email or password");
        }
    }

    /**
     * التحقق من وجود البريد الإلكتروني
     */
    public Result<Boolean> isEmailExists(String email) {
        try {
            return Result.success(userDao.isEmailExists(email));
        } catch (Exception e) {
            return Result.error("Failed to validate email");
        }
    }

    /**
     * جلب عدد المستخدمين
     */
    public Result<Integer> getUserCount() {
        try {
            return Result.success(userDao.getUserCount());
        } catch (Exception e) {
            return Result.error("Failed to load user count");
        }
    }

    private String hashPassword(String password) {
        if (password == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashed) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}
