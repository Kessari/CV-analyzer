package com.example.cvanalyzer.utils;

/**
 * Constants - الثوابت العامة للتطبيق
 */
public class Constants {

    // API Configuration
    public static final String BASE_URL = "https://your-api-server.com/"; // TODO: تغيير هذا
    public static final int API_TIMEOUT = 300; // ثواني

    // SharedPreferences Keys
    public static final String PREF_NAME = "cv_analyzer_pref";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";

    // Database
    public static final String DATABASE_NAME = "cv_analyzer_db";

    // Validation
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_NAME_LENGTH = 2;

    // PDF
    public static final int MAX_PDF_SIZE_MB = 10;
    public static final String PDF_MIME_TYPE = "application/pdf";

    // Analysis
    public static final String EXPERIENCE_JUNIOR = "junior";
    public static final String EXPERIENCE_MID = "mid";
    public static final String EXPERIENCE_SENIOR = "senior";

    // Job Roles
    public static final String JOB_ANDROID_DEVELOPER = "Android Developer";
    public static final String JOB_BACKEND_DEVELOPER = "Backend Developer";
    public static final String JOB_FRONTEND_DEVELOPER = "Frontend Developer";
    public static final String JOB_FULLSTACK_DEVELOPER = "Full Stack Developer";
    public static final String JOB_DATA_SCIENTIST = "Data Scientist";
    public static final String JOB_DEVOPS_ENGINEER = "DevOps Engineer";

    // Skill Categories
    public static final String CATEGORY_TECHNICAL = "technical";
    public static final String CATEGORY_SOFT = "soft";
    public static final String CATEGORY_LANGUAGE = "language";
    public static final String CATEGORY_TOOL = "tool";

    // Error Messages
    public static final String ERROR_NETWORK = "Network error. Please check your connection.";
    public static final String ERROR_SERVER = "Server error. Please try again later.";
    public static final String ERROR_INVALID_CREDENTIALS = "Invalid email or password.";
    public static final String ERROR_EMAIL_EXISTS = "Email already exists.";
    public static final String ERROR_INVALID_EMAIL = "Please enter a valid email address.";
    public static final String ERROR_INVALID_PASSWORD = "Password must be at least 6 characters.";
    public static final String ERROR_INVALID_NAME = "Name must be at least 2 characters.";
    public static final String ERROR_PASSWORD_MISMATCH = "Passwords do not match.";
    public static final String ERROR_NO_PDF_SELECTED = "Please select a PDF file.";
    public static final String ERROR_READING_PDF = "Error reading PDF file.";
    public static final String ERROR_ANALYSIS_FAILED = "Analysis failed. Please try again.";

    // Success Messages
    public static final String SUCCESS_LOGIN = "Login successful!";
    public static final String SUCCESS_REGISTER = "Registration successful!";
    public static final String SUCCESS_CV_UPLOAD = "CV uploaded successfully!";
    public static final String SUCCESS_ANALYSIS = "Analysis completed!";
    public static final String SUCCESS_LOGOUT = "Logged out successfully!";

    private Constants() {
        // Prevent instantiation
    }
}
