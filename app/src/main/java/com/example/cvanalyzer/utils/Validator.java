package com.example.cvanalyzer.utils;

import android.util.Patterns;

/**
 * Validator - أدوات التحقق من صحة البيانات
 */
public class Validator {

    /**
     * التحقق من صحة البريد الإلكتروني
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * التحقق من صحة كلمة المرور
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return password.length() >= Constants.MIN_PASSWORD_LENGTH;
    }

    /**
     * التحقق من صحة الاسم
     */
    public static boolean isValidName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        return name.trim().length() >= Constants.MIN_NAME_LENGTH;
    }

    /**
     * التحقق من تطابق كلمتي المرور
     */
    public static boolean isPasswordMatch(String password, String confirmPassword) {
        if (password == null || confirmPassword == null) {
            return false;
        }
        return password.equals(confirmPassword);
    }

    /**
     * التحقق من صحة رقم الهاتف
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return Patterns.PHONE.matcher(phone).matches();
    }

    /**
     * التحقق من أن النص ليس فارغاً
     */
    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }

    /**
     * التحقق من طول النص
     */
    public static boolean isValidLength(String text, int minLength, int maxLength) {
        if (text == null) {
            return false;
        }
        int length = text.length();
        return length >= minLength && length <= maxLength;
    }

    private Validator() {
        // Prevent instantiation
    }
}
