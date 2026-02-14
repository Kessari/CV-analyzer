package com.example.cvanalyzer.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SessionManager - إدارة جلسة المستخدم
 * 
 * Features:
 * - حفظ بيانات المستخدم
 * - التحقق من حالة تسجيل الدخول
 * - تسجيل الخروج
 */
public class SessionManager {

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * حفظ بيانات تسجيل الدخول
     */
    public void saveUserSession(int userId, String email, String name) {
        editor.putInt(Constants.KEY_USER_ID, userId);
        editor.putString(Constants.KEY_USER_EMAIL, email);
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * التحقق مما إذا كان المستخدم مسجل دخول
     */
    public boolean isLoggedIn() {
        // Double check checks
        return pref.getBoolean(Constants.KEY_IS_LOGGED_IN, false) && getUserId() != -1;
    }

    /**
     * الحصول على معرف المستخدم
     */
    public int getUserId() {
        return pref.getInt(Constants.KEY_USER_ID, -1);
    }

    /**
     * الحصول على بريد المستخدم
     */
    public String getUserEmail() {
        return pref.getString(Constants.KEY_USER_EMAIL, "");
    }

    /**
     * الحصول على اسم المستخدم
     */
    public String getUserName() {
        return pref.getString(Constants.KEY_USER_NAME, "");
    }

    /**
     * Log out user
     */
    public void logoutUser() {
        clearSession();
    }

    /**
     * مسح الجلسة (تسجيل الخروج)
     */
    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
